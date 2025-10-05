# Auction Service

Отвечает за создание/активацию/завершение аукционов, анти‑снайпинг и публикацию доменных событий через Outbox.

- Доменная модель: `services/auction-service/src/main/java/.../domain/Auction.java`
- REST: `.../web/AuctionController.java`
- Anti‑sniping обработка: `.../messaging/BidAcceptedListener.java`
- Outbox таблица и публикация: `.../domain/OutboxEvent.java`, `.../messaging/OutboxPublisher.java`
- Миграции: `.../resources/db/migration/V1__init.sql`

События:
- `auction.created` — создание аукциона
- `auction.time-extended` — продление из‑за анти‑снайпинга
- `auction.finished` — завершение аукциона

Конфигурация анти‑снайпинга:
- `auction.antiSniping.windowSeconds`
- `auction.antiSniping.extendSeconds`
