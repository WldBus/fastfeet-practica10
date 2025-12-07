package com.fastfeet.orderservice.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PaymentServiceClientFallback implements PaymentServiceClient {
    
    @Override
    public Map<String, Object> processPayment(Map<String, Object> request) {
        System.out.println("Payment service is down, payment processing skipped");
        Map<String, Object> fallbackResponse = new HashMap<>();
        fallbackResponse.put("status", "PENDING");
        fallbackResponse.put("message", "Payment service unavailable, will be processed later");
        return fallbackResponse;
    }
    
    @Override
    public List<Map<String, Object>> getPaymentsByOrderId(Long orderId) {
        System.out.println("Payment service is down, returning empty payment list for order: " + orderId);
        return new ArrayList<>();
    }
}











