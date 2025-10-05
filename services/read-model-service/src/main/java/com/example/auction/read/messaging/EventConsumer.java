package com.example.auction.read.messaging;

import com.example.auction.read.domain.ReadAuction;
import com.example.auction.read.repo.ReadAuctionRepository;
import com.example.auction.events.AuctionCreated;
import com.example.auction.events.AuctionFinished;
import com.example.auction.events.AuctionTimeExtended;
import com.example.auction.events.BidAccepted;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Component
public class EventConsumer {
    private static final Logger log = LoggerFactory.getLogger(EventConsumer.class);
    private final ReadAuctionRepository repo;

    public EventConsumer(ReadAuctionRepository repo) {
        this.repo = repo;
    }

    @KafkaListener(topics = "auction.created", groupId = "read-model")
    @Transactional
    public void onCreated(AuctionCreated ev) {
        ReadAuction r = new ReadAuction();
        r.setId(UUID.fromString(ev.getAuctionId()));
        r.setTitle(ev.getTitle());
        r.setPriceCurrent(new BigDecimal(ev.getStartPrice()));
        r.setBidsCount(0);
        r.setEndsIn(OffsetDateTime.parse(ev.getEndAt()));
        r.setStatus("ACTIVE");
        repo.save(r);
    }

    @KafkaListener(topics = "bid.accepted", groupId = "read-model")
    @Transactional
    public void onBidAccepted(BidAccepted ev, org.apache.kafka.clients.consumer.ConsumerRecord<String, Object> record) {
        String auctionId = record.key();
        repo.findById(UUID.fromString(auctionId)).ifPresent(r -> {
            r.setPriceCurrent(new BigDecimal(ev.getAmount()));
            r.setBidsCount(r.getBidsCount() + 1);
            repo.save(r);
        });
    }

    @KafkaListener(topics = "auction.time-extended", groupId = "read-model")
    @Transactional
    public void onExtended(AuctionTimeExtended ev, org.apache.kafka.clients.consumer.ConsumerRecord<String, Object> record) {
        String auctionId = record.key();
        repo.findById(UUID.fromString(auctionId)).ifPresent(r -> {
            r.setEndsIn(OffsetDateTime.parse(ev.getNewEndAt()));
            repo.save(r);
        });
    }

    @KafkaListener(topics = "auction.finished", groupId = "read-model")
    @Transactional
    public void onFinished(AuctionFinished ev, org.apache.kafka.clients.consumer.ConsumerRecord<String, Object> record) {
        String auctionId = record.key();
        repo.findById(UUID.fromString(auctionId)).ifPresent(r -> {
            r.setStatus("FINISHED");
            repo.save(r);
        });
    }
}
