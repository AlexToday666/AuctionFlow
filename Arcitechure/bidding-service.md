# Bidding Service

Принимает ставки, выполняет идемпотентность и атомарную проверку лидерства через Redis и Lua. Публикует события ставок в Kafka (Avro).

Основные части:
- REST: `services/bidding-service/src/main/java/.../web/BidController.java`
- Redis Lua скрипт: `.../resources/scripts/top_bid.lua`
- Конфигурация скрипта: `.../config/RedisConfig.java`

Поток при ставке:
1) Проверка идемпотентности по ключу `idem:{bidderId}:{auctionId}:{key}` (TTL 5 минут)
2) Lua‑скрипт атомарно сравнивает и обновляет `auction:{id}:top`
3) Публикация событий:
   - `bid.rejected` при ставке ниже текущей
   - `bid.accepted` и `bid.placed` при принятии

Замечания:
- Минимальный шаг и статусы аукциона могут быть учтены в следующей итерации (доп. валидация)
