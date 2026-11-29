# Jarvis Cloud AI Proxy — free Groq setup

This Worker proxies Jarvis requests to Groq's OpenAI-compatible chat API. The Groq free tier has model-specific limits; it is not unlimited and can change. Confirm your account's current limits in GroqCloud.

## 1. Create a Groq API key

1. Create/sign in to a GroqCloud account at https://console.groq.com/.
2. Create an API key.
3. Keep the key private. Do not put it in Android code, GitHub, or this file.

## 2. Deploy the proxy

1. Install Node.js, then run `npm install -g wrangler`.
2. From this directory, run `wrangler login`.
3. Add the key as a Worker secret: `wrangler secret put AI_API_KEY` and paste the Groq key when prompted.
4. Deploy: `wrangler deploy`.
5. Your endpoint will be `https://<worker-name>.<account>.workers.dev/chat`.

The `wrangler.toml` defaults use Groq's documented endpoint and the `openai/gpt-oss-120b` model. Confirm that model is available to your account before relying on it.

## 3. Point the Android app to the Worker

In `app/src/main/java/com/kirege/jarvis/MainActivity.kt`, replace
`https://YOUR-WORKER.workers.dev/chat` with your actual Worker URL, then build a new APK through GitHub Actions.

## Important

- Free access is subject to provider rate limits, availability, and policy changes.
- The Worker starter currently has no user authentication or rate limiting. Do not share its URL publicly until you add protections.
- Voice transcripts are sent to the configured provider for AI responses. Avoid sending passwords, financial details, or other sensitive information.
- Cloud AI answers text; it does not itself execute Android actions. Phone skills must be implemented and permissioned in the app.
