# Real‑Time Auction House

Платформа аукционов в реальном времени с анти‑снайпингом, стримингом событий через Kafka и проекциями для быстрых чтений. Монорепозиторий на Gradle с микросервисами Spring Boot, инфраструктура в Docker Compose, фронтенд на React.

Сопроводительная архитектурная документация находится в каталоге `Arcitechure/` (обзор архитектуры, описание узлов, события и последовательности).

## Ключевые возможности
- Event‑driven ядро: бизнес‑события в Kafka (Avro + Schema Registry)
- Outbox в Auction Service (транзакционная публикация)
- Bidding: идемпотентность (Redis), атомарная проверка ставки (Lua), rate‑limit заготовка
- Anti‑sniping: продление таймера при валидной ставке в конце окна
- Read‑model: проекция для быстрого листинга/деталей
- Real‑time UI: серверные события (SSE) через Notification Service
- Безопасность: Keycloak + JWT, в Gateway пробрасывается `X-User-Id`

## Сервисы и модули
- `libs/events` — Avro‑схемы доменных событий
- `services/gateway` — API Gateway (Spring Cloud Gateway, OAuth2 Resource Server)
- `services/auction-service` — аукционы, Outbox, анти‑снайпинг
- `services/bidding-service` — приём ставок, Redis идемпотентность, Lua для top‑bid
- `services/notification-service` — Kafka → SSE для фронтенда
- `services/read-model-service` — потребитель событий, материализованная проекция + REST
- `frontend` — React + Vite, страница ленты и карточки с SSE

## Инфраструктура (Docker Compose)
- Postgres (`auction`, `readmodel`), Redis
- Kafka (KRaft), Confluent Schema Registry
- Keycloak (realm `auction`), Jaeger (подключение планируется)

## Быстрый старт
1) Запуск стека
- `docker compose up -d --build`

2) Эндпоинты
- Gateway: `http://localhost:8080`
- Frontend: `http://localhost:3000`
- Read Model API: `http://localhost:8081`
- Auction Service: `http://localhost:8082`
- Bidding Service: `http://localhost:8083`
- Notification SSE: `http://localhost:8084`
- Kafka (внешний): `localhost:9094`
- Schema Registry: `http://localhost:8081` (внутренняя сеть компоуз)
- Keycloak: `http://localhost:8085` (логин: `admin`/`admin`)

3) Аутентификация (для POST/PUT)
- Realm: `auction`, демо‑пользователь: `alice` / `password`
- Получите JWT в Keycloak (UI или password grant для dev)
- Передавайте `Authorization: Bearer <token>` в запросах на мутации

4) Базовые сценарии
- Создать аукцион: POST `http://localhost:8082/auctions`
- Активировать: POST `http://localhost:8082/auctions/{id}/activate`
- Поставить ставку: POST `http://localhost:8080/auctions/{id}/bids` (через Gateway с JWT)
- Подписаться на обновления: `http://localhost:8080/auctions/{id}/stream` (SSE)
- Список/детали: `GET http://localhost:8081/auctions`, `GET .../auctions/{id}`

## Kafka события (темы)
- `auction.created`, `auction.time-extended`, `auction.finished`
- `bid.placed`, `bid.accepted`, `bid.rejected`
Ключ: `auctionId` (для упорядоченной обработки по аукциону). Схемы — Avro в `libs/events`.

## Хранилища и ключи Redis
- Postgres: мастер‑схемы в сервисах (Flyway миграции)
- Read‑model: таблица `read_auction`
- Redis ключи:
  - `auction:{id}:top` — текущая лучшая ставка
  - `idem:{bidderId}:{auctionId}:{key}` — идемпотентность (TTL 5 минут)

## Разработка
- Java 21, Gradle 8.9, Node 20 (для фронта)
- Сборка: `gradle build`
- Запуск сервиса: `gradle :services:auction-service:bootRun`

## Дальнейшие планы
- Отчётность и метрики (Prometheus + Grafana), трассировка (OpenTelemetry + Jaeger)
- Перевод оставшихся продюсеров/консюмеров на Avro end‑to‑end (везде)
- Улучшение правил торгов, валидации и блокировок (шаг, статусы, дедлайны)
- Контракты (Spring Cloud Contract), интеграционные тесты (Testcontainers)

Подробная архитектура и описание узлов — в `Arcitechure/`.
