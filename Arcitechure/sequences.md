# Последовательности сценариев

## Ставка (bid)
1) Клиент отправляет POST `/auctions/{id}/bids` через Gateway (JWT)
2) Bidding Service:
   - проверяет идемпотентность `idem:{bidderId}:{auctionId}:{key}`
   - исполняет Lua для `auction:{id}:top`
   - публикует `bid.accepted` и `bid.placed` или `bid.rejected`
3) Notification Service получает событие и пушит SSE клиенту
4) Read‑Model Service обновляет проекцию

## Anti‑sniping
1) При `bid.accepted` Auction Service проверяет, попадает ли текущее время в окно анти‑снайпинга
2) Если да — обновляет `endAt` и публикует `auction.time-extended`
3) Read‑Model Service обновляет `endsIn`
4) Notification Service отправляет событие в SSE

## Завершение аукциона
1) По сработке шедулера/ручного вызова Auction Service публикует `auction.finished`
2) Read‑Model Service ставит статус FINISHED
3) Notification Service уведомляет через SSE
