package com.example.auction.gateway.filters;

import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import reactor.core.publisher.Mono;

@Component
public class UserHeaderFilter implements GlobalFilter, Ordered {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {
        return exchange.getPrincipal()
                .cast(Authentication.class)
                .map(Authentication::getPrincipal)
                .cast(Jwt.class)
                .map(jwt -> jwt.getClaimAsString("sub"))
                .defaultIfEmpty(null)
                .flatMap(sub -> {
                    ServerHttpRequest req = exchange.getRequest();
                    ServerHttpRequest.Builder builder = req.mutate();
                    if (sub != null && req.getHeaders().getFirst("X-User-Id") == null) {
                        builder.header("X-User-Id", sub);
                    }
                    return chain.filter(exchange.mutate().request(builder.build()).build());
                });
    }

    @Override
    public int getOrder() {
        return -1;
    }
}

