package com.example.auction.read.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "read_auction")
public class ReadAuction {
    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;
    private String title;
    @Column(name = "price_current", precision = 19, scale = 2)
    private BigDecimal priceCurrent;
    @Column(name = "bids_count")
    private long bidsCount;
    @Column(name = "ends_in")
    private OffsetDateTime endsIn;
    @Column(name = "top_bidder_id")
    private String topBidderId;
    private String status;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public BigDecimal getPriceCurrent() { return priceCurrent; }
    public void setPriceCurrent(BigDecimal priceCurrent) { this.priceCurrent = priceCurrent; }
    public long getBidsCount() { return bidsCount; }
    public void setBidsCount(long bidsCount) { this.bidsCount = bidsCount; }
    public OffsetDateTime getEndsIn() { return endsIn; }
    public void setEndsIn(OffsetDateTime endsIn) { this.endsIn = endsIn; }
    public String getTopBidderId() { return topBidderId; }
    public void setTopBidderId(String topBidderId) { this.topBidderId = topBidderId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

