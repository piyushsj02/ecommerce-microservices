package com.ecommerce.gateway.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange
                        .pathMatchers(HttpMethod.GET, "/products", "/products/**")
                        .permitAll()

                        // Only ADMIN can create products
                        .pathMatchers(HttpMethod.POST, "/products", "/products/**")
                        .hasRole("ADMIN")

                        // Only ADMIN can update products
                        .pathMatchers(HttpMethod.PUT, "/products", "/products/**")
                        .hasRole("ADMIN")

                        // Only ADMIN can delete products
                        .pathMatchers(HttpMethod.DELETE, "/products", "/products/**")
                        .hasRole("ADMIN")


                        // =========================
                        // User APIs
                        // =========================

                        // Registration
                        .pathMatchers(HttpMethod.POST, "/users")
                        .permitAll()

                        // Logged-in USER or ADMIN can view users
                        .pathMatchers(HttpMethod.GET, "/users/**")
                        .hasAnyRole("USER", "ADMIN")

                        // Logged-in USER or ADMIN can update
                        .pathMatchers(HttpMethod.PUT, "/users/**")
                        .hasAnyRole("USER", "ADMIN")

                        // Only ADMIN can delete users
                        .pathMatchers(HttpMethod.DELETE, "/users/**")
                        .hasRole("ADMIN")


                        // Everything else requires authentication
                        .anyExchange()
                        .authenticated())


                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(grantedAuthoritiesExtractor())))
                .build();
    }

    private Converter<Jwt, Mono<AbstractAuthenticationToken>> grantedAuthoritiesExtractor() {

        ReactiveJwtAuthenticationConverter converter =
                new ReactiveJwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {

            Map<String, Object> resourceAccess =
                    jwt.getClaim("resource_access");

            Map<String, Object> ecomApp =
                    (Map<String, Object>) resourceAccess.get("ecom-app");

            List<String> roles =
                    (List<String>) ecomApp.get("roles");


            System.out.println("Extracted Roles: " + roles);


            return Flux.fromIterable(roles)
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role));
        });

        return converter;
    }
}