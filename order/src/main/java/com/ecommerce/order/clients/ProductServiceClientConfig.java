package com.ecommerce.order.clients;

import org.springframework.cloud.client.loadbalancer.LoadBalancerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.util.Optional;

@Configuration
public class ProductServiceClientConfig {

    // NO @Bean HERE! This prevents Eureka from stealing it.
    // We inject Spring's built-in LoadBalancerInterceptor to handle the Eureka routing.
    @Bean
    public ProductServiceClient productServiceInterface(LoadBalancerInterceptor loadBalancerInterceptor) {

        // Build an isolated client manually and attach the load balancer interceptor
        RestClient restClient = RestClient.builder()
                .baseUrl("http://product-service")
                .requestInterceptor(loadBalancerInterceptor) // Intercepts and resolves Eureka names
                .defaultStatusHandler(HttpStatusCode::is4xxClientError,
                        ((request, response) -> Optional.empty()))
                .build();

        RestClientAdapter adapter = RestClientAdapter.create(restClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory
                .builderFor(adapter)
                .build();

        return factory.createClient(ProductServiceClient.class);
    }
}
