package com.delulufoods.order.controller;

import com.delulufoods.order.dto.request.AddToCartRequest;
import com.delulufoods.order.dto.response.ApiResponse;
import com.delulufoods.order.dto.response.CartResponse;
import com.delulufoods.order.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Cart operations.
 *
 * Base URL: /api/v1/cart
 *
 * GET    /                        - View cart
 * POST   /items                   - Add item to cart
 * PUT    /items/{menuItemId}      - Update item quantity
 * DELETE /items/{menuItemId}      - Remove item from cart
 * DELETE /                        - Clear entire cart
 */
@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart(
            @RequestHeader("X-Delulu-User-Id") Long customerId) {
        return ResponseEntity.ok(ApiResponse.success("Cart fetched.", cartService.getCart(customerId)));
    }

    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(
            @RequestHeader("X-Delulu-User-Id") Long customerId,
            @Valid @RequestBody AddToCartRequest request) {
        CartResponse cart = cartService.addItem(customerId, request);
        return ResponseEntity.ok(ApiResponse.success("Item added to cart.", cart));
    }

    @PutMapping("/items/{menuItemId}")
    public ResponseEntity<ApiResponse<CartResponse>> updateQuantity(
            @RequestHeader("X-Delulu-User-Id") Long customerId,
            @PathVariable Long menuItemId,
            @RequestParam Integer quantity) {
        return ResponseEntity.ok(ApiResponse.success("Cart updated.",
                cartService.updateQuantity(customerId, menuItemId, quantity)));
    }

    @DeleteMapping("/items/{menuItemId}")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(
            @RequestHeader("X-Delulu-User-Id") Long customerId,
            @PathVariable Long menuItemId) {
        return ResponseEntity.ok(ApiResponse.success("Item removed from cart.",
                cartService.removeItem(customerId, menuItemId)));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart(
            @RequestHeader("X-Delulu-User-Id") Long customerId) {
        cartService.clearCart(customerId);
        return ResponseEntity.ok(ApiResponse.success("Cart cleared."));
    }
}
