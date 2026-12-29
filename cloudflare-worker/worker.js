const MODEL_CANDIDATES = [
  "gemini-3.5-flash-lite",
  "gemini-flash-latest",
  "gemini-3.8-flash",
];

const RETRYABLE_STATUS = new Set([429, 500, 502, 503, 504]);
const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

export default {
  async fetch(request, env) {
    if (request.method !== "POST") {
      return Response.json({ error: "Method not allowed" }, { status: 405 });
    }
    if (!env.GEMINI_API_KEY) {
      return Response.json({ error: "Server GEMINI_API_KEY is not configured" }, { status: 500 });
    }

    let body;
    try {
      body = await request.json();
    } catch {
      return Response.json({ error: "Invalid JSON body" }, { status: 400 });
    }

    const prompt = typeof body?.prompt === "string" ? body.prompt.trim() : "";
    const temperature = typeof body?.temperature === "number" ? body.temperature : 0.5;
    if (!prompt || prompt.length > 32000) {
      return Response.json({ error: "Prompt is required (max 32,000 chars)" }, { status: 400 });
    }

    let lastStatus = 503;
    let lastError = "AI servers are busy";

    for (const model of MODEL_CANDIDATES) {
      for (let attempt = 0; attempt < 2; attempt++) {
        try {
          const url = `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${encodeURIComponent(env.GEMINI_API_KEY)}`;
          const resp = await fetch(url, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              contents: [{ parts: [{ text: prompt }] }],
              generationConfig: {
                responseMimeType: "application/json",
                temperature,
              },
            }),
          });

          if (resp.ok) {
            const data = await resp.json();
            const text = data?.candidates?.[0]?.content?.parts?.[0]?.text?.trim();
            if (text) {
              return Response.json({ text, model });
            }
          }

          lastStatus = resp.status;
          lastError = await resp.text();
          // Fail fast on bad request / auth errors
          if (resp.status === 400 || resp.status === 401 || resp.status === 403) {
            return Response.json({ error: lastError }, { status: resp.status });
          }
          if (!RETRYABLE_STATUS.has(resp.status)) break;
        } catch (err) {
          lastError = err?.message || "Network timeout";
        }

        if (attempt === 0) {
          await sleep(800 + Math.floor(Math.random() * 400));
        }
      }
    }

    return Response.json(
      { error: "AI servers are temporarily busy. Please try again shortly.", detail: lastError },
      { status: lastStatus }
    );
  },
};
