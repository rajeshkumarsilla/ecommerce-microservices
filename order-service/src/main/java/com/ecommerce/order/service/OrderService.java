package com.ecommerce.order.service;

import com.ecommerce.order.component.ExternalServiceClient;
import com.ecommerce.order.dto.OrderDTOs.*;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ExternalServiceClient externalClient;
    private final InvoiceGeneratorService invoiceGeneratorService;
    
    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        // 1. Validate Customer via Customer Service
        CustomerResponse customer = externalClient.fetchCustomer(request.customerId());
        if (!"ACTIVE".equalsIgnoreCase(customer.status())) {
            throw new IllegalStateException("Customer account is not active.");
        }

        // 2. Validate Product & Stock via Product Service
        ProductResponse product = externalClient.fetchProduct(request.productId());
        if (product.stockQuantity() < request.quantity()) {
            throw new IllegalStateException("Requested quantity exceeds available stock.");
        }

        // 3. Deduct Stock
        externalClient.deductProductStock(request.productId(), request.quantity());

        // 4. Save Order locally
        BigDecimal total = product.price().multiply(BigDecimal.valueOf(request.quantity()));
        Order order = Order.builder()
                .orderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .customerId(request.customerId())
                .productId(request.productId())
                .quantity(request.quantity())
                .totalAmount(total)
                .status("CONFIRMED")
                .build();
        
        Order savedOrder = orderRepository.save(order);

        // 3. Generate PDF invoice to local drive
        String invoicePath = invoiceGeneratorService.generateInvoice(savedOrder, customer, product);

        return mapToResponse(savedOrder, invoicePath);
    }

	@Transactional(readOnly = true)
    public List<Order> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }
	
	private OrderResponse mapToResponse(Order order, String invoicePath) {
        return new OrderResponse(
                order.getOrderNumber(),
                order.getCustomerId(),
                order.getProductId(),
                order.getQuantity(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getOrderDate(),
                invoicePath
        );
    }
}
