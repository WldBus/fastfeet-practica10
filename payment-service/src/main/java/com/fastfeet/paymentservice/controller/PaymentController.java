package com.fastfeet.paymentservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Управление платежами", description = "API для обработки платежей и управления транзакциями")
public class PaymentController {
    
    private List<Payment> payments = new ArrayList<>();
    private Long nextId = 1L;
    
    @GetMapping("/test")
    @Operation(summary = "Тестовый эндпоинт", description = "Простой тестовый эндпоинт для проверки работы сервиса")
    public String test() {
        return "Payment Service is working!";
    }
    
    @PostMapping
    @Operation(summary = "Обработать платеж", description = "Обработать платеж для заказа")
    public Payment processPayment(@RequestBody PaymentRequest request) {
        Payment payment = new Payment();
        payment.setId(nextId++);
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());
        
        // Simulate payment processing
        if (request.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            payment.setStatus(PaymentStatus.COMPLETED);
            payment.setTransactionId("TXN" + System.currentTimeMillis());
        } else {
            payment.setStatus(PaymentStatus.FAILED);
        }
        
        payments.add(payment);
        return payment;
    }
    
    @GetMapping
    @Operation(summary = "Получить все платежи", description = "Получить список всех платежей")
    public List<Payment> getAllPayments() {
        return payments;
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Получить платеж по ID", description = "Получить платеж по идентификатору")
    public Optional<Payment> getPaymentById(@PathVariable Long id) {
        return payments.stream()
                .filter(payment -> payment.getId().equals(id))
                .findFirst();
    }
    
    @GetMapping("/order/{orderId}")
    @Operation(summary = "Получить платежи по заказу", description = "Получить все платежи для конкретного заказа")
    public List<Payment> getPaymentsByOrderId(@PathVariable Long orderId) {
        return payments.stream()
                .filter(payment -> payment.getOrderId().equals(orderId))
                .toList();
    }
    
    @GetMapping("/status/{status}")
    @Operation(summary = "Получить платежи по статусу", description = "Получить платежи по статусу")
    public List<Payment> getPaymentsByStatus(@PathVariable PaymentStatus status) {
        return payments.stream()
                .filter(payment -> payment.getStatus().equals(status))
                .toList();
    }
    
    // Inner classes for simplicity
    public static class Payment {
        private Long id;
        private Long orderId;
        private BigDecimal amount;
        private String paymentMethod;
        private PaymentStatus status;
        private String transactionId;
        private LocalDateTime createdAt;
        
        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }
        
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        
        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
        
        public PaymentStatus getStatus() { return status; }
        public void setStatus(PaymentStatus status) { this.status = status; }
        
        public String getTransactionId() { return transactionId; }
        public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
        
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }
    
    public static class PaymentRequest {
        private Long orderId;
        private BigDecimal amount;
        private String paymentMethod;
        
        // Getters and Setters
        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }
        
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        
        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    }
    
    public enum PaymentStatus {
        PENDING,
        COMPLETED,
        FAILED,
        REFUNDED
    }
}







