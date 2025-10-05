package com.example.auction.auction.repo;

import com.example.auction.auction.domain.Auction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuctionRepository extends JpaRepository<Auction, UUID> {
}

