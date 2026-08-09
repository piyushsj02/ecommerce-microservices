package com.ecommerce.order.controller;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/message")
@RefreshScope
public class MessageController {

    @Value("${app.message}")
    private String message;

    @GetMapping
    @RateLimiter(name = "myRateLimiter", fallbackMethod = "getMessageFallback")
    public String test() {
        return message;
    }

    public String getMessageFallback(Exception e) {
        return "Hello Fallback!";
    }
}