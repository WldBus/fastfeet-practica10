package com.fastfeet.deliveryservice.client;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class OrderServiceClientFallback implements OrderServiceClient {
    
    @Override
    public List<Map<String, Object>> getAllOrders() {
        System.err.println("Order service is down, returning empty list");
        return new ArrayList<>();
    }
    
    @Override
    public Map<String, Object> getOrderById(Long id) {
        System.err.println("Order service is down, cannot get order " + id);
        return new HashMap<>();
    }
}










