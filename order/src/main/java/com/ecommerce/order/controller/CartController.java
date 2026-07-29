package com.ecommerce.order.controller;


import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.dto.CartItemResponse;
import com.ecommerce.order.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;


    @PostMapping
    public ResponseEntity<String> addToCart(
            @RequestHeader("X-User-ID") Long userId,
            @RequestBody CartItemRequest cartItemRequest) {

        if (!cartService.addToCart(userId, cartItemRequest)) {
            return ResponseEntity.badRequest().body("Product out of stock or User not found or Product not found");

        }
        return ResponseEntity.status(HttpStatus.CREATED).body("Product added successfully");

    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getCartItems(@PathVariable Long userId) {
        List<CartItemResponse> cart = cartService.getCartByUserId(userId);
        if (cart == null) return ResponseEntity.badRequest().body("User not found");
        if (cart.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cart is Empty");
        return ResponseEntity.ok(cart);

    }

    @DeleteMapping("items/{productId}")
    public ResponseEntity<String> removeFromCart(
            @RequestHeader("X-User-ID") Long userId,
            @PathVariable Long productId) {

        boolean deleted = cartService.deleteItemFromCart(userId, productId);

        return deleted ?
                ResponseEntity.status(HttpStatus.NO_CONTENT).body("Product removed successfully") :
                ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found or Product not found");
    }

}
