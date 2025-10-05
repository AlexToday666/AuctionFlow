package com.example.auction.read.web;

import com.example.auction.read.domain.ReadAuction;
import com.example.auction.read.repo.ReadAuctionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/auctions")
public class ReadController {
    private final ReadAuctionRepository repo;

    public ReadController(ReadAuctionRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public Page<ReadAuction> list(@RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "20") int size) {
        return repo.findAll(PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    public ReadAuction get(@PathVariable("id") UUID id) {
        return repo.findById(id).orElseThrow();
    }
}

