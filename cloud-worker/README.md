# Jarvis Cloud AI Proxy — FreeLLMAPI setup

This Worker forwards Jarvis requests to a FreeLLMAPI OpenAI-compatible endpoint. FreeLLMAPI is a separate router that must be running and configured with provider keys before Jarvis can use it.

## 1. Run FreeLLMAPI

Follow the upstream install guide: https://github.com/tashfeenahmed/freellmapi/blob/main/docs/en/install/01-install.md

Recommended Windows path: install Docker Desktop, then use the upstream Docker Compose instructions. FreeLLMAPI's dashboard/API is normally at `http://localhost:3001`. In its dashboard, add provider API keys, enable models, and copy the unified API key from the Keys page.

**Important:** localhost on your laptop is not reachable by the Cloudflare Worker or your phone. The Worker needs a reachable HTTPS endpoint for FreeLLMAPI. Do not expose port 3001 directly to the public internet. Use a secured HTTPS reverse proxy/tunnel with access controls, or host FreeLLMAPI on a server you control. Configure the public base URL accordingly.

Upstream API reference: https://github.com/tashfeenahmed/freellmapi/blob/main/docs/en/api/01-rest-api.md

## 2. Configure and deploy this Worker

From this directory:

1. Install Node.js and Wrangler: `npm install -g wrangler`
2. Sign in: `wrangler login`
3. Set the FreeLLMAPI unified key as a Worker secret: `wrangler secret put AI_API_KEY`
4. Set `AI_API_URL` to your reachable FreeLLMAPI URL ending in `/v1/chat/completions`. Set `AI_MODEL` to `auto` (or a model/profile supported by your router). You can set vars in `wrangler.toml` or with Wrangler.
5. Deploy: `wrangler deploy`
6. The Worker endpoint will be `https://<worker-name>.<account>.workers.dev/chat`.

The key belongs in Worker secrets only—never in Android source or a public repository.

## 3. Configure Android

In `app/src/main/java/com/kirege/jarvis/MainActivity.kt`, replace `https://YOUR-WORKER.workers.dev/chat` with your deployed Worker URL, then build a debug APK through GitHub Actions and install it on your phone.

## Security and limitations

- This Worker currently has no caller authentication or rate limiting. Anyone who learns its URL could consume your upstream quota. Add access controls/rate limits before sharing it.
- Free provider tiers are subject to changing quotas, availability, and provider terms.
- Voice transcripts are sent to your FreeLLMAPI instance and its selected upstream provider. Avoid sending passwords or sensitive information.
- The LLM generates text; it does not execute Android actions. Device skills must be implemented and permissioned in the app.
- A Worker deployment and a reachable FreeLLMAPI HTTPS endpoint are required for end-to-end testing. Neither is created automatically by a GitHub code change.
