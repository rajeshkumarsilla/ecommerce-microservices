package com.ecommerce.order.component;

import com.ecommerce.order.dto.OrderDTOs.CustomerResponse;
import com.ecommerce.order.dto.OrderDTOs.ProductResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ExternalServiceClient {

    private final RestClient restClient;
    private final String customerServiceUrl;
    private final String productServiceUrl;

    public ExternalServiceClient(
    		RestClient.Builder restClientBuilder,
            @Value("${services.customer.url}") String customerServiceUrl,
            @Value("${services.product.url}") String productServiceUrl) {
        this.restClient = restClientBuilder.build();
        this.customerServiceUrl = customerServiceUrl;
        this.productServiceUrl = productServiceUrl;
    }

    public CustomerResponse fetchCustomer(Long customerId) {
        return restClient.get()
                .uri(customerServiceUrl + "/{id}", customerId)
                .retrieve()
                .body(CustomerResponse.class);
    }

    public ProductResponse fetchProduct1(Long productId) {
        return restClient.get()
                .uri(productServiceUrl + "/{id}", productId)
                .retrieve()
                .body(ProductResponse.class);
    }

    public void deductProductStock(Long productId, int quantity) {
        restClient.put()
                .uri(productServiceUrl + "/{id}/reduce-stock?qty={qty}", productId, quantity)
                .retrieve()
                .toBodilessEntity();
    }

    @CircuitBreaker(name = "productService", fallbackMethod = "productFallback")
    @Retry(name = "productService")
    public ProductResponse fetchProduct(Long productId) {
        return restClient.get()
            .uri("http://product-service:8082/api/v1/products/{id}", productId)
            .retrieve()
            .body(ProductResponse.class);
    }

    public ProductDto productFallback(Long productId, Throwable t) {
        throw new ServiceUnavailableException("Product catalog temporarily unavailable. Please retry shortly.");
    }
}
