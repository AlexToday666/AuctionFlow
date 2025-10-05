# Конфигурация и переменные окружения

## Gateway
- `OAUTH_ISSUER_URL` — URL Issuer Keycloak (по умолчанию `http://keycloak:8080/realms/auction`)

## Auction Service
- `DB_URL`, `DB_USER`, `DB_PASSWORD`
- `KAFKA_BOOTSTRAP`, `SCHEMA_REGISTRY_URL`
- `ANTI_SNIPING_WINDOW_SECONDS`, `ANTI_SNIPING_EXTEND_SECONDS`

## Bidding Service
- `REDIS_HOST`, `REDIS_PORT`
- `KAFKA_BOOTSTRAP`, `SCHEMA_REGISTRY_URL`

## Read‑Model Service
- `DB_URL`, `DB_USER`, `DB_PASSWORD`
- `KAFKA_BOOTSTRAP`, `SCHEMA_REGISTRY_URL`

## Notification Service
- `KAFKA_BOOTSTRAP`, `SCHEMA_REGISTRY_URL`

## Frontend
- `VITE_API_BASE` — базовый адрес API (в docker‑compose указывает на `http://api-gateway:8080`)
