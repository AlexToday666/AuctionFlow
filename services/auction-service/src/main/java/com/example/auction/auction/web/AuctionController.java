package com.example.auction.auction.web;

import com.example.auction.auction.domain.Auction;
import com.example.auction.auction.service.AuctionService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auctions")
@Validated
public class AuctionController {
    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateAuctionReq req) {
        Auction a = auctionService.create(
                UUID.fromString(req.sellerId),
                req.title,
                req.description,
                new BigDecimal(req.startPrice),
                new BigDecimal(req.minStep),
                req.currency,
                OffsetDateTime.parse(req.startAt),
                OffsetDateTime.parse(req.endAt)
        );
        return ResponseEntity.ok(Map.of("id", a.getId()));
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<?> activate(@PathVariable("id") UUID id) {
        auctionService.activate(id);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/internal/{id}/finish")
    public ResponseEntity<?> finish(@PathVariable("id") UUID id) {
        auctionService.finish(id, null, null);
        return ResponseEntity.accepted().build();
    }

    public static class CreateAuctionReq {
        @NotBlank public String sellerId;
        @NotBlank public String title;
        public String description;
        @NotBlank public String startPrice;
        @NotBlank public String minStep;
        @NotBlank public String currency;
        @NotNull public String startAt;
        @NotNull public String endAt;
    }
}

