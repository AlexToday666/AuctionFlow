package com.example.auction.notification.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@Component
public class StreamController {
    private static final Logger log = LoggerFactory.getLogger(StreamController.class);
    private final Map<String, Sinks.Many<String>> sinks = new ConcurrentHashMap<>();

    @GetMapping(value = "/auctions/{id}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@PathVariable("id") String auctionId) {
        Sinks.Many<String> sink = sinks.computeIfAbsent(auctionId, k -> Sinks.many().multicast().onBackpressureBuffer());
        // heartbeat to keep connection alive
        Flux<String> heartbeat = Flux.interval(Duration.ofSeconds(15)).map(i -> "event: ping\n\n");
        return Flux.merge(sink.asFlux(), heartbeat);
    }

    @KafkaListener(topics = {"bid.accepted", "bid.rejected", "auction.time-extended", "auction.finished"}, groupId = "notification-service")
    public void onEvent(Object payload, org.apache.kafka.clients.consumer.ConsumerRecord<String, Object> record) {
        String auctionId = record.key();
        Sinks.Many<String> sink = sinks.get(auctionId);
        if (sink != null) {
            String eventName = record.topic().replace('.', '-');
            String json = toJson(payload);
            String sse = "event: " + eventName + "\n" + "data: " + json + "\n\n";
            sink.tryEmitNext(sse);
        }
    }

    private static String toJson(Object o) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(o);
        } catch (Exception e) {
            return "{}";
        }
    }
}
