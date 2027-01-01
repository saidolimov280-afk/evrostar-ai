# EVROSTAR ASSISTANT

Голосовой помощник EVROSTAR с Android-приложением, веб-интерфейсом и AI API на Cloudflare Workers.

## Сайт и репозиторий

- Сайт: https://saidolimov280-afk.github.io/evrostar-ai/
- Репозиторий: https://github.com/saidolimov280-afk/evrostar-ai
- Worker URL, используемый приложением: https://evrostar-ai.saidolimov280.workers.dev

## Настройка секретов (один раз)

Автоматическое развёртывание Worker выполняется GitHub Actions workflow `.github/workflows/deploy-worker.yml`.

В репозитории откройте **Settings → Secrets and variables → Actions → New repository secret** и добавьте три секрета:

1. `CLOUDFLARE_API_TOKEN` — API Token Cloudflare с правами на Workers Scripts: Edit и доступом к нужному аккаунту.
2. `CLOUDFLARE_ACCOUNT_ID` — Account ID из панели Cloudflare.
3. `OPENAI_API_KEY` — секретный API-ключ из https://platform.openai.com/api-keys.

Не добавляйте значения этих секретов в код, README, issue или публичные сообщения. Не отправляйте ключи в чат.

После добавления секретов откройте **Actions → Deploy EVROSTAR AI Worker → Run workflow**. Workflow опубликует `worker.js` и установит `OPENAI_API_KEY` как Cloudflare Worker Secret. Последующие изменения `worker.js` или `wrangler.toml` в ветке `main` запускают публикацию автоматически.

## Сборка Android APK

Изменения в каталоге `android/` запускают workflow **Build EVROSTAR ASSISTANT APK**. Готовый APK можно скачать в разделе **Actions → успешный запуск → Artifacts → EVROSTAR-ASSISTANT-APK**.

## Важные замечания

- Подписка ChatGPT не включает автоматически оплату OpenAI API. Для API может потребоваться отдельная настройка оплаты и лимитов.
- Секреты Cloudflare и OpenAI должны принадлежать владельцу проекта и храниться только в Secret storage.
