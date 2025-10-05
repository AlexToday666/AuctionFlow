package com.example.auction.auction.messaging;

import com.example.auction.auction.domain.OutboxEvent;
import com.example.auction.auction.repo.OutboxRepository;
import com.example.auction.events.AuctionCreated;
import com.example.auction.events.AuctionFinished;
import com.example.auction.events.AuctionTimeExtended;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@EnableScheduling
public class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OutboxPublisher(OutboxRepository outboxRepository, KafkaTemplate<String, Object> kafkaTemplate) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    @Scheduled(fixedDelay = 1000)
    public void publish() {
        List<OutboxEvent> batch = outboxRepository.findTop20ByPublishedAtIsNullOrderByCreatedAtAsc();
        for (OutboxEvent e : batch) {
            String topic = e.getEventType();
            try {
                Object value = toAvroRecord(e);
                kafkaTemplate.send(new ProducerRecord<>(topic, e.getAggregateId(), value));
                e.setPublishedAt(OffsetDateTime.now());
                log.info("Published {} for aggregate {}", e.getEventType(), e.getAggregateId());
            } catch (Exception ex) {
                log.error("Failed to publish {}: {}", e.getEventType(), ex.getMessage());
            }
        }
    }

    private Object toAvroRecord(OutboxEvent e) throws Exception {
        var map = objectMapper.readValue(e.getPayloadJson(), java.util.Map.class);
        switch (e.getEventType()) {
            case "auction.created" -> {
                AuctionCreated ac = new AuctionCreated();
                ac.setAuctionId((String) map.get("auctionId"));
                ac.setSellerId((String) map.get("sellerId"));
                ac.setTitle((String) map.get("title"));
                ac.setStartAt((String) map.get("startAt"));
                ac.setEndAt((String) map.get("endAt"));
                ac.setStartPrice((String) map.get("startPrice"));
                ac.setStep((String) map.get("step"));
                ac.setCurrency((String) map.get("currency"));
                return ac;
            }
            case "auction.time-extended" -> {
                AuctionTimeExtended at = new AuctionTimeExtended();
                at.setAuctionId((String) map.get("auctionId"));
                at.setOldEndAt((String) map.get("oldEndAt"));
                at.setNewEndAt((String) map.get("newEndAt"));
                at.setReason((String) map.get("reason"));
                return at;
            }
            case "auction.finished" -> {
                AuctionFinished af = new AuctionFinished();
                af.setAuctionId((String) map.get("auctionId"));
                af.setWinnerId((String) map.get("winnerId"));
                af.setFinalPrice((String) map.get("finalPrice"));
                af.setFinishedAt((String) map.get("finishedAt"));
                return af;
            }
            default -> throw new IllegalArgumentException("Unsupported event_type: " + e.getEventType());
        }
    }
}
