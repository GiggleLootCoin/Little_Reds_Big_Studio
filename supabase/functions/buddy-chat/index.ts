const jsonHeaders = { "Content-Type": "application/json" };

Deno.serve(async (request: Request) => {
  if (request.method !== "POST") {
    return new Response(JSON.stringify({ error: "Use POST for Buddy chat." }), {
      status: 405,
      headers: jsonHeaders,
    });
  }

  const apiKey = Deno.env.get("GEMINI_API_KEY");
  if (!apiKey) {
    return new Response(JSON.stringify({ error: "Gemini is not configured on the server." }), {
      status: 503,
      headers: jsonHeaders,
    });
  }

  let payload: unknown;
  try {
    payload = await request.json();
  } catch {
    return new Response(JSON.stringify({ error: "Request body must be valid JSON." }), {
      status: 400,
      headers: jsonHeaders,
    });
  }

  const rawMessages = (payload as { messages?: unknown } | null)?.messages;
  if (!Array.isArray(rawMessages) || rawMessages.length === 0 || rawMessages.length > 20) {
    return new Response(JSON.stringify({ error: "Send between 1 and 20 chat messages." }), {
      status: 400,
      headers: jsonHeaders,
    });
  }

  const messages = rawMessages.map((message) => {
    if (typeof message !== "object" || message === null || Array.isArray(message)) return null;
    const item = message as { role?: unknown; content?: unknown };
    if (
      (item.role !== "user" && item.role !== "model") ||
      typeof item.content !== "string" ||
      item.content.trim().length === 0 ||
      item.content.length > 4000
    ) {
      return null;
    }
    return { role: item.role, parts: [{ text: item.content }] };
  });
  if (messages.some((message) => message === null)) {
    return new Response(JSON.stringify({ error: "A chat message was empty or too long." }), {
      status: 400,
      headers: jsonHeaders,
    });
  }
  const validMessages = messages.filter((message) => message !== null);
  if (validMessages.reduce((size, message) => size + message.parts[0].text.length, 0) > 20000) {
    return new Response(JSON.stringify({ error: "Chat history is too long. Start a new conversation." }), {
      status: 413,
      headers: jsonHeaders,
    });
  }

  try {
    const response = await fetch(
      "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent",
      {
        method: "POST",
        headers: { "Content-Type": "application/json", "x-goog-api-key": apiKey },
        body: JSON.stringify({
          systemInstruction: {
            parts: [{
              text: "You are Buddy, the helpful live-chat companion in Little Red's Big Studio. Be warm, clear, and honest. Do not claim to control app features or access files unless their content was provided in the chat.",
            }],
          },
          contents: validMessages,
          generationConfig: { temperature: 0.7, maxOutputTokens: 700 },
        }),
      },
    );

    if (!response.ok) {
      const status = response.status === 429 ? 429 : 502;
      const error = status === 429
        ? "Gemini free-tier quota was reached. Please try again later."
        : "Gemini could not complete the request. Check the server key and try again.";
      return new Response(JSON.stringify({ error }), { status, headers: jsonHeaders });
    }

    const result = await response.json();
    const reply = result.candidates?.[0]?.content?.parts
      ?.map((part: { text?: string }) => part.text ?? "")
      .join("")
      .trim();
    if (!reply) {
      return new Response(JSON.stringify({ error: "Gemini returned no text reply." }), {
        status: 502,
        headers: jsonHeaders,
      });
    }

    return new Response(JSON.stringify({ reply }), { status: 200, headers: jsonHeaders });
  } catch {
    return new Response(JSON.stringify({ error: "Could not reach Gemini. Check the server connection." }), {
      status: 502,
      headers: jsonHeaders,
    });
  }
});
