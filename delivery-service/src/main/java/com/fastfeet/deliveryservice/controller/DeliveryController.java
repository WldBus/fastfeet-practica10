package com.fastfeet.deliveryservice.controller;

import com.fastfeet.deliveryservice.client.OrderServiceClient;
import com.fastfeet.deliveryservice.client.NotificationServiceClient;
import com.fastfeet.deliveryservice.model.Delivery;
import com.fastfeet.deliveryservice.model.DeliveryStatus;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/deliveries")
@Tag(name = "Управление доставкой", description = "API для отслеживания доставки и назначения курьеров")
public class DeliveryController {
    
    @Autowired
    private OrderServiceClient orderServiceClient;
    
    @Autowired
    private NotificationServiceClient notificationServiceClient;
    
    private List<Delivery> deliveries = new ArrayList<>();
    private Long nextId = 1L;
    
    @GetMapping("/test")
    @Operation(summary = "Тестовый эндпоинт", description = "Простой тестовый эндпоинт для проверки работы сервиса")
    public String test() {
        return "Delivery Service is working!";
    }
    
    @PostMapping
    @Operation(summary = "Создать доставку", description = "Создать новую доставку для заказа")
    public Delivery createDelivery(@RequestBody Delivery delivery) {
        delivery.setId(nextId++);
        delivery.setStatus(DeliveryStatus.PENDING);
        delivery.setCreatedAt(LocalDateTime.now());
        deliveries.add(delivery);
        return delivery;
    }
    
    @GetMapping
    @Operation(summary = "Получить все доставки", description = "Получить список всех доставок")
    public List<Delivery> getAllDeliveries() {
        try {
            return new ArrayList<>(deliveries);
        } catch (Exception e) {
            System.err.println("Error getting all deliveries: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Получить доставку по ID", description = "Получить доставку по идентификатору")
    public Optional<Delivery> getDeliveryById(@PathVariable("id") Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return deliveries.stream()
                .filter(delivery -> delivery != null && delivery.getId() != null && delivery.getId().equals(id))
                .findFirst();
    }
    
    @GetMapping("/order/{orderId}")
    @Operation(summary = "Получить доставку по ID заказа", description = "Получить доставку для конкретного заказа")
    public Optional<Delivery> getDeliveryByOrderId(@PathVariable("orderId") Long orderId) {
        if (orderId == null) {
            return Optional.empty();
        }
        return deliveries.stream()
                .filter(delivery -> delivery != null && 
                       delivery.getOrderId() != null && 
                       delivery.getOrderId().equals(orderId))
                .findFirst();
    }
    
    @GetMapping("/courier/{courierId}")
    @Operation(summary = "Получить доставки курьера", description = "Получить все доставки, назначенные курьеру")
    public List<Delivery> getDeliveriesByCourierId(@PathVariable("courierId") Long courierId) {
        try {
            if (courierId == null) {
                return new ArrayList<>();
            }
            return deliveries.stream()
                    .filter(delivery -> delivery != null && 
                           delivery.getCourierId() != null && 
                           delivery.getCourierId().equals(courierId))
                    .toList();
        } catch (Exception e) {
            System.err.println("Error getting deliveries for courier " + courierId + ": " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    @PutMapping("/{id}/assign")
    @Operation(summary = "Назначить курьера", description = "Назначить курьера на доставку")
    public Delivery assignCourier(@PathVariable("id") Long id, @RequestParam("courierId") Long courierId) {
        Delivery delivery = deliveries.stream()
                .filter(d -> d != null && d.getId() != null && d.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Delivery not found"));
        
        delivery.setCourierId(courierId);
        delivery.setStatus(DeliveryStatus.ASSIGNED);
        delivery.setUpdatedAt(LocalDateTime.now());
        
        // Отправляем уведомление клиенту о назначении курьера
        sendCourierAssignedNotification(delivery);
        
        return delivery;
    }
    
    @PutMapping("/{id}/status")
    @Operation(summary = "Обновить статус доставки", description = "Изменить статус доставки")
    public Delivery updateDeliveryStatus(@PathVariable("id") Long id, @RequestParam("status") DeliveryStatus status) {
        Delivery delivery = deliveries.stream()
                .filter(d -> d != null && d.getId() != null && d.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Delivery not found"));
        
        delivery.setStatus(status);
        delivery.setUpdatedAt(LocalDateTime.now());
        
        if (status == DeliveryStatus.DELIVERED) {
            delivery.setActualDeliveryTime(LocalDateTime.now());
        }
        
        return delivery;
    }
    
    @GetMapping("/available")
    @Operation(summary = "Получить доступные заказы для курьера", description = "Получить все заказы, готовые к доставке, которые еще не назначены курьеру")
    public List<Map<String, Object>> getAvailableOrders() {
        try {
            // Получаем все заказы из order-service
            List<Map<String, Object>> allOrders = orderServiceClient.getAllOrders();
            System.out.println("DeliveryController: Received " + allOrders.size() + " orders from order-service");
            
            // Получаем список ID заказов, которые уже назначены курьеру
            Set<Long> assignedOrderIds = deliveries.stream()
                .filter(d -> d != null && d.getOrderId() != null)
                .map(Delivery::getOrderId)
                .collect(Collectors.toSet());
            
            System.out.println("DeliveryController: Found " + assignedOrderIds.size() + " already assigned orders");
            
            // Фильтруем доступные заказы
            List<Map<String, Object>> availableOrders = allOrders.stream()
                .filter(order -> {
                    if (order == null || order.get("status") == null || order.get("id") == null) {
                        return false;
                    }
                    
                    String status = order.get("status").toString();
                    Long orderId;
                    try {
                        Object idObj = order.get("id");
                        if (idObj instanceof Number) {
                            orderId = ((Number) idObj).longValue();
                        } else {
                            orderId = Long.parseLong(idObj.toString());
                        }
                    } catch (Exception e) {
                        System.err.println("Error parsing order ID: " + order.get("id"));
                        return false;
                    }
                    
                    // Показываем только заказы, которые готовы к доставке
                    boolean isReady = "PENDING".equals(status) || 
                                    "CONFIRMED".equals(status) ||
                                    "PREPARING".equals(status) ||
                                    "READY_FOR_DELIVERY".equals(status) ||
                                    "READY".equals(status);
                    
                    // И не завершены/отменены
                    boolean isNotCompleted = !"DELIVERED".equals(status) && 
                                           !"CANCELLED".equals(status);
                    
                    // И еще не назначены курьеру
                    boolean isNotAssigned = !assignedOrderIds.contains(orderId);
                    
                    System.out.println("DeliveryController: Order " + orderId + " - status: " + status + 
                                     ", isReady: " + isReady + ", isNotCompleted: " + isNotCompleted + 
                                     ", isNotAssigned: " + isNotAssigned);
                    
                    return isReady && isNotCompleted && isNotAssigned;
                })
                .collect(Collectors.toList());
            
            System.out.println("DeliveryController: Returning " + availableOrders.size() + " available orders");
            return availableOrders;
        } catch (Exception e) {
            System.err.println("Error getting available orders: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    @GetMapping("/orders/all")
    @Operation(summary = "Получить все заказы с информацией о доставке", description = "Получить все заказы из order-service со статусом назначения доставки")
    public List<Map<String, Object>> getAllOrdersWithDeliveryInfo() {
        try {
            List<Map<String, Object>> allOrders = orderServiceClient.getAllOrders();
            System.out.println("DeliveryController: Received " + allOrders.size() + " orders for delivery info");
            
            // Получаем информацию о доставках
            Map<Long, Delivery> deliveriesByOrderId = deliveries.stream()
                .filter(d -> d != null && d.getOrderId() != null)
                .collect(Collectors.toMap(Delivery::getOrderId, d -> d, (existing, replacement) -> existing));
            
            // Обогащаем заказы информацией о доставке
            return allOrders.stream()
                .map(order -> {
                    if (order == null || order.get("id") == null) {
                        return order;
                    }
                    
                    Long orderId;
                    try {
                        Object idObj = order.get("id");
                        if (idObj instanceof Number) {
                            orderId = ((Number) idObj).longValue();
                        } else {
                            orderId = Long.parseLong(idObj.toString());
                        }
                    } catch (Exception e) {
                        System.err.println("Error parsing order ID: " + order.get("id"));
                        return order;
                    }
                    
                    Delivery delivery = deliveriesByOrderId.get(orderId);
                    Map<String, Object> enrichedOrder = new HashMap<>(order);
                    
                    if (delivery != null) {
                        enrichedOrder.put("deliveryId", delivery.getId());
                        enrichedOrder.put("courierId", delivery.getCourierId());
                        enrichedOrder.put("deliveryStatus", delivery.getStatus().toString());
                        enrichedOrder.put("deliveryAddress", delivery.getDeliveryAddress());
                        enrichedOrder.put("actualDeliveryTime", delivery.getActualDeliveryTime());
                    } else {
                        enrichedOrder.put("deliveryId", null);
                        enrichedOrder.put("courierId", null);
                        enrichedOrder.put("deliveryStatus", null);
                        enrichedOrder.put("deliveryAddress", null);
                        enrichedOrder.put("actualDeliveryTime", null);
                    }
                    return enrichedOrder;
                })
                .collect(Collectors.toList());
        } catch (Exception e) {
            System.err.println("Error getting orders with delivery info: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    /**
     * Отправляет уведомление клиенту о назначении курьера
     */
    @CircuitBreaker(name = "notification-service", fallbackMethod = "fallbackSendNotification")
    private void sendCourierAssignedNotification(Delivery delivery) {
        try {
            // Получаем информацию о заказе
            Map<String, Object> order = orderServiceClient.getOrderById(delivery.getOrderId());
            if (order == null || order.get("customerId") == null) {
                System.err.println("Could not get order info for notification, orderId: " + delivery.getOrderId());
                return;
            }
            
            Long customerId;
            Object customerIdObj = order.get("customerId");
            if (customerIdObj instanceof Number) {
                customerId = ((Number) customerIdObj).longValue();
            } else {
                customerId = Long.parseLong(customerIdObj.toString());
            }
            
            Map<String, Object> notificationRequest = new HashMap<>();
            notificationRequest.put("recipientId", customerId);
            notificationRequest.put("type", "SMS"); // SMS для быстрого уведомления о курьере
            notificationRequest.put("subject", "Курьер назначен");
            notificationRequest.put("message", 
                "Ваш заказ №" + delivery.getOrderId() + " принял курьер. " +
                "Ожидайте доставку по адресу: " + 
                (delivery.getDeliveryAddress() != null ? delivery.getDeliveryAddress() : "указанному в заказе"));
            
            notificationServiceClient.sendNotification(notificationRequest);
            System.out.println("Notification sent: Courier assigned for delivery " + delivery.getId());
        } catch (Exception e) {
            System.err.println("Failed to send courier assigned notification: " + e.getMessage());
            e.printStackTrace();
            // Не прерываем выполнение при ошибке отправки уведомления
        }
    }
    
    @SuppressWarnings("unused")
    private void fallbackSendNotification(Delivery delivery, Exception ex) {
        System.out.println("Notification service is down, notification not sent for delivery: " + delivery.getId());
    }
}

