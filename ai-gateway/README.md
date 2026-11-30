# Family AI — GPT gateway (prototype)

ProxyAPI is the default provider. Its key is **not** an OpenAI key; it works with the ProxyAPI endpoint only.

The Android app sends `POST /api/chat` over **HTTPS** to this server. The OpenAI API key stays on the server.

## Configure

Requires Node.js 20+ and a hosting platform with HTTPS termination (reverse proxy or managed service).

1. Deploy `ai-gateway/` as a Node service, with working directory `ai-gateway` and start command `npm start`.
2. Configure server-only environment variables:
   - `AI_PROVIDER=proxyapi` (default).
   - `PROXYAPI_API_KEY`: your key from https://console.proxyapi.ru — **never** paste it into Android or GitHub.
   - `AI_MODEL=openai/gpt-5.6-luna` (default; confirm the model is available in your ProxyAPI catalog).
   - Alternatively, `AI_PROVIDER=openai`, `OPENAI_API_KEY=...` and `AI_MODEL=gpt-4.1-mini` for direct OpenAI access.
   - `FAMILY_AI_ACCESS_TOKEN`: a random secret of at least 24 characters. Generate using `openssl rand -hex 32`.
   - Optional `REQUESTS_PER_HOUR=20`, `MAX_OUTPUT_TOKENS=450`.
3. Configure HTTPS at the hosting provider; expose `https://your-domain/api/chat`.
4. In Family Control, open Family AI → Chat → AI Settings. Enter the HTTPS endpoint and the gateway access token, then enable online mode.
5. Test using a short question. Verify billing and set a project spending budget in the ProxyAPI console.

## Privacy and production security

**Prototype, not production-ready for child accounts.** The gateway token is shared and currently stored in Android app preferences; it is not equivalent to user authentication. Before distributing, replace it with per-device authentication, revocation and secure token storage, abuse protection across proxies, and child privacy/consent controls. The server does not send local usage statistics or location; it only receives the messages included in the request. For direct OpenAI Responses requests, the gateway sets `store: false`. For ProxyAPI, the gateway uses Chat Completions; provider data handling is governed by the ProxyAPI agreement.

The service enforces per-IP hourly request caps and output token limits. These are not spending guarantees; also set provider billing limits. Do not expose the Node HTTP listener directly to the internet without HTTPS termination.

## API

Request: `Authorization: Bearer <FAMILY_AI_ACCESS_TOKEN>` and JSON `{"messages":[{"role":"user","content":"Привет"}]}`.

Response: `{"reply":"Привет!"}`.

Health check: `GET /health`.
