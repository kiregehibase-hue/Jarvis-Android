/**
 * Jarvis cloud AI proxy — Cloudflare Worker
 *
 * Configure secrets/vars:
 *   AI_API_URL  (e.g. provider's OpenAI-compatible /chat/completions endpoint)
 *   AI_API_KEY  (secret; set with wrangler secret put AI_API_KEY)
 *   AI_MODEL    (provider model identifier)
 *
 * Deploy with: npx wrangler deploy
 * Keep AI_API_KEY in Worker secrets only; never put it in the Android app.
 */
export default {
  async fetch(request, env) {
    const cors = {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type, Authorization",
      "Content-Type": "application/json",
    };

    if (request.method === "OPTIONS") return new Response(null, { headers: cors });
    const url = new URL(request.url);
    if (url.pathname !== "/chat" || request.method !== "POST") {
      return new Response(JSON.stringify({ error: "Use POST /chat" }), { status: 404, headers: cors });
    }
    if (!env.AI_API_URL || !env.AI_API_KEY || !env.AI_MODEL) {
      return new Response(JSON.stringify({ error: "Cloud AI is not configured on the server." }), { status: 503, headers: cors });
    }

    let body;
    try { body = await request.json(); } catch {
      return new Response(JSON.stringify({ error: "Invalid JSON body." }), { status: 400, headers: cors });
    }
    const message = typeof body.message === "string" ? body.message.trim() : "";
    if (!message || message.length > 4000) {
      return new Response(JSON.stringify({ error: "message must be 1–4000 characters." }), { status: 400, headers: cors });
    }

    try {
      const upstream = await fetch(env.AI_API_URL, {
        method: "POST",
        headers: {
          "Authorization": `Bearer ${env.AI_API_KEY}`,
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          model: env.AI_MODEL,
          messages: [
            { role: "system", content: "You are Jarvis, a concise and helpful Android voice assistant. Do not claim to have performed device actions. If a task requires phone control, explain that the app must handle it." },
            { role: "user", content: message },
          ],
          temperature: 0.4,
          max_tokens: 500,
        }),
      });
      const data = await upstream.json().catch(() => ({}));
      if (!upstream.ok) {
        return new Response(JSON.stringify({ error: "AI provider request failed.", status: upstream.status }), { status: 502, headers: cors });
      }
      const answer = data?.choices?.[0]?.message?.content;
      if (typeof answer !== "string" || !answer.trim()) {
        return new Response(JSON.stringify({ error: "AI provider returned no text." }), { status: 502, headers: cors });
      }
      return new Response(JSON.stringify({ answer: answer.trim() }), { headers: cors });
    } catch {
      return new Response(JSON.stringify({ error: "Could not reach the AI provider." }), { status: 502, headers: cors });
    }
  },
};
