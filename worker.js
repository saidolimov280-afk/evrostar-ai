export default {
  async fetch(request, env) {
    const allowedOrigin = "https://saidolimov280-afk.github.io";
    const origin = request.headers.get("Origin") || "";
    const cors = {
      "Access-Control-Allow-Origin": origin === allowedOrigin ? allowedOrigin : "null",
      "Access-Control-Allow-Methods": "POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type",
      "Vary": "Origin"
    };

    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: cors });
    }
    if (request.method !== "POST") {
      return Response.json({ error: "Use POST." }, { status: 405, headers: cors });
    }
    if (origin !== allowedOrigin) {
      return Response.json({ error: "Origin not allowed." }, { status: 403, headers: cors });
    }
    if (!env.OPENAI_API_KEY) {
      return Response.json({ error: "На сервере не настроен ключ OpenAI." }, { status: 503, headers: cors });
    }

    try {
      const body = await request.json();
      const message = typeof body.message === "string" ? body.message.trim() : "";
      if (!message || message.length > 4000) {
        return Response.json({ error: "Введите сообщение до 4000 символов." }, { status: 400, headers: cors });
      }

      const apiResponse = await fetch("https://api.openai.com/v1/responses", {
        method: "POST",
        headers: {
          "Authorization": `Bearer ${env.OPENAI_API_KEY}`,
          "Content-Type": "application/json"
        },
        body: JSON.stringify({
          model: "gpt-6.3-astra",
          instructions: "Ты — EVROSTAR ASSISTANT, полезный голосовой помощник. Всегда отвечай по-русски, понятно, доброжелательно и по делу. Если вопрос неясен, задай один короткий уточняющий вопрос. Не утверждай, что управляешь телефоном или приложениями, если действие реально не выполнено.",
          input: message,
          max_output_tokens: 700
        })
      });

      const data = await apiResponse.json();
      if (!apiResponse.ok) {
        return Response.json({ error: data.error?.message || "Ошибка OpenAI API." }, { status: 502, headers: cors });
      }
      const answer = (data.output || [])
        .flatMap(item => item.content || [])
        .filter(item => item.type === "output_text")
        .map(item => item.text)
        .join("\n")
        .trim();

      return Response.json({ answer: answer || "Не удалось получить ответ. Попробуйте ещё раз." }, { headers: cors });
    } catch (error) {
      return Response.json({ error: "Не удалось связаться с сервером. Проверьте интернет и повторите попытку." }, { status: 500, headers: cors });
    }
  }
};
