package com.fastfeet.deliveryservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

@FeignClient(name = "ORDER-SERVICE", fallback = OrderServiceClientFallback.class)
public interface OrderServiceClient {
    
    @GetMapping("/api/orders")
    List<Map<String, Object>> getAllOrders();
    
    @GetMapping("/api/orders/{id}")
    Map<String, Object> getOrderById(@PathVariable("id") Long id);
}

