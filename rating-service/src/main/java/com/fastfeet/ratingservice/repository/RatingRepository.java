package com.fastfeet.ratingservice.repository;

import com.fastfeet.ratingservice.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    
    List<Rating> findByUserId(Long userId);
    
    List<Rating> findByOrderId(Long orderId);
    
    List<Rating> findByRestaurantId(Long restaurantId);
    
    List<Rating> findByRestaurantIdAndType(Long restaurantId, Rating.RatingType type);
    
    List<Rating> findByType(Rating.RatingType type);
    
    List<Rating> findByRestaurantIdAndStatus(Long restaurantId, Rating.RatingStatus status);
    
    List<Rating> findByRestaurantIdAndTypeAndStatus(Long restaurantId, Rating.RatingType type, Rating.RatingStatus status);
}















