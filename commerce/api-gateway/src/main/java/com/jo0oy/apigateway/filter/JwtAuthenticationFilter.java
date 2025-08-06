package com.jo0oy.apigateway.filter;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.client.loadbalancer.reactive.ReactorLoadBalancerExchangeFilterFunction;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Map;


@Component
public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {

    @LoadBalanced
    private final WebClient webClient;

    private static final String USER_SERVICE_BASE_URL = "http://user-service";

    public JwtAuthenticationFilter(ReactorLoadBalancerExchangeFilterFunction lbFunction) {
        super(Config.class);

        this.webClient = WebClient.builder()
            .filter(lbFunction)
            .baseUrl(USER_SERVICE_BASE_URL)
            .build();
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            var authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
            if(authHeader != null && authHeader.startsWith("Bearer ")) {
                var token = authHeader.substring(7);

                return validateToken(token)
                    .flatMap(userId -> proceedWithUserId(userId, exchange, chain))
                    .switchIfEmpty(chain.filter(exchange)) // If token is invalid, continue without setting userId
                    .onErrorResume(e -> handleAuthenticationError(exchange, e)); // handle errors
            }

            return chain.filter(exchange);
        };
    }

    private Mono<Void> handleAuthenticationError(ServerWebExchange exchange, Throwable e) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);

        return exchange.getResponse().setComplete();
    }

    private Mono<Void> proceedWithUserId(Long userId, ServerWebExchange exchange, GatewayFilterChain chain) {
        exchange.getRequest().mutate().header("X-USER-ID", String.valueOf(userId)).build();
        return chain.filter(exchange);
    }

    private Mono<Long> validateToken(String token) {
        return webClient.post()
            .uri("/token/validate")
            .bodyValue("{\"token\":\"" + token + "\"}")
            .header("Content-Type", "application/json")
            .retrieve()
            .bodyToMono(Map.class)
            .map(response -> Long.valueOf(response.get("id").toString()) );
    }


    public static class Config {
        // 필터 구성을 위한 설정 클래스
    }
}
