// FILE: api-gateway/src/main/java/com/thesis/gateway/filter/SessionForwardingFilter.java

package com.thesis.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class SessionForwardingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();

        // Get Cookie header from the incoming browser request
        String cookieHeader = request.getHeaders().getFirst(HttpHeaders.COOKIE);

        if (cookieHeader != null && !cookieHeader.isBlank()) {
            // Mutate the request to explicitly include the Cookie header
            // so JSESSIONID is forwarded to the downstream service
            ServerHttpRequest mutatedRequest = request.mutate()
                    .header(HttpHeaders.COOKIE, cookieHeader)
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());
        }

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -100; // Run before routing filters
    }
}