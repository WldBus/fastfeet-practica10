package com.fastfeet.orderservice.service;

import com.fastfeet.orderservice.model.Order;
import com.fastfeet.orderservice.model.OrderStatus;
import com.fastfeet.orderservice.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class OrderStatusScheduler {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderService orderService;
    
    /**
     * Автоматическое изменение статусов заказов
     * Запускается каждые 5 секунд для проверки заказов
     */
    @Scheduled(fixedRate = 5000) // Каждые 5 секунд
    @Transactional
    public void autoUpdateOrderStatuses() {
        LocalDateTime now = LocalDateTime.now();
        
        // 1. Обновляем PENDING -> PREPARING через 15 секунд после создания
        List<Order> pendingOrders = orderRepository.findByStatus(OrderStatus.PENDING);
        for (Order order : pendingOrders) {
            // Пропускаем заказы с отключенным автоматическим обновлением
            if (Boolean.TRUE.equals(order.getAutoUpdateDisabled())) {
                continue;
            }
            
            // Для PENDING заказов считаем время от момента создания
            LocalDateTime referenceTime = order.getCreatedAt() != null ? order.getCreatedAt() : order.getStatusUpdatedAt();
            if (referenceTime != null) {
                long secondsSinceCreation = ChronoUnit.SECONDS.between(referenceTime, now);
                if (secondsSinceCreation >= 15) {
                    System.out.println("OrderStatusScheduler: Updating order " + order.getId() + 
                                     " from PENDING to PREPARING (elapsed: " + secondsSinceCreation + "s)");
                    orderService.updateOrderStatus(order.getId(), OrderStatus.PREPARING, false);
                }
            }
        }
        
        // 2. Обновляем PREPARING -> READY_FOR_DELIVERY через 60 секунд после последнего обновления статуса
        List<Order> preparingOrders = orderRepository.findByStatus(OrderStatus.PREPARING);
        for (Order order : preparingOrders) {
            // Пропускаем заказы с отключенным автоматическим обновлением
            if (Boolean.TRUE.equals(order.getAutoUpdateDisabled())) {
                continue;
            }
            
            if (order.getStatusUpdatedAt() != null) {
                long secondsSinceUpdate = ChronoUnit.SECONDS.between(order.getStatusUpdatedAt(), now);
                if (secondsSinceUpdate >= 60) {
                    System.out.println("OrderStatusScheduler: Updating order " + order.getId() + 
                                     " from PREPARING to READY_FOR_DELIVERY (elapsed: " + secondsSinceUpdate + "s)");
                    orderService.updateOrderStatus(order.getId(), OrderStatus.READY_FOR_DELIVERY, false);
                }
            }
        }
    }
}

