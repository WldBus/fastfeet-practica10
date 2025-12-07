package com.fastfeet.restaurantservice.service;

import com.fastfeet.restaurantservice.model.Restaurant;
import com.fastfeet.restaurantservice.model.MenuCategory;
import com.fastfeet.restaurantservice.model.MenuItem;
import com.fastfeet.restaurantservice.repository.RestaurantRepository;
import com.fastfeet.restaurantservice.repository.MenuCategoryRepository;
import com.fastfeet.restaurantservice.repository.MenuItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class RestaurantService {
    
    @Autowired
    private RestaurantRepository restaurantRepository;
    
    @Autowired
    private MenuCategoryRepository menuCategoryRepository;
    
    @Autowired
    private MenuItemRepository menuItemRepository;
    
    public Restaurant createRestaurant(Restaurant restaurant) {
        return restaurantRepository.save(restaurant);
    }
    
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }
    
    public List<Restaurant> getActiveRestaurants() {
        return restaurantRepository.findByIsActiveTrue();
    }
    
    @Transactional(readOnly = true)
    public Optional<Restaurant> getRestaurantById(Long id) {
        Optional<Restaurant> restaurant = restaurantRepository.findById(id);
        // Инициализация LAZY полей если ресторан существует
        restaurant.ifPresent(r -> {
            if (r.getMenuCategories() != null) {
                r.getMenuCategories().size(); // Инициализация LAZY коллекции
                r.getMenuCategories().forEach(category -> {
                    if (category.getMenuItems() != null) {
                        category.getMenuItems().size(); // Инициализация LAZY коллекции
                    }
                });
            }
        });
        return restaurant;
    }
    
    public Restaurant updateRestaurant(Long id, Restaurant restaurantDetails) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        
        restaurant.setName(restaurantDetails.getName());
        restaurant.setAddress(restaurantDetails.getAddress());
        restaurant.setPhoneNumber(restaurantDetails.getPhoneNumber());
        restaurant.setEmail(restaurantDetails.getEmail());
        restaurant.setDescription(restaurantDetails.getDescription());
        restaurant.setIsActive(restaurantDetails.getIsActive());
        
        return restaurantRepository.save(restaurant);
    }
    
    public void deleteRestaurant(Long id) {
        restaurantRepository.deleteById(id);
    }
    
    public MenuCategory createMenuCategory(MenuCategory category) {
        return menuCategoryRepository.save(category);
    }
    
    public List<MenuCategory> getMenuCategoriesByRestaurant(Long restaurantId) {
        return menuCategoryRepository.findByRestaurantIdAndIsActiveTrue(restaurantId);
    }
    
    public MenuItem createMenuItem(MenuItem menuItem) {
        return menuItemRepository.save(menuItem);
    }
    
    public List<MenuItem> getMenuItemsByCategory(Long categoryId) {
        return menuItemRepository.findByCategoryIdAndIsAvailableTrue(categoryId);
    }
    
    @Transactional(readOnly = true)
    public List<MenuItem> getMenuItemsByRestaurant(Long restaurantId) {
        List<MenuItem> items = menuItemRepository.findByCategoryRestaurantIdAndIsAvailableTrue(restaurantId);
        // Явная загрузка категорий для избежания LAZY issues
        items.forEach(item -> {
            if (item.getCategory() != null) {
                item.getCategory().getName(); // Инициализация LAZY поля
            }
        });
        return items;
    }
    
    public Optional<MenuItem> getMenuItemById(Long id) {
        return menuItemRepository.findById(id);
    }
}

