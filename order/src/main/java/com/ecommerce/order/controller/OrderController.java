package com.ecommerce.order.controller;


import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestHeader("X-User-ID") Long userId) {
        Optional<OrderResponse> orderResponse = orderService.createOrder(userId);
        if (orderResponse.isPresent()) {
            return new ResponseEntity<>(orderResponse.get(), HttpStatus.CREATED);
        }
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);

    }

//    @GetMapping
//    public ResponseEntity<?> getOrder(@RequestHeader("X-User-ID") String userId) {
//        List<OrderResponse> existingOrders = orderService.getOrderbyId(userId);
//        if (existingOrders.size() > 0) {
//            return new ResponseEntity<>(existingOrders, HttpStatus.OK);
//        }
//        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No Orders Found for User with id : " + userId);
//    }
}
