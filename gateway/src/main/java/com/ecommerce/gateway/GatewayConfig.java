package com.ecommerce.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()

                // User-service
                .route("user-service", r -> r
                        .path("/users/**")
                        .filters(f -> f.rewritePath("/users(?<segment>/?.*)", "/api/users${segment}"))
                        .uri("lb://USER-SERVICE"))

                // Product-service
                .route("product-service", r -> r
                        .path("/products/**")
                        .filters(f -> f.rewritePath("/products(?<segment>/?.*)", "/api/products${segment}"))
                        .uri("lb://PRODUCT-SERVICE"))


                // Order-service (handles both /order and /cart)
                .route("order-service", r -> r
                        .path("/order/**", "/cart/**")
                        .filters(f -> f.rewritePath("/(?<segment>.*)", "/api/${segment}"))
                        .uri("lb://ORDER-SERVICE"))

                // Eureka dashboard root
                .route("eureka-server", r -> r
                        .path("/eureka/main")
                        .filters(f -> f.setPath("/"))
                        .uri("http://localhost:8761"))

                // Eureka static resources
                .route("eureka-server-static", r -> r
                        .path("/eureka/**")
                        .uri("http://localhost:8761"))

                .build();
    }
}