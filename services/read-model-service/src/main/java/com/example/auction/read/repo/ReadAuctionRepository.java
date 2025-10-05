package com.example.auction.read.repo;

import com.example.auction.read.domain.ReadAuction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ReadAuctionRepository extends JpaRepository<ReadAuction, UUID> {
}

