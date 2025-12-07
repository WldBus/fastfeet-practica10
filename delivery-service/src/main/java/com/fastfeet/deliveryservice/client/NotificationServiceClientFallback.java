package com.fastfeet.deliveryservice.client;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class NotificationServiceClientFallback implements NotificationServiceClient {

    @Override
    public Map<String, Object> sendNotification(Map<String, Object> request) {
        System.err.println("Notification service is down, notification not sent");
        Map<String, Object> response = new HashMap<>();
        response.put("status", "FAILED");
        response.put("message", "Notification service unavailable");
        return response;
    }
}















