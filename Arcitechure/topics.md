# Kafka темы и контракты

Ключи сообщений — `auctionId` (гарантирует порядок событий в пределах аукциона). Схемы описаны в Avro в модуле `libs/events`.

Темы:
- `auction.created {auctionId, sellerId, title, startAt, endAt, startPrice, step, currency}`
- `auction.time-extended {auctionId, oldEndAt, newEndAt, reason}`
- `auction.finished {auctionId, winnerId?, finalPrice?, finishedAt}`
- `bid.placed {bidId, auctionId, bidderId, amount, placedAt, idempotencyKey}`
- `bid.accepted {bidId, auctionId, amount, isLeading, outbidUserId?}`
- `bid.rejected {bidId, auctionId, reason}`

Рекомендации:
- Ретеншн и DLQ настраиваются на уровне брокера/консьюмера (планируется)
- Эволюция схем — только добавление полей с default
