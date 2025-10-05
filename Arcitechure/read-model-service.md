# Read‑Model Service

Потребляет события и строит материализованную проекцию для быстрых GET‑запросов.

- Сущность: `services/read-model-service/src/main/java/.../domain/ReadAuction.java`
- Консюмеры: `.../messaging/EventConsumer.java`
- REST: `.../web/ReadController.java`
- Миграция: `.../resources/db/migration/V1__init.sql`

События → обновления:
- `auction.created` → создание записи с начальными полями
- `bid.accepted` → обновление цены и счётчика ставок
- `auction.time-extended` → обновление `endsIn`
- `auction.finished` → статус FINISHED
