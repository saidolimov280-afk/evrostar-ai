# EVROSTAR ASSISTANT

Русскоязычный голосовой помощник с мужским голосом браузера.

## Публикация AI-сервера (Cloudflare Workers)

1. Создайте аккаунт Cloudflare: https://dash.cloudflare.com/
2. Откройте **Workers & Pages** → **Create** → **Create Worker**.
3. Назовите Worker `evrostar-assistant-api`.
4. Откройте редактор кода Worker, замените пример содержимым файла `worker.js` из этого репозитория и нажмите **Deploy**.
5. В настройках Worker откройте **Settings → Variables and Secrets** и добавьте секрет:
   - Name: `OPENAI_API_KEY`
   - Value: ваш секретный API-ключ OpenAI
   Сохраните и снова опубликуйте Worker, если Cloudflare попросит.
6. Скопируйте адрес Worker вида `https://evrostar-assistant-api.<ваш-аккаунт>.workers.dev`.
7. Передайте этот URL владельцу проекта для добавления в `AI_API_URL` в `index.html`.

**Важно:** не вставляйте API-ключ в `index.html`, GitHub, сообщения или публичные файлы. Ключ должен храниться только в секрете Cloudflare Worker.

## OpenAI API

Создайте API key в https://platform.openai.com/api-keys. API оплачивается отдельно от подписки ChatGPT; проверьте настройки оплаты и лимиты перед использованием.

## Проект

- Сайт: https://saidolimov280-afk.github.io/evrostar-ai/
- Репозиторий: https://github.com/saidolimov280-afk/evrostar-ai
