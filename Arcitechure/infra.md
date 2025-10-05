# Инфраструктура (Docker Compose)

Сервисы:
- Postgres: БД `auction`, `readmodel`; начальная инициализация `infra/postgres-init/init.sql`
- Redis: кэш, идемпотентность и атомарность ставок
- Kafka (KRaft): брокер, внешний порт 9094 для локальных инструментов
- Schema Registry: `http://schema-registry:8081` для сервисов
- Keycloak: dev‑режим, импорт realm `auction` (админ: admin/admin)
- Jaeger: UI на `http://localhost:16686` (подключение трейсинга планируется)
- Frontend + Gateway + backend‑сервисы

Важные переменные окружения в compose:
- `KAFKA_BOOTSTRAP` — адрес брокера для сервисов (`kafka:9092`)
- `SCHEMA_REGISTRY_URL` — `http://schema-registry:8081`
- `OAUTH_ISSUER_URL` — `http://keycloak:8080/realms/auction`
