package com.ibs.interview_scheduler_gateway.filter;

import com.ibs.interview_scheduler_gateway.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@Order(1)
public class AuthenticationFilter implements GlobalFilter {

    private final JwtUtil jwtUtil;
    public AuthenticationFilter(JwtUtil jwtUtil){
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        if (path.matches(".*/auth/.*") || path.toLowerCase().contains(".*/auth/.*"))  {
            return chain.filter(exchange);
        }
        // Extract Authorization header
        String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        try {
            String token = authHeader.substring(7);
            Claims claims = jwtUtil.validateToken(token);
            String userName = claims.getSubject();
            List<?> rawRoles = claims.get("roles", List.class);
            List<String> roles = rawRoles != null
                    ? rawRoles.stream().map(Object::toString).toList()
                    : List.of();
            String role = !roles.isEmpty() ? roles.getFirst() : null;
            Object userId = claims.get("userId");
            ServerHttpRequest mutatedRequest = exchange.getRequest()
                    .mutate()
                    .header("X-User-Name", userName != null ? userName : "")
                    .header("X-User-Role", role != null ? role : "")
                    .header("X-User-Id", userId != null ? userId.toString() : "")
                    .build();
            exchange.getAttributes().put("claims", claims);
            return chain.filter(exchange.mutate().request(mutatedRequest).build());
        } catch (Exception e) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }
}
