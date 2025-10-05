# Notification Service

Мост между Kafka и фронтендом: подписывается на ключевые темы и отправляет SSE‑события клиентам, подписанным на конкретный `auctionId`.

- Контроллер/листенер: `services/notification-service/src/main/java/.../web/StreamController.java`
- Поддерживаемые SSE события: `bid-accepted`, `bid-rejected`, `auction-time-extended`, `auction-finished`
- Формат данных: JSON сериализация Avro‑объектов

Маршрут через Gateway:
- `GET /auctions/{id}/stream` (публичный доступ)
