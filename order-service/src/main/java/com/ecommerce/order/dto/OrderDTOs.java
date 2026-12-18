package com.ecommerce.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class OrderDTOs {
    public record OrderRequest(
            @NotNull Long customerId,
            @NotNull Long productId,
            @Min(1) Integer quantity
    ) {}

    public record CustomerResponse(Long id, String fullName, String email, String status) {}

    public record ProductResponse(Long id, String sku, String name, BigDecimal price, Integer stockQuantity) {}
    
    public record OrderResponse(String orderNumber, Long customerId, Long productId, Integer quantity, BigDecimal totalAmount, String status, LocalDateTime orderDate,String invoicePath) {}
}