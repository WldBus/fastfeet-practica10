package com.fastfeet.restaurantservice.controller;

import com.fastfeet.restaurantservice.model.Restaurant;
import com.fastfeet.restaurantservice.model.MenuCategory;
import com.fastfeet.restaurantservice.model.MenuItem;
import com.fastfeet.restaurantservice.service.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/restaurants")
@Tag(name = "Управление ресторанами", description = "API для управления ресторанами и меню")
public class RestaurantController {
    
    @Autowired
    private RestaurantService restaurantService;
    
    @GetMapping("/test")
    @Operation(summary = "Тестовый эндпоинт", description = "Простой тестовый эндпоинт для проверки работы сервиса")
    public String test() {
        return "Restaurant Service is working!";
    }
    
    @PostMapping
    @Operation(summary = "Создать ресторан", description = "Создать новый ресторан")
    public ResponseEntity<Restaurant> createRestaurant(@RequestBody Restaurant restaurant) {
        Restaurant createdRestaurant = restaurantService.createRestaurant(restaurant);
        return ResponseEntity.ok(createdRestaurant);
    }
    
    @GetMapping
    @Operation(summary = "Получить все рестораны", description = "Получить список всех ресторанов")
    public ResponseEntity<List<Restaurant>> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }
    
    @GetMapping("/active")
    @Operation(summary = "Получить активные рестораны", description = "Получить только активные рестораны")
    public ResponseEntity<List<Restaurant>> getActiveRestaurants() {
        List<Restaurant> restaurants = restaurantService.getActiveRestaurants();
        return ResponseEntity.ok(restaurants);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Получить ресторан по ID", description = "Получить ресторан по идентификатору")
    public ResponseEntity<Restaurant> getRestaurantById(@PathVariable("id") Long id) {
        Optional<Restaurant> restaurant = restaurantService.getRestaurantById(id);
        return restaurant.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Обновить ресторан", description = "Обновить информацию о ресторане")
    public ResponseEntity<Restaurant> updateRestaurant(@PathVariable("id") Long id, @RequestBody Restaurant restaurant) {
        Restaurant updatedRestaurant = restaurantService.updateRestaurant(id, restaurant);
        return ResponseEntity.ok(updatedRestaurant);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить ресторан", description = "Удалить ресторан по идентификатору")
    public ResponseEntity<Void> deleteRestaurant(@PathVariable("id") Long id) {
        restaurantService.deleteRestaurant(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/{id}/menu-categories")
    @Operation(summary = "Получить категории меню", description = "Получить категории меню для ресторана")
    public ResponseEntity<List<MenuCategory>> getMenuCategories(@PathVariable("id") Long id) {
        List<MenuCategory> categories = restaurantService.getMenuCategoriesByRestaurant(id);
        return ResponseEntity.ok(categories);
    }
    
    @GetMapping("/{id}/menu-items")
    @Operation(summary = "Получить позиции меню", description = "Получить все позиции меню для ресторана")
    public ResponseEntity<List<MenuItem>> getMenuItems(@PathVariable("id") Long id) {
        List<MenuItem> menuItems = restaurantService.getMenuItemsByRestaurant(id);
        return ResponseEntity.ok(menuItems);
    }
    
    @GetMapping("/{id}/menu-items/{menuItemId}")
    @Operation(summary = "Получить позицию меню по ID", description = "Получить конкретную позицию меню по идентификатору")
    public ResponseEntity<MenuItem> getMenuItemById(@PathVariable("id") Long id, @PathVariable("menuItemId") Long menuItemId) {
        Optional<MenuItem> menuItem = restaurantService.getMenuItemById(menuItemId);
        return menuItem.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
}

