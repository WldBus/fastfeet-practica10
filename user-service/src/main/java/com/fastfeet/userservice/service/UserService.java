package com.fastfeet.userservice.service;

import com.fastfeet.userservice.model.Role;
import com.fastfeet.userservice.model.User;
import com.fastfeet.userservice.repository.UserRepository;
import com.fastfeet.userservice.config.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    public static class DuplicateUserException extends RuntimeException {
        public DuplicateUserException(String message) { super(message); }
    }
    public static class InvalidCredentialsException extends RuntimeException {
        public InvalidCredentialsException(String message) { super(message); }
    }
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public User register(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateUserException("Email already exists");
        }
        
        if (user.getPhone() != null && userRepository.existsByPhone(user.getPhone())) {
            throw new DuplicateUserException("Phone already exists");
        }
        
        // Устанавливаем дефолтную роль, если роль не указана или null
        if (user.getRole() == null) {
            user.setRole(Role.CUSTOMER);
        }
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }
    
    public User login(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        
        User user = userOpt.get();
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        
        if (!user.getActive()) {
            throw new RuntimeException("User account is deactivated");
        }
        
        return user;
    }

    public String generateTokenForUser(User user) {
        return jwtUtil.generateToken(user.getEmail(), user.getRole().name());
    }
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public User updateUser(Long id, User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setFirstName(userDetails.getFirstName());
        user.setLastName(userDetails.getLastName());
        user.setPhone(userDetails.getPhone());
        
        // Обновляем адрес, если он указан
        if (userDetails.getAddress() != null) {
            user.setAddress(userDetails.getAddress());
        }
        
        return userRepository.save(user);
    }
    
    public User updateUserAddress(Long id, String address) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setAddress(address);
        return userRepository.save(user);
    }
    
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
    
    public List<User> getUsersByRole(Role role) {
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == role)
                .toList();
    }
    
    /**
     * Генерирует токен для восстановления пароля
     * @param email email пользователя
     * @return токен для восстановления пароля или null если пользователь не найден
     */
    public String requestPasswordReset(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            // Возвращаем null вместо исключения для безопасности (не раскрываем существование email)
            return null;
        }
        
        User user = userOpt.get();
        
        // Генерируем уникальный токен
        String resetToken = UUID.randomUUID().toString();
        user.setResetToken(resetToken);
        // Токен действителен 1 час
        user.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
        
        userRepository.save(user);
        
        return resetToken;
    }
    
    /**
     * Сбрасывает пароль пользователя по токену
     * @param token токен восстановления
     * @param newPassword новый пароль
     * @return true если успешно, false если токен невалиден или истек
     */
    public boolean resetPassword(String token, String newPassword) {
        // Находим пользователя по токену
        Optional<User> userOpt = userRepository.findByResetToken(token);
        
        if (userOpt.isEmpty()) {
            return false;
        }
        
        User user = userOpt.get();
        
        // Проверяем срок действия токена
        if (user.getResetTokenExpiry() == null || 
            user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            // Токен истек
            user.setResetToken(null);
            user.setResetTokenExpiry(null);
            userRepository.save(user);
            return false;
        }
        
        // Обновляем пароль
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
        
        return true;
    }
}

