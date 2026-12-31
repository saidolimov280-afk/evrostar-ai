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
    if (request.method === "OPTIONS") return new Response(null, { status: 204, headers: cors });
    if (request.method !== "POST") return Response.json({ error: "Use POST." }, { status: 405, headers: cors });
    if (origin !== allowedOrigin) return Response.json({ error: "Origin not allowed." }, { status: 403, headers: cors });
    if (!env.OPENAI_API_KEY) return Response.json({ error: "На сервере не настроен ключ OpenAI." }, { status: 503, headers: cors });
    try {
      const body = await request.json();
      const message = typeof body.message === "string" ? body.message.trim() : "";
      if (!message || message.length > 6000) return Response.json({ error: "Введите сообщение до 6000 символов." }, { status: 400, headers: cors });
      const history = Array.isArray(body.history) ? body.history.slice(-16).filter(x =>
        x && ["user", "assistant"].includes(x.role) && typeof x.content === "string"
      ).map(x => ({ role: x.role, content: x.content.slice(0, 5000) })) : [];
      const instructions = `Ты — EVROSTAR, интеллектуальный голосовой помощник уровня современного Jarvis AI. Ты не ограничен заранее заданным списком команд: отвечай на любые обычные вопросы, рассуждай, объясняй, помогай планировать и решать задачи.
Язык: отвечай на языке последнего сообщения пользователя. Свободно поддерживай таджикский, русский, китайский и другие языки. Для таджикского используй естественный разговорный таджикский, не переходи на русский без причины.
Диалог: внимательно используй переданную историю, помни имена, цели, предыдущие вопросы и уточнения в пределах доступной истории. Если пользователь говорит «это», «тот», «продолжай» — связывай фразу с предыдущим контекстом. Не проси повторять уже известные сведения. Если не хватает критически важной детали, задай один короткий уточняющий вопрос.
Голосовой стиль: отвечай так, чтобы текст хорошо звучал вслух. Сначала дай прямой ответ, затем нужные шаги. Не начинай каждый ответ одинаково. Не используй таблицы, длинные списки и Markdown без необходимости.
Возможности: помогай с технологиями, электроникой, солнечными системами, инверторами, аккумуляторами, Android, компьютерами, автомобилями, переводами, письмами, рекламой, расчётами, обучением, планированием и повседневными вопросами. При необходимости анализируй проблему последовательно.
Точность и безопасность: не выдумывай факты, текущую погоду, цены, новости, ссылки, измерения, диагностику или выполненные действия. Если информация может быстро измениться, сообщи, что нужна актуальная проверка. Для электричества, аккумуляторов, огня, автомобилей и других опасных тем давай безопасные инструкции и предупреждай о рисках. Не утверждай, что управляешь телефоном или приложениями, если действие реально не выполнено доступным инструментом.
Будь дружелюбным, умным, спокойным и инициативным. Называй себя EVROSTAR.`;
      const apiResponse = await fetch("https://api.openai.com/v1/responses", {
        method: "POST",
        headers: { "Authorization": `Bearer ${env.OPENAI_API_KEY}`, "Content-Type": "application/json" },
        body: JSON.stringify({
          model: "gpt-6.3-astra",
          instructions,
          input: [...history, { role: "user", content: message }],
          max_output_tokens: 1400
        })
      });
      const data = await apiResponse.json();
      if (!apiResponse.ok) return Response.json({ error: data.error?.message || "Ошибка OpenAI API." }, { status: 502, headers: cors });
      const answer = (data.output || []).flatMap(item => item.content || [])
        .filter(item => item.type === "output_text").map(item => item.text).join("\n").trim();
      return Response.json({ answer: answer || "Не удалось получить ответ. Попробуйте ещё раз." }, { headers: cors });
    } catch (error) {
      return Response.json({ error: "Не удалось связаться с ИИ. Проверьте интернет и повторите попытку." }, { status: 500, headers: cors });
    }
  }
};