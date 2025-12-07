package com.fastfeet.orderservice.service;

import com.fastfeet.orderservice.dto.CreateOrderRequest;
import com.fastfeet.orderservice.model.Order;
import com.fastfeet.orderservice.model.OrderItem;
import com.fastfeet.orderservice.model.OrderStatus;
import com.fastfeet.orderservice.repository.OrderRepository;
import com.fastfeet.orderservice.repository.OrderItemRepository;
import com.fastfeet.orderservice.client.UserServiceClient;
import com.fastfeet.orderservice.client.RestaurantServiceClient;
import com.fastfeet.orderservice.client.NotificationServiceClient;
import com.fastfeet.orderservice.client.PaymentServiceClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderItemRepository orderItemRepository;
    
    @Autowired
    private UserServiceClient userServiceClient;
    
    @Autowired
    private RestaurantServiceClient restaurantServiceClient;
    
    @Autowired
    private NotificationServiceClient notificationServiceClient;
    
    @Autowired
    private PaymentServiceClient paymentServiceClient;
    
    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        // Валидация входных данных
        if (request == null) {
            throw new IllegalArgumentException("Order request cannot be null");
        }
        
        if (request.getCustomerId() == null) {
            throw new IllegalArgumentException("Customer ID is required");
        }
        
        if (request.getRestaurantId() == null) {
            throw new IllegalArgumentException("Restaurant ID is required");
        }
        
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        
        // Validate customer exists
        try {
            validateCustomer(request.getCustomerId());
        } catch (Exception e) {
            System.err.println("Error validating customer: " + e.getMessage());
            // Продолжаем выполнение, так как есть fallback
        }
        
        // Validate restaurant exists
        try {
            validateRestaurant(request.getRestaurantId());
        } catch (Exception e) {
            System.err.println("Error validating restaurant: " + e.getMessage());
            // Продолжаем выполнение, так как есть fallback
        }
        
        // Create Order entity
        Order order = new Order();
        order.setCustomerId(request.getCustomerId());
        order.setRestaurantId(request.getRestaurantId());
        order.setStatus(OrderStatus.PENDING);
        order.setDeliveryAddress(request.getDeliveryAddress() != null ? request.getDeliveryAddress().trim() : null);
        order.setSpecialInstructions(request.getSpecialInstructions() != null ? request.getSpecialInstructions().trim() : null);
        
        // Обработка totalAmount - может быть null
        if (request.getTotalAmount() != null) {
            order.setTotalAmount(request.getTotalAmount());
        }
        
        // Save order first to get ID
        order = orderRepository.save(order);
        
        // Create and save order items
        BigDecimal calculatedTotal = BigDecimal.ZERO;
        for (CreateOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            if (itemRequest == null) {
                continue; // Пропускаем null элементы
            }
            
            if (itemRequest.getMenuItemId() == null) {
                throw new IllegalArgumentException("Menu item ID is required for all items");
            }
            
            if (itemRequest.getQuantity() == null || itemRequest.getQuantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than 0");
            }
            
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuItemId(itemRequest.getMenuItemId());
            orderItem.setMenuItemName(itemRequest.getMenuItemName() != null && !itemRequest.getMenuItemName().trim().isEmpty() 
                ? itemRequest.getMenuItemName().trim() 
                : "Неизвестное блюдо");
            
            // Сначала устанавливаем цену, потом количество (чтобы calculateTotalPrice работал правильно)
            BigDecimal unitPrice = itemRequest.getPrice() != null ? itemRequest.getPrice() : BigDecimal.ZERO;
            if (unitPrice.compareTo(BigDecimal.ZERO) < 0) {
                unitPrice = BigDecimal.ZERO;
            }
            
            orderItem.setUnitPrice(unitPrice);
            orderItem.setQuantity(itemRequest.getQuantity());
            
            // Вычисляем totalPrice вручную для надежности
            BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            orderItem.setTotalPrice(itemTotal);
            calculatedTotal = calculatedTotal.add(itemTotal);
            
            orderItemRepository.save(orderItem);
        }
        
        // Устанавливаем итоговую сумму (используем пересчитанную или из запроса)
        if (calculatedTotal.compareTo(BigDecimal.ZERO) > 0) {
            order.setTotalAmount(calculatedTotal);
        } else if (request.getTotalAmount() != null) {
            order.setTotalAmount(request.getTotalAmount());
        } else {
            order.setTotalAmount(BigDecimal.ZERO);
        }
        
        // Сохраняем обновленный заказ с итоговой суммой
        order = orderRepository.save(order);
        
        // Обрабатываем платеж через Payment Service
        processOrderPayment(order);
        
        // Отправляем уведомление клиенту о создании заказа
        sendOrderCreatedNotification(order);
        
        return order;
    }
    
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }
    
    public List<Order> getOrdersByCustomerId(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }
    
    public List<Order> getOrdersByRestaurantId(Long restaurantId) {
        return orderRepository.findByRestaurantId(restaurantId);
    }
    
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }
    
    public Order updateOrderStatus(Long id, OrderStatus status) {
        return updateOrderStatus(id, status, false);
    }
    
    public Order updateOrderStatus(Long id, OrderStatus status, boolean manual) {
        System.out.println("OrderService: Updating order " + id + " status to " + status + " (manual: " + manual + ")");
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> {
                    System.err.println("OrderService: Order " + id + " not found");
                    return new RuntimeException("Order not found");
                });
        System.out.println("OrderService: Order found, current status: " + order.getStatus());
        order.setStatus(status);
        order.setStatusUpdatedAt(LocalDateTime.now());
        
        // Если изменение ручное (от админа), отключаем автоматическое обновление
        if (manual) {
            order.setAutoUpdateDisabled(true);
            System.out.println("OrderService: Manual status update - disabling auto-update for order " + id);
        }
        
        Order savedOrder = orderRepository.save(order);
        System.out.println("OrderService: Order status updated successfully to " + savedOrder.getStatus());
        
        // Отправляем уведомление клиенту об изменении статуса
        sendOrderStatusChangedNotification(savedOrder, status);
        
        return savedOrder;
    }
    
    public OrderItem addOrderItem(OrderItem orderItem) {
        Order order = orderRepository.findById(orderItem.getOrder().getId())
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        orderItem.setOrder(order);
        return orderItemRepository.save(orderItem);
    }
    
    public List<OrderItem> getOrderItems(Long orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }
    
    public Order calculateOrderTotal(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        BigDecimal total = items.stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        order.setTotalAmount(total);
        return orderRepository.save(order);
    }
    
    @Transactional
    public void deleteOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        // Удаляем сначала все OrderItems (каскад должен это сделать автоматически, но лучше явно)
        orderItemRepository.deleteAll(orderItemRepository.findByOrderId(id));
        
        // Затем удаляем сам заказ
        orderRepository.delete(order);
    }
    
    @Transactional
    public void deleteAllOrdersByCustomerId(Long customerId) {
        List<Order> orders = orderRepository.findByCustomerId(customerId);
        for (Order order : orders) {
            // Удаляем все OrderItems для каждого заказа
            orderItemRepository.deleteAll(orderItemRepository.findByOrderId(order.getId()));
        }
        // Удаляем все заказы
        orderRepository.deleteAll(orders);
    }
    
    @CircuitBreaker(name = "user-service", fallbackMethod = "fallbackValidateCustomer")
    private void validateCustomer(Long customerId) {
        userServiceClient.getUserById(customerId);
    }
    
    @SuppressWarnings("unused")
    private void fallbackValidateCustomer(Long customerId, Exception ex) {
        // Log the error and continue - in production you might want to handle this differently
        System.out.println("User service is down, skipping validation for customer: " + customerId);
    }
    
    @CircuitBreaker(name = "restaurant-service", fallbackMethod = "fallbackValidateRestaurant")
    private void validateRestaurant(Long restaurantId) {
        restaurantServiceClient.getRestaurantById(restaurantId);
    }
    
    @SuppressWarnings("unused")
    private void fallbackValidateRestaurant(Long restaurantId, Exception ex) {
        // Log the error and continue - in production you might want to handle this differently
        System.out.println("Restaurant service is down, skipping validation for restaurant: " + restaurantId);
    }
    
    /**
     * Обрабатывает платеж для заказа через Payment Service
     */
    @CircuitBreaker(name = "payment-service", fallbackMethod = "fallbackProcessPayment")
    private void processOrderPayment(Order order) {
        try {
            Map<String, Object> paymentRequest = new HashMap<>();
            paymentRequest.put("orderId", order.getId());
            paymentRequest.put("amount", order.getTotalAmount());
            paymentRequest.put("paymentMethod", "CARD"); // По умолчанию карта, можно расширить
            
            Map<String, Object> paymentResponse = paymentServiceClient.processPayment(paymentRequest);
            System.out.println("Payment processed for order " + order.getId() + ": " + paymentResponse);
        } catch (Exception e) {
            System.err.println("Failed to process payment for order " + order.getId() + ": " + e.getMessage());
            // Не прерываем выполнение при ошибке обработки платежа
        }
    }
    
    @SuppressWarnings("unused")
    private void fallbackProcessPayment(Order order, Exception ex) {
        System.out.println("Payment service is down, payment processing skipped for order: " + order.getId());
    }
    
    /**
     * Отправляет уведомление о создании заказа
     */
    @CircuitBreaker(name = "notification-service", fallbackMethod = "fallbackSendNotification")
    private void sendOrderCreatedNotification(Order order) {
        try {
            Map<String, Object> notificationRequest = new HashMap<>();
            notificationRequest.put("recipientId", order.getCustomerId());
            notificationRequest.put("type", "EMAIL");
            notificationRequest.put("subject", "Заказ №" + order.getId() + " создан");
            notificationRequest.put("message", 
                "Ваш заказ №" + order.getId() + " на сумму " + 
                order.getTotalAmount() + " ₽ успешно создан. " +
                "Статус: " + getStatusInRussian(order.getStatus()) + ". " +
                "Мы начнем готовить ваш заказ в ближайшее время!");
            
            notificationServiceClient.sendNotification(notificationRequest);
            System.out.println("Notification sent: Order created for order " + order.getId());
        } catch (Exception e) {
            System.err.println("Failed to send order created notification: " + e.getMessage());
            // Не прерываем выполнение при ошибке отправки уведомления
        }
    }
    
    /**
     * Отправляет уведомление об изменении статуса заказа
     */
    @CircuitBreaker(name = "notification-service", fallbackMethod = "fallbackSendNotification")
    private void sendOrderStatusChangedNotification(Order order, OrderStatus newStatus) {
        try {
            Map<String, Object> notificationRequest = new HashMap<>();
            notificationRequest.put("recipientId", order.getCustomerId());
            notificationRequest.put("type", "EMAIL");
            
            String subject = "Заказ №" + order.getId() + ": " + getStatusInRussian(newStatus);
            String message = getStatusChangeMessage(order.getId(), newStatus, order);
            
            notificationRequest.put("subject", subject);
            notificationRequest.put("message", message);
            
            notificationServiceClient.sendNotification(notificationRequest);
            System.out.println("Notification sent: Order status changed to " + newStatus + " for order " + order.getId());
        } catch (Exception e) {
            System.err.println("Failed to send status change notification: " + e.getMessage());
            // Не прерываем выполнение при ошибке отправки уведомления
        }
    }
    
    @SuppressWarnings("unused")
    private void fallbackSendNotification(Map<String, Object> request, Exception ex) {
        System.out.println("Notification service is down, notification not sent for: " + request);
    }
    
    /**
     * Получает русское название статуса заказа
     */
    private String getStatusInRussian(OrderStatus status) {
        return switch (status) {
            case PENDING -> "Ожидает подтверждения";
            case CONFIRMED -> "Подтвержден";
            case PREPARING -> "Готовится";
            case READY_FOR_DELIVERY -> "Готов к доставке";
            case OUT_FOR_DELIVERY -> "В доставке";
            case DELIVERED -> "Доставлен";
            case CANCELLED -> "Отменен";
        };
    }
    
    /**
     * Формирует сообщение об изменении статуса заказа
     */
    private String getStatusChangeMessage(Long orderId, OrderStatus status, Order order) {
        String baseMessage = "Статус вашего заказа №" + orderId + " изменен на: " + getStatusInRussian(status) + ".";
        
        return switch (status) {
            case CONFIRMED -> baseMessage + " Заказ принят в обработку.";
            case PREPARING -> baseMessage + " Начато приготовление вашего заказа.";
            case READY_FOR_DELIVERY -> baseMessage + " Ваш заказ готов! Курьер скоро будет назначен.";
            case OUT_FOR_DELIVERY -> baseMessage + " Курьер отправился по адресу доставки: " + 
                (order.getDeliveryAddress() != null ? order.getDeliveryAddress() : "не указан");
            case DELIVERED -> baseMessage + " Спасибо за ваш заказ! Надеемся, вам все понравилось.";
            case CANCELLED -> baseMessage + " Если у вас есть вопросы, свяжитесь с поддержкой.";
            default -> baseMessage;
        };
    }
}

