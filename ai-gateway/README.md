# Family AI — GPT gateway (prototype)

The Android app sends `POST /api/chat` over **HTTPS** to this server. The OpenAI API key stays on the server.

## Configure

Requires Node.js 20+ and a hosting platform with HTTPS termination (reverse proxy or managed service).

1. Deploy `ai-gateway/` as a Node service, with working directory `ai-gateway` and start command `npm start`.
2. Configure server-only environment variables:
   - `OPENAI_API_KEY`: your OpenAI API key, **never** paste it into Android or GitHub.
   - `FAMILY_AI_ACCESS_TOKEN`: a random secret of at least 24 characters. Generate using `openssl rand -hex 32`.
   - Optional `OPENAI_MODEL=gpt-4.1-mini`, `REQUESTS_PER_HOUR=20`, `MAX_OUTPUT_TOKENS=450`.
3. Configure HTTPS at the hosting provider; expose `https://your-domain/api/chat`.
4. In Family Control, open Family AI → Chat → AI Settings. Enter the HTTPS endpoint and the gateway access token, then enable online mode.
5. Test using a short question. Verify billing and set a project spending budget in the OpenAI platform.

## Privacy and production security

**Prototype, not production-ready for child accounts.** The gateway token is shared and currently stored in Android app preferences; it is not equivalent to user authentication. Before distributing, replace it with per-device authentication, revocation and secure token storage, abuse protection across proxies, and child privacy/consent controls. The server does not send local usage statistics or location; it only receives the messages included in the request. The gateway sets `store: false` for the Responses API request, but provider data handling is governed by your API agreement.

The service enforces per-IP hourly request caps and output token limits. These are not spending guarantees; also set provider billing limits. Do not expose the Node HTTP listener directly to the internet without HTTPS termination.

## API

Request: `Authorization: Bearer <FAMILY_AI_ACCESS_TOKEN>` and JSON `{"messages":[{"role":"user","content":"Привет"}]}`.

Response: `{"reply":"Привет!"}`.

Health check: `GET /health`.
