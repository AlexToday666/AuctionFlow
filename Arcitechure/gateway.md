# Gateway (API Gateway)

Задачи:
- Терминация публичного входа, маршрутизация REST/SSE к бэкендам
- Валидация JWT (Keycloak, OAuth2 Resource Server)
- Проброс идентичности: добавляет `X-User-Id` из `sub` токена в исходящие запросы
- CORS для локальной разработки

Конфигурация:
- Файл: `services/gateway/src/main/resources/application.yml`
- Безопасность: `services/gateway/src/main/java/.../security/SecurityConfig.java`
- Фильтр заголовка: `.../filters/UserHeaderFilter.java`

Маршруты (пример):
- `GET /auctions/**` → Read‑Model Service (публично)
- `POST /auctions/{id}/bids` → Bidding Service (JWT)
- `GET /auctions/{id}/stream` → Notification Service (публично)
- `POST /auctions/**` → Auction Service (JWT)

Переменные окружения:
- `OAUTH_ISSUER_URL` — адрес Keycloak Issuer (по умолчанию `http://keycloak:8080/realms/auction`)
