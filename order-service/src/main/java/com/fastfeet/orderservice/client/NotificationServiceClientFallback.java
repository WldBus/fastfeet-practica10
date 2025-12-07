package com.fastfeet.orderservice.client;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class NotificationServiceClientFallback implements NotificationServiceClient {

    @Override
    public Map<String, Object> sendNotification(Map<String, Object> request) {
        System.err.println("Notification service is down, notification not sent");
        // Возвращаем пустой ответ, чтобы не прерывать основной поток
        Map<String, Object> response = new HashMap<>();
        response.put("status", "FAILED");
        response.put("message", "Notification service unavailable");
        return response;
    }
}















