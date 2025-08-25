package com.danimo.api_gateway.infraestructure.routing.spring.filters;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import org.springframework.core.io.buffer.DataBuffer;

import java.nio.charset.StandardCharsets;

@Component
public class ErrorPropagationFilter implements GlobalFilter, Ordered {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {
        return chain.filter(exchange)
                .onErrorResume(WebClientResponseException.class, ex -> {
                    ServerHttpResponse response = exchange.getResponse();

                    response.setStatusCode(ex.getStatusCode());
                    response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

                    byte[] errorBytes = ex.getResponseBodyAsByteArray();
                    if (errorBytes.length == 0) {
                        errorBytes = ("{\"error\": \"" + ex.getStatusText() + "\"}")
                                .getBytes(StandardCharsets.UTF_8);
                    }

                    DataBuffer buffer = response.bufferFactory().wrap(errorBytes);
                    return response.writeWith(Mono.just(buffer));
                });
    }

    @Override
    public int getOrder() {
        return -2;
    }
}
