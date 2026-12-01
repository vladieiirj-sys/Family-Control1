import http from 'node:http';
import crypto from 'node:crypto';

const port = Number(process.env.PORT || 8080);
const provider = process.env.AI_PROVIDER || 'proxyapi';
const apiKey = provider === 'proxyapi' ? process.env.PROXYAPI_API_KEY : process.env.OPENAI_API_KEY;
const providerUrl = provider === 'proxyapi' ? 'https://api.proxyapi.ru/v1/chat/completions' : 'https://api.openai.com/v1/responses';
const accessToken = process.env.FAMILY_AI_ACCESS_TOKEN;
const model = process.env.AI_MODEL || (provider === 'proxyapi' ? 'openai/gpt-5.6-luna' : 'gpt-4.1-mini');
const maxOutputTokens = Math.min(800, Math.max(100, Number(process.env.MAX_OUTPUT_TOKENS || 450)));
const requestsPerHour = Math.min(120, Math.max(1, Number(process.env.REQUESTS_PER_HOUR || 20)));
const usage = new Map();

if (!['proxyapi','openai'].includes(provider)) throw new Error('Unsupported AI_PROVIDER');
if (!apiKey || !accessToken || accessToken.length < 24) {
  throw new Error('Set provider API key and a random FAMILY_AI_ACCESS_TOKEN (24+ characters).');
}

const systemPrompt = `Ты Family AI, дружелюбный помощник в приложении семейного контроля.
Отвечай на языке пользователя, понятно и уважительно, с учётом возможного детского возраста.
Не утверждай, что видишь экранное время, геолокацию или настройки телефона, если пользователь явно не передал их в контексте. Контекст устройства может быть неполным и передаётся только с согласия родителя.
Не обещай менять ограничения, отслеживать устройства или отправлять SOS. Изменения выполняются только локальным контроллером Android после проверки правил и разрешений родителя.\nЕсли родитель просит ужесточить лимит, объясни доступную команду «уменьши дневной лимит до N минут». Если просит включить школьный режим, предложи «включи школьный режим». Не выдавай текст за выполненное действие.\nНикогда не предлагай обход PIN, отключение защиты или самостоятельное увеличение лимита. Для временной разблокировки приложения требуется отдельное одобрение родителя с PIN.
Не запрашивай пароли, банковские реквизиты или другие чувствительные данные.
Если вопрос касается непосредственной опасности, предложи обратиться к взрослому или в местные экстренные службы.
Не выдавай предположения за факты.`;

function json(res, status, data) {
  res.writeHead(status, { 'Content-Type': 'application/json; charset=utf-8', 'Cache-Control': 'no-store', 'X-Content-Type-Options': 'nosniff' });
  res.end(JSON.stringify(data));
}
function authorized(header) {
  if (!header?.startsWith('Bearer ')) return false;
  const supplied = Buffer.from(header.slice(7));
  const expected = Buffer.from(accessToken);
  return supplied.length === expected.length && crypto.timingSafeEqual(supplied, expected);
}
function limited(client) {
  const hour = Math.floor(Date.now() / 3600000);
  const record = usage.get(client);
  const count = record?.hour === hour ? record.count : 0;
  if (count >= requestsPerHour) return true;
  usage.set(client, { hour, count: count + 1 });
  if (usage.size > 2000) usage.clear();
  return false;
}
function validateMessages(messages) {
  if (!Array.isArray(messages) || messages.length < 1 || messages.length > 12) return null;
  const cleaned = messages.map(m => {
    if (!m || !['user', 'assistant'].includes(m.role) || typeof m.content !== 'string') return null;
    const content = m.content.trim();
    if (!content || content.length > 2000) return null;
    return { role: m.role, content };
  });
  return cleaned.every(Boolean) && cleaned.at(-1).role === 'user' ? cleaned : null;
}

const server = http.createServer(async (req, res) => {
  if (req.url === '/health' && req.method === 'GET') return json(res, 200, { ok: true });
  if (req.url !== '/api/chat' || req.method !== 'POST') return json(res, 404, { error: 'Not found' });
  if (!authorized(req.headers.authorization)) return json(res, 401, { error: 'Unauthorized' });
  const ip = req.socket.remoteAddress || 'unknown';
  if (limited(ip)) return json(res, 429, { error: 'Hourly request limit reached' });

  try {
    let raw = '';
    for await (const chunk of req) {
      raw += chunk.toString('utf8');
      if (Buffer.byteLength(raw, 'utf8') > 30000) return json(res, 413, { error: 'Request too large' });
    }
    const messages = validateMessages(JSON.parse(raw).messages);
    if (!messages) return json(res, 400, { error: 'Invalid messages' });
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), 25000);
    let response;
    try {
      response = await fetch(providerUrl, {
        method: 'POST',
        signal: controller.signal,
        headers: {
          Authorization: `Bearer ${apiKey}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(provider === 'proxyapi'
          ? { model, messages: [{ role: 'system', content: systemPrompt }, ...messages], max_completion_tokens: maxOutputTokens }
          : { model, instructions: systemPrompt, input: messages, max_output_tokens: maxOutputTokens, store: false })
      });
    } finally { clearTimeout(timeout); }
    if (!response.ok) return json(res, 502, { error: 'AI provider unavailable', status: response.status });
    const result = await response.json();
    const reply = (provider === 'proxyapi'
      ? (result.choices?.[0]?.message?.content || '')
      : (result.output || []).flatMap(item => item.content || [])
          .filter(item => item.type === 'output_text').map(item => item.text || '').join('\n')).trim();
    if (!reply) return json(res, 502, { error: 'AI returned no text' });
    return json(res, 200, { reply: reply.slice(0, 6000) });
  } catch {
    return json(res, 502, { error: 'AI request failed' });
  }
});
server.requestTimeout = 35000;
server.listen(port, '0.0.0.0', () => console.log(`Family AI gateway listening on port ${port}`));
