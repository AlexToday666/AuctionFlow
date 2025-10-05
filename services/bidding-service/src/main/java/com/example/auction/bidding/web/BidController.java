package com.example.auction.bidding.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auctions")
@Validated
public class BidController {
    private static final Logger log = LoggerFactory.getLogger(BidController.class);
    private final StringRedisTemplate redis;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final org.springframework.data.redis.core.script.RedisScript<Long> topBidScript;

    public BidController(StringRedisTemplate redis,
                         KafkaTemplate<String, Object> kafkaTemplate,
                         org.springframework.data.redis.core.script.RedisScript<Long> topBidScript) {
        this.redis = redis;
        this.kafkaTemplate = kafkaTemplate;
        this.topBidScript = topBidScript;
    }

    @PostMapping("/{auctionId}/bids")
    public ResponseEntity<?> placeBid(@PathVariable("auctionId") String auctionId,
                                      @RequestHeader(value = "X-User-Id", required = false) String userId,
                                      @RequestBody BidReq req) {
        String bidderId = StringUtils.defaultIfBlank(userId, UUID.randomUUID().toString());
        String idemKey = String.format("idem:%s:%s:%s", bidderId, auctionId, req.idempotencyKey);
        Boolean ok = redis.opsForValue().setIfAbsent(idemKey, "1", Duration.ofMinutes(5));
        if (Boolean.FALSE.equals(ok)) {
            return ResponseEntity.status(409).body(Map.of("error", "duplicate"));
        }

        String topKey = String.format("auction:%s:top", auctionId);
        BigDecimal amount = new BigDecimal(req.amount);
        Long updated = redis.execute(topBidScript, java.util.Collections.singletonList(topKey), amount.toString());
        if (updated == null || updated == 0L) {
            // reject
            com.example.auction.events.BidRejected rej = new com.example.auction.events.BidRejected();
            rej.setBidId(UUID.randomUUID().toString());
            rej.setAuctionId(auctionId);
            rej.setReason("too_low");
            kafkaTemplate.send("bid.rejected", auctionId, rej);
            return ResponseEntity.badRequest().body(Map.of("reason", "too_low"));
        }

        // accept
        com.example.auction.events.BidAccepted acc = new com.example.auction.events.BidAccepted();
        acc.setBidId(UUID.randomUUID().toString());
        acc.setAuctionId(auctionId);
        acc.setAmount(amount.toString());
        acc.setIsLeading(true);
        acc.setOutbidUserId(null);
        kafkaTemplate.send("bid.accepted", auctionId, acc);

        // also emit placed
        com.example.auction.events.BidPlaced placed = new com.example.auction.events.BidPlaced();
        placed.setBidId(UUID.randomUUID().toString());
        placed.setAuctionId(auctionId);
        placed.setBidderId(bidderId);
        placed.setAmount(amount.toString());
        placed.setPlacedAt(OffsetDateTime.now().toString());
        placed.setIdempotencyKey(req.idempotencyKey);
        kafkaTemplate.send("bid.placed", auctionId, placed);

        return ResponseEntity.ok(Map.of("status", "accepted", "amount", amount));
    }

    public static class BidReq {
        @NotBlank public String amount;
        @NotBlank public String idempotencyKey;
    }
}
