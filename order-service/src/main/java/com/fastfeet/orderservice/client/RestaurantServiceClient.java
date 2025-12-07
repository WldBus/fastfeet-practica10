package com.fastfeet.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "restaurant-service")
public interface RestaurantServiceClient {
    
    @GetMapping("/api/restaurants/{id}")
    String getRestaurantById(@PathVariable("id") Long id);
    
    @GetMapping("/api/restaurants/{id}/menu-items/{menuItemId}")
    String getMenuItemById(@PathVariable("id") Long id, @PathVariable("menuItemId") Long menuItemId);
}

