package com.fastfeet.orderservice.controller;

import com.fastfeet.orderservice.dto.CreateOrderRequest;
import com.fastfeet.orderservice.model.Order;
import com.fastfeet.orderservice.model.OrderItem;
import com.fastfeet.orderservice.model.OrderStatus;
import com.fastfeet.orderservice.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Управление заказами", description = "API для создания, управления и отслеживания заказов")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @GetMapping("/test")
    @Operation(summary = "Тестовый эндпоинт", description = "Простой тестовый эндпоинт для проверки работы сервиса")
    public String test() {
        return "Order Service is working!";
    }
    
    @PostMapping
    @Operation(summary = "Создать новый заказ", description = "Создать новый заказ для клиента")
    public ResponseEntity<Order> createOrder(@RequestBody CreateOrderRequest request) {
        Order createdOrder = orderService.createOrder(request);
        return ResponseEntity.ok(createdOrder);
    }
    
    @GetMapping
    @Operation(summary = "Получить все заказы", description = "Получить список всех заказов")
    public ResponseEntity<List<Order>> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Получить заказ по ID", description = "Получить заказ по идентификатору")
    public ResponseEntity<Order> getOrderById(@PathVariable("id") Long id) {
        Optional<Order> order = orderService.getOrderById(id);
        return order.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Получить заказы клиента", description = "Получить все заказы конкретного клиента")
    public ResponseEntity<List<Order>> getOrdersByCustomerId(@PathVariable("customerId") Long customerId) {
        List<Order> orders = orderService.getOrdersByCustomerId(customerId);
        return ResponseEntity.ok(orders);
    }
    
    @GetMapping("/restaurant/{restaurantId}")
    @Operation(summary = "Получить заказы ресторана", description = "Получить все заказы конкретного ресторана")
    public ResponseEntity<List<Order>> getOrdersByRestaurantId(@PathVariable("restaurantId") Long restaurantId) {
        List<Order> orders = orderService.getOrdersByRestaurantId(restaurantId);
        return ResponseEntity.ok(orders);
    }
    
    @GetMapping("/status/{status}")
    @Operation(summary = "Получить заказы по статусу", description = "Получить заказы по статусу")
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable("status") OrderStatus status) {
        List<Order> orders = orderService.getOrdersByStatus(status);
        return ResponseEntity.ok(orders);
    }
    
    @PutMapping("/{id}/status")
    @Operation(summary = "Обновить статус заказа", description = "Изменить статус заказа")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable("id") Long id, 
            @RequestParam("status") String statusStr,
            @RequestParam(value = "manual", defaultValue = "false") boolean manual) {
        System.out.println("OrderController: Received request to update order " + id + " to status: " + statusStr + " (manual: " + manual + ")");
        try {
            OrderStatus status = OrderStatus.valueOf(statusStr.toUpperCase());
            System.out.println("OrderController: Parsed status: " + status);
            Order updatedOrder = orderService.updateOrderStatus(id, status, manual);
            System.out.println("OrderController: Order updated successfully, new status: " + updatedOrder.getStatus());
            return ResponseEntity.ok(updatedOrder);
        } catch (IllegalArgumentException e) {
            System.err.println("OrderController: Invalid status: " + statusStr + ", error: " + e.getMessage());
            throw new IllegalArgumentException("Invalid order status: " + statusStr);
        } catch (Exception e) {
            System.err.println("OrderController: Error updating order status: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    @PostMapping("/{orderId}/items")
    @Operation(summary = "Добавить товар в заказ", description = "Добавить товар в существующий заказ")
    public ResponseEntity<OrderItem> addOrderItem(@PathVariable("orderId") Long orderId, @RequestBody OrderItem orderItem) {
        OrderItem addedItem = orderService.addOrderItem(orderItem);
        return ResponseEntity.ok(addedItem);
    }
    
    @GetMapping("/{orderId}/items")
    @Operation(summary = "Получить товары заказа", description = "Получить все товары заказа")
    public ResponseEntity<List<OrderItem>> getOrderItems(@PathVariable("orderId") Long orderId) {
        List<OrderItem> items = orderService.getOrderItems(orderId);
        return ResponseEntity.ok(items);
    }
    
    @PutMapping("/{orderId}/calculate-total")
    @Operation(summary = "Рассчитать сумму заказа", description = "Рассчитать и обновить общую сумму заказа")
    public ResponseEntity<Order> calculateOrderTotal(@PathVariable("orderId") Long orderId) {
        Order updatedOrder = orderService.calculateOrderTotal(orderId);
        return ResponseEntity.ok(updatedOrder);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить заказ", description = "Удалить заказ по идентификатору")
    public ResponseEntity<Void> deleteOrder(@PathVariable("id") Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/customer/{customerId}/all")
    @Operation(summary = "Удалить все заказы клиента", description = "Удалить все заказы конкретного клиента")
    public ResponseEntity<Void> deleteAllOrdersByCustomerId(@PathVariable("customerId") Long customerId) {
        orderService.deleteAllOrdersByCustomerId(customerId);
        return ResponseEntity.noContent().build();
    }
}

