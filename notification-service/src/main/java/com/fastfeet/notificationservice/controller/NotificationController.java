package com.fastfeet.notificationservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Управление уведомлениями", description = "API для отправки email и SMS уведомлений")
public class NotificationController {
    
    private List<Notification> notifications = new ArrayList<>();
    private Long nextId = 1L;
    
    @GetMapping("/test")
    @Operation(summary = "Тестовый эндпоинт", description = "Простой тестовый эндпоинт для проверки работы сервиса")
    public String test() {
        return "Notification Service is working!";
    }
    
    @PostMapping("/send")
    @Operation(summary = "Отправить уведомление", description = "Отправить email или SMS уведомление")
    public Notification sendNotification(@RequestBody Map<String, Object> requestMap) {
        Notification notification = new Notification();
        notification.setId(nextId++);
        
        // Извлекаем данные из Map
        Object recipientIdObj = requestMap.get("recipientId");
        if (recipientIdObj instanceof Number) {
            notification.setRecipientId(((Number) recipientIdObj).longValue());
        } else if (recipientIdObj != null) {
            notification.setRecipientId(Long.parseLong(recipientIdObj.toString()));
        }
        
        Object typeObj = requestMap.get("type");
        if (typeObj != null) {
            try {
                notification.setType(NotificationType.valueOf(typeObj.toString().toUpperCase()));
            } catch (IllegalArgumentException e) {
                notification.setType(NotificationType.EMAIL); // По умолчанию EMAIL
            }
        } else {
            notification.setType(NotificationType.EMAIL);
        }
        
        notification.setSubject(requestMap.get("subject") != null ? requestMap.get("subject").toString() : "Уведомление");
        notification.setMessage(requestMap.get("message") != null ? requestMap.get("message").toString() : "");
        notification.setStatus(NotificationStatus.SENT);
        notification.setCreatedAt(LocalDateTime.now());
        
        // Simulate sending notification
        System.out.println("Sending " + notification.getType() + " to user " + notification.getRecipientId() + 
                          ": " + notification.getSubject() + " - " + notification.getMessage());
        
        notifications.add(notification);
        return notification;
    }
    
    @GetMapping
    @Operation(summary = "Получить все уведомления", description = "Получить список всех уведомлений")
    public List<Notification> getAllNotifications() {
        try {
            return new ArrayList<>(notifications);
        } catch (Exception e) {
            System.err.println("Error getting all notifications: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Получить уведомление по ID", description = "Получить уведомление по идентификатору")
    public Optional<Notification> getNotificationById(@PathVariable("id") Long id) {
        try {
            if (id == null) {
                return Optional.empty();
            }
            return notifications.stream()
                    .filter(notification -> notification != null && 
                           notification.getId() != null && 
                           notification.getId().equals(id))
                    .findFirst();
        } catch (Exception e) {
            System.err.println("Error getting notification " + id + ": " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }
    
    @GetMapping("/user/{userId}")
    @Operation(summary = "Получить уведомления пользователя", description = "Получить все уведомления для конкретного пользователя")
    public List<Notification> getNotificationsByUserId(@PathVariable("userId") Long userId) {
        try {
            if (userId == null) {
                System.err.println("getNotificationsByUserId: userId is null");
                return new ArrayList<>();
            }
            
            return notifications.stream()
                    .filter(notification -> notification != null && 
                           notification.getRecipientId() != null && 
                           notification.getRecipientId().equals(userId))
                    .toList();
        } catch (Exception e) {
            System.err.println("Error getting notifications for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    @GetMapping("/type/{type}")
    @Operation(summary = "Получить уведомления по типу", description = "Получить уведомления по типу (EMAIL, SMS)")
    public List<Notification> getNotificationsByType(@PathVariable("type") NotificationType type) {
        try {
            if (type == null) {
                return new ArrayList<>();
            }
            return notifications.stream()
                    .filter(notification -> notification != null && 
                           notification.getType() != null && 
                           notification.getType().equals(type))
                    .toList();
        } catch (Exception e) {
            System.err.println("Error getting notifications by type " + type + ": " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    @PutMapping("/{id}/read")
    @Operation(summary = "Отметить уведомление как прочитанное", description = "Пометить уведомление как прочитанное")
    public Notification markAsRead(@PathVariable("id") Long id) {
        try {
            if (id == null) {
                throw new IllegalArgumentException("Notification ID cannot be null");
            }
            Notification notification = notifications.stream()
                    .filter(n -> n != null && n.getId() != null && n.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Notification not found"));
            
            notification.setRead(true);
            return notification;
        } catch (Exception e) {
            System.err.println("Error marking notification " + id + " as read: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to mark notification as read", e);
        }
    }
    
    @PutMapping("/user/{userId}/read-all")
    @Operation(summary = "Отметить все уведомления как прочитанные", description = "Пометить все уведомления пользователя как прочитанные")
    public List<Notification> markAllAsRead(@PathVariable("userId") Long userId) {
        try {
            if (userId == null) {
                throw new IllegalArgumentException("User ID cannot be null");
            }
            
            notifications.stream()
                    .filter(n -> n != null && 
                           n.getRecipientId() != null && 
                           n.getRecipientId().equals(userId) &&
                           !Boolean.TRUE.equals(n.getRead()))
                    .forEach(n -> n.setRead(true));
            
            return notifications.stream()
                    .filter(n -> n != null && 
                           n.getRecipientId() != null && 
                           n.getRecipientId().equals(userId))
                    .toList();
        } catch (Exception e) {
            System.err.println("Error marking all notifications as read for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // Inner classes for simplicity
    public static class Notification {
        private Long id;
        private Long recipientId;
        private NotificationType type;
        private String subject;
        private String message;
        private NotificationStatus status;
        private Boolean read = false;
        private LocalDateTime createdAt;
        
        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public Long getRecipientId() { return recipientId; }
        public void setRecipientId(Long recipientId) { this.recipientId = recipientId; }
        
        public NotificationType getType() { return type; }
        public void setType(NotificationType type) { this.type = type; }
        
        public String getSubject() { return subject; }
        public void setSubject(String subject) { this.subject = subject; }
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        
        public NotificationStatus getStatus() { return status; }
        public void setStatus(NotificationStatus status) { this.status = status; }
        
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        
        public Boolean getRead() { return read; }
        public void setRead(Boolean read) { this.read = read != null ? read : false; }
    }
    
    public static class NotificationRequest {
        private Long recipientId;
        private NotificationType type;
        private String subject;
        private String message;
        
        // Getters and Setters
        public Long getRecipientId() { return recipientId; }
        public void setRecipientId(Long recipientId) { this.recipientId = recipientId; }
        
        public NotificationType getType() { return type; }
        public void setType(NotificationType type) { this.type = type; }
        
        public String getSubject() { return subject; }
        public void setSubject(String subject) { this.subject = subject; }
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
    
    public enum NotificationType {
        EMAIL,
        SMS
    }
    
    public enum NotificationStatus {
        PENDING,
        SENT,
        FAILED
    }
}


