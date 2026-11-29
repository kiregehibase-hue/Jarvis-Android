# Jarvis Cloud AI Proxy

This Worker is a small server-side proxy for an OpenAI-compatible chat-completions API. It keeps the provider API key out of the Android APK.

## Configure

1. Install Node.js and Wrangler on your computer: `npm install -g wrangler`.
2. From this folder, run `wrangler login`.
3. Set the provider endpoint and model in Cloudflare Worker settings as variables:
   - `AI_API_URL`: the provider's HTTPS chat-completions endpoint
   - `AI_MODEL`: exact model identifier supported by your provider
4. Add the key as a secret: `wrangler secret put AI_API_KEY`.
5. Deploy: `wrangler deploy`.
6. Test with a POST request to `https://<worker-name>.<account>.workers.dev/chat` using JSON `{"message":"Say hello"}`.

Do not commit API keys. The Android app must call this Worker URL, not the provider endpoint directly.

## Android integration status

The Worker is a deployable starter, but the Android app is not yet wired to it. Once you have deployed it and selected a provider, configure the app's endpoint and add HTTPS request handling. The current app continues to use its local command router.

## Security notes

- Add authentication/rate limiting before sharing the endpoint publicly; this starter endpoint is not user-authenticated.
- Provider requests may be subject to that provider's privacy policy and free-tier limits.
- The proxy does not execute Android device actions; those require explicit app-side skills and permissions.
