package com.example.auction.auction.messaging;

import com.example.auction.auction.service.AuctionService;
import com.example.auction.events.BidAccepted;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class BidAcceptedListener {
    private static final Logger log = LoggerFactory.getLogger(BidAcceptedListener.class);
    private final AuctionService auctionService;

    public BidAcceptedListener(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    @KafkaListener(topics = "bid.accepted", groupId = "auction-service")
    public void onBidAccepted(BidAccepted msg) {
        try {
            String auctionId = msg.getAuctionId();
            if (auctionId != null) {
                auctionService.onBidAcceptedExtendIfNeeded(UUID.fromString(auctionId));
            }
        } catch (Exception e) {
            log.error("Failed to process bid.accepted: {}", e.getMessage());
        }
    }
}
