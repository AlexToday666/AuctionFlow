package com.example.auction.auction.service;

import com.example.auction.auction.domain.Auction;
import com.example.auction.auction.domain.AuctionStatus;
import com.example.auction.auction.domain.OutboxEvent;
import com.example.auction.auction.repo.AuctionRepository;
import com.example.auction.auction.repo.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class AuctionService {
    private final AuctionRepository auctionRepository;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    private final long antiSnipingWindowSeconds;
    private final long antiSnipingExtendSeconds;

    public AuctionService(AuctionRepository auctionRepository,
                          OutboxRepository outboxRepository,
                          ObjectMapper objectMapper,
                          @Value("${auction.antiSniping.windowSeconds}") long antiSnipingWindowSeconds,
                          @Value("${auction.antiSniping.extendSeconds}") long antiSnipingExtendSeconds) {
        this.auctionRepository = auctionRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
        this.antiSnipingWindowSeconds = antiSnipingWindowSeconds;
        this.antiSnipingExtendSeconds = antiSnipingExtendSeconds;
    }

    @Transactional
    public Auction create(UUID sellerId, String title, String description, BigDecimal startPrice, BigDecimal step, String currency, OffsetDateTime startAt, OffsetDateTime endAt) {
        Auction a = new Auction();
        a.setId(UUID.randomUUID());
        a.setSellerId(sellerId);
        a.setTitle(title);
        a.setDescription(description);
        a.setStartPrice(startPrice);
        a.setMinStep(step);
        a.setCurrency(currency);
        a.setStatus(AuctionStatus.DRAFT);
        a.setStartAt(startAt);
        a.setEndAt(endAt);
        a.setCreatedAt(OffsetDateTime.now());

        auctionRepository.save(a);

        Map<String, Object> payload = new HashMap<>();
        payload.put("auctionId", a.getId().toString());
        payload.put("sellerId", sellerId.toString());
        payload.put("title", title);
        payload.put("startAt", startAt.toString());
        payload.put("endAt", endAt.toString());
        payload.put("startPrice", startPrice.toString());
        payload.put("step", step.toString());
        payload.put("currency", currency);
        enqueueOutbox(a.getId(), "auction.created", payload);

        return a;
    }

    @Transactional
    public Auction activate(UUID id) {
        Auction a = auctionRepository.findById(id).orElseThrow();
        a.setStatus(AuctionStatus.ACTIVE);
        a.setUpdatedAt(OffsetDateTime.now());
        return a;
    }

    @Transactional
    public Auction finish(UUID id, UUID winnerId, BigDecimal finalPrice) {
        Auction a = auctionRepository.findById(id).orElseThrow();
        a.setStatus(AuctionStatus.FINISHED);
        a.setUpdatedAt(OffsetDateTime.now());

        Map<String, Object> payload = new HashMap<>();
        payload.put("auctionId", a.getId().toString());
        payload.put("winnerId", winnerId != null ? winnerId.toString() : null);
        payload.put("finalPrice", finalPrice != null ? finalPrice.toString() : null);
        payload.put("finishedAt", OffsetDateTime.now().toString());
        enqueueOutbox(a.getId(), "auction.finished", payload);
        return a;
    }

    @Transactional
    public void onBidAcceptedExtendIfNeeded(UUID auctionId) {
        Auction a = auctionRepository.findById(auctionId).orElse(null);
        if (a == null || a.getStatus() != AuctionStatus.ACTIVE) return;
        OffsetDateTime now = OffsetDateTime.now();
        long secondsLeft = java.time.Duration.between(now, a.getEndAt()).getSeconds();
        if (secondsLeft <= antiSnipingWindowSeconds) {
            OffsetDateTime oldEnd = a.getEndAt();
            OffsetDateTime newEnd = oldEnd.plusSeconds(antiSnipingExtendSeconds);
            a.setEndAt(newEnd);
            a.setUpdatedAt(now);
            Map<String, Object> payload = new HashMap<>();
            payload.put("auctionId", a.getId().toString());
            payload.put("oldEndAt", oldEnd.toString());
            payload.put("newEndAt", newEnd.toString());
            payload.put("reason", "anti-sniping");
            enqueueOutbox(a.getId(), "auction.time-extended", payload);
        }
    }

    private void enqueueOutbox(UUID aggregateId, String eventType, Map<String, Object> payload) {
        OutboxEvent e = new OutboxEvent();
        e.setId(UUID.randomUUID());
        e.setAggregateType("auction");
        e.setAggregateId(aggregateId.toString());
        e.setEventType(eventType);
        try {
            e.setPayloadJson(objectMapper.writeValueAsString(payload));
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
        e.setCreatedAt(OffsetDateTime.now());
        outboxRepository.save(e);
    }
}

