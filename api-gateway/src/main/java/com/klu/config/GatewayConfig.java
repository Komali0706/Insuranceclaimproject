package com.klu.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {

        return builder.routes()

                .route("customer-service", r -> r
                        .path("/api/customers/**")
                        .uri("lb://CUSTOMER-SERVICE"))

                .route("claim-service", r -> r
                        .path("/api/claims/**")
                        .uri("lb://CLAIM-SERVICE"))

                .route("policy-service", r -> r
                        .path("/api/policies/**")
                        .uri("lb://POLICY-SERVICE"))

                .route("settlement-service", r -> r
                        .path("/api/settlements/**")
                        .uri("lb://SETTLEMENT-SERVICE"))

                .route("auth-service", r -> r
                        .path("/auth/**")
                        .uri("lb://AUTH-SERVICE"))

                .build();
    }
}