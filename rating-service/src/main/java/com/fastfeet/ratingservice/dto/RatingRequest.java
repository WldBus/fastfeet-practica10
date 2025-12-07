package com.fastfeet.ratingservice.dto;

import com.fastfeet.ratingservice.model.Rating;

public class RatingRequest {
    private Long userId;
    private Long orderId;
    private Long restaurantId;
    private Rating.RatingType type;
    private Integer rating;
    private String comment;
    
    // Getters and Setters
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public Long getOrderId() {
        return orderId;
    }
    
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
    
    public Long getRestaurantId() {
        return restaurantId;
    }
    
    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }
    
    public Rating.RatingType getType() {
        return type;
    }
    
    public void setType(Rating.RatingType type) {
        this.type = type;
    }
    
    public Integer getRating() {
        return rating;
    }
    
    public void setRating(Integer rating) {
        this.rating = rating;
    }
    
    public String getComment() {
        return comment;
    }
    
    public void setComment(String comment) {
        this.comment = comment;
    }
    
    @Override
    public String toString() {
        return "RatingRequest{" +
                "userId=" + userId +
                ", orderId=" + orderId +
                ", restaurantId=" + restaurantId +
                ", type=" + type +
                ", rating=" + rating +
                ", comment='" + comment + '\'' +
                '}';
    }
}















