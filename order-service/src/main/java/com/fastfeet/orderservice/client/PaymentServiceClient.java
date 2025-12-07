package com.fastfeet.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "PAYMENT-SERVICE", fallback = PaymentServiceClientFallback.class)
public interface PaymentServiceClient {
    
    @PostMapping("/api/payments")
    Map<String, Object> processPayment(@RequestBody Map<String, Object> request);
    
    @GetMapping("/api/payments/order/{orderId}")
    java.util.List<Map<String, Object>> getPaymentsByOrderId(@PathVariable("orderId") Long orderId);
}











