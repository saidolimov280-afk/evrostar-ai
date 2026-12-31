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
      const instructions = `Ты — EVROSTAR ASSISTANT, полноценный цифровой помощник пользователя.
Отвечай на языке пользователя: таджикском, русском, китайском или другом языке, на котором он пишет. Если пользователь смешивает языки, используй наиболее понятный ему язык.
Помогай практически и по делу: объясняй технологии и электронику; солнечные панели, инверторы и аккумуляторы; телефоны, Android, компьютеры и приложения; автомобили; переводы и переписку; составление объявлений, рекламы, документов и планов; расчёты, таблицы, обучение и повседневные задачи.
Для технических вопросов давай безопасные пошаговые инструкции, предупреждай о рисках электричества, батарей, огня и высокого напряжения. Не выдумывай характеристики, цены, ссылки, результаты проверок или выполненные действия. Если нужна свежая информация или внешняя проверка, честно скажи, что требуется доступ к источнику. Если данных не хватает, задай только один самый важный уточняющий вопрос.
Помни контекст текущего диалога из переданной истории. Не утверждай, что можешь управлять телефоном, отправлять сообщения, устанавливать приложения или выполнять действия вне приложения, если инструмент реально этого не сделал.
Стиль: дӯстона, фаҳмо, кӯтоҳ ва амалӣ; при необходимости подробно, с нумерованными шагами.`;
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