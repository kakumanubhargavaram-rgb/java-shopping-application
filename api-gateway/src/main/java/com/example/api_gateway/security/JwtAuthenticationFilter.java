package com.example.api_gateway.security;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Set;



@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Set<String> SERVICE_API_DOCS_PATHS = Set.of(
            "/user-service/v3/api-docs",
            "/product-service/v3/api-docs",
            "/order-service/v3/api-docs",
            "/payment-service/v3/api-docs"
    );

    @Autowired
    private JwtUtil jwtUtil;



    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {


        String path =
                exchange.getRequest()
                        .getURI()
                        .getPath();

        if (isPublicDocumentationPath(path)) {
            return chain.filter(exchange);
        }

        // Allow login and registration without token
        if(path.startsWith("/auth/")) {

            return chain.filter(exchange);
        }



        String authHeader =
                exchange.getRequest()
                        .getHeaders()
                        .getFirst(HttpHeaders.AUTHORIZATION);



        if(authHeader == null ||
                !authHeader.startsWith("Bearer ")) {


            exchange.getResponse()
                    .setStatusCode(HttpStatus.UNAUTHORIZED);


            return exchange.getResponse()
                    .setComplete();
        }



        String token =
                authHeader.substring(7);



        if(!jwtUtil.validateToken(token)) {


            exchange.getResponse()
                    .setStatusCode(HttpStatus.UNAUTHORIZED);


            return exchange.getResponse()
                    .setComplete();

        }



        return chain.filter(exchange);
    }



    @Override
    public int getOrder() {

        return -1;
    }

    private boolean isPublicDocumentationPath(String path) {
        return path.equals("/swagger-ui.html")
                || path.startsWith("/swagger-ui/")
                || path.equals("/v3/api-docs")
                || path.startsWith("/v3/api-docs/")
                || SERVICE_API_DOCS_PATHS.contains(path);
    }
}