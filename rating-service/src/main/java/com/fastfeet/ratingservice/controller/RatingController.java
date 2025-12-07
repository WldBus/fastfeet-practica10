package com.fastfeet.ratingservice.controller;

import com.fastfeet.ratingservice.dto.RatingRequest;
import com.fastfeet.ratingservice.model.Rating;
import com.fastfeet.ratingservice.repository.RatingRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/ratings")
@Tag(name = "Управление рейтингами", description = "API для оценки заказов, ресторанов и сервиса")
public class RatingController {
    
    @Autowired
    private RatingRepository ratingRepository;
    
    @GetMapping("/test")
    @Operation(summary = "Тестовый эндпоинт", description = "Простой тестовый эндпоинт для проверки работы сервиса")
    public String test() {
        return "Rating Service is working!";
    }
    
    @PostMapping
    @Operation(summary = "Отправить рейтинг", description = "Отправить оценку для заказа, ресторана или сервиса")
    public ResponseEntity<Rating> submitRating(@RequestBody RatingRequest request) {
        try {
            System.out.println("=== Rating Submission ===");
            
            if (request == null) {
                System.err.println("ERROR: RatingRequest is null");
                return ResponseEntity.badRequest().build();
            }
            
            System.out.println("Received request: " + request);
            
            if (request.getUserId() == null) {
                System.err.println("ERROR: UserId is null");
                return ResponseEntity.badRequest().build();
            }
            
            if (request.getRating() == null || request.getRating() < 1 || request.getRating() > 5) {
                System.err.println("ERROR: Invalid rating value: " + request.getRating());
                return ResponseEntity.badRequest().build();
            }
            
            Rating rating = new Rating();
            rating.setUserId(request.getUserId());
            rating.setOrderId(request.getOrderId());
            rating.setRestaurantId(request.getRestaurantId());
            rating.setType(request.getType());
            rating.setRating(request.getRating());
            rating.setComment(request.getComment());
            
            // Автоматически одобряем рейтинги от 1 до 5
            if (request.getRating() >= 1 && request.getRating() <= 5) {
                rating.setStatus(Rating.RatingStatus.APPROVED);
            } else {
                rating.setStatus(Rating.RatingStatus.REJECTED);
            }
            
            Rating savedRating = ratingRepository.save(rating);
            
            System.out.println("Rating saved successfully with ID: " + savedRating.getId());
            System.out.println("=== End Rating Submission ===");
            
            return ResponseEntity.ok(savedRating);
        } catch (Exception e) {
            System.err.println("ERROR submitting rating: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping
    @Operation(summary = "Получить все рейтинги", description = "Получить список всех рейтингов")
    public List<Rating> getAllRatings() {
        return ratingRepository.findAll();
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Получить рейтинг по ID", description = "Получить рейтинг по идентификатору")
    public ResponseEntity<Rating> getRatingById(@PathVariable("id") Long id) {
        try {
            if (id == null) {
                return ResponseEntity.badRequest().build();
            }
            Optional<Rating> rating = ratingRepository.findById(id);
            return rating.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            System.err.println("Error getting rating by ID " + id + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/user/{userId}")
    @Operation(summary = "Получить рейтинги пользователя", description = "Получить все рейтинги, отправленные пользователем")
    public List<Rating> getRatingsByUserId(@PathVariable("userId") Long userId) {
        try {
            if (userId == null) {
                return List.of();
            }
            return ratingRepository.findByUserId(userId);
        } catch (Exception e) {
            System.err.println("Error getting ratings for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
    
    @GetMapping("/restaurant/{restaurantId}")
    @Operation(summary = "Получить рейтинги ресторана", description = "Получить все рейтинги для ресторана")
    public List<Rating> getRatingsByRestaurantId(@PathVariable("restaurantId") Long restaurantId) {
        try {
            if (restaurantId == null) {
                return List.of();
            }
            // Возвращаем только рейтинги типа RESTAURANT или без типа (для обратной совместимости)
            List<Rating> allRatings = ratingRepository.findByRestaurantId(restaurantId);
            return allRatings.stream()
                    .filter(rating -> rating.getType() == null || rating.getType() == Rating.RatingType.RESTAURANT)
                    .toList();
        } catch (Exception e) {
            System.err.println("Error getting ratings for restaurant " + restaurantId + ": " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
    
    @GetMapping("/order/{orderId}")
    @Operation(summary = "Получить рейтинги заказа", description = "Получить все рейтинги для заказа")
    public List<Rating> getRatingsByOrderId(@PathVariable("orderId") Long orderId) {
        try {
            if (orderId == null) {
                return List.of();
            }
            return ratingRepository.findByOrderId(orderId);
        } catch (Exception e) {
            System.err.println("Error getting ratings for order " + orderId + ": " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
    
    @GetMapping("/type/{type}")
    @Operation(summary = "Получить рейтинги по типу", description = "Получить рейтинги по типу (ORDER, RESTAURANT, SERVICE)")
    public List<Rating> getRatingsByType(@PathVariable("type") Rating.RatingType type) {
        try {
            if (type == null) {
                return List.of();
            }
            return ratingRepository.findByType(type);
        } catch (Exception e) {
            System.err.println("Error getting ratings by type " + type + ": " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
    
    @GetMapping("/restaurant/{restaurantId}/average")
    @Operation(summary = "Получить средний рейтинг ресторана", description = "Получить средний рейтинг для ресторана")
    public Double getAverageRestaurantRating(@PathVariable("restaurantId") Long restaurantId) {
        try {
            if (restaurantId == null) {
                return 0.0;
            }
            
            // Получаем только одобренные рейтинги типа RESTAURANT
            List<Rating> restaurantRatings = ratingRepository.findByRestaurantIdAndTypeAndStatus(
                    restaurantId, 
                    Rating.RatingType.RESTAURANT,
                    Rating.RatingStatus.APPROVED
            );
            
            // Если нет рейтингов типа RESTAURANT, пробуем все рейтинги ресторана со статусом APPROVED
            if (restaurantRatings.isEmpty()) {
                restaurantRatings = ratingRepository.findByRestaurantIdAndStatus(
                        restaurantId,
                        Rating.RatingStatus.APPROVED
                );
            }
            
            if (restaurantRatings.isEmpty()) {
                return 0.0;
            }
            
            // Вычисляем среднее значение рейтинга
            return restaurantRatings.stream()
                    .filter(rating -> rating.getRating() != null && 
                           rating.getRating() >= 1 && 
                           rating.getRating() <= 5)
                    .mapToDouble(rating -> rating.getRating().doubleValue())
                    .average()
                    .orElse(0.0);
        } catch (Exception e) {
            System.err.println("Error calculating average rating for restaurant " + restaurantId + ": " + e.getMessage());
            e.printStackTrace();
            return 0.0;
        }
    }
}
