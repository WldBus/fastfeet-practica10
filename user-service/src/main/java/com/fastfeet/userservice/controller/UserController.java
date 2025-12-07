package com.fastfeet.userservice.controller;

import com.fastfeet.userservice.dto.ForgotPasswordRequest;
import com.fastfeet.userservice.dto.LoginRequest;
import com.fastfeet.userservice.dto.LoginResponse;
import com.fastfeet.userservice.dto.ResetPasswordRequest;
import com.fastfeet.userservice.dto.UserRegistrationRequest;
import com.fastfeet.userservice.model.Role;
import com.fastfeet.userservice.model.User;
import com.fastfeet.userservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Управление пользователями", description = "API для регистрации, аутентификации и управления пользователями")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/test")
    @Operation(summary = "Тестовый эндпоинт", description = "Простой тестовый эндпоинт для проверки работы сервиса")
    public String test() {
        return "User Service is working!";
    }
    
    @PostMapping("/register")
    @Operation(summary = "Регистрация нового пользователя", description = "Зарегистрировать нового пользователя с email, паролем и ролью")
    public ResponseEntity<User> register(@RequestBody UserRegistrationRequest request) {
        // Валидация и логирование роли
        Role role = request.getRole();
        if (role == null) {
            // Если роль не указана, устанавливаем CUSTOMER по умолчанию
            role = Role.CUSTOMER;
            System.out.println("Warning: Role was null, setting default role to CUSTOMER");
        } else {
            System.out.println("Registering user with role: " + role);
        }
        
        User user = new User(request.getEmail(), request.getPassword(), 
                           request.getFirstName(), request.getLastName(), role);
        user.setPhone(request.getPhone());
        User savedUser = userService.register(user);
        System.out.println("User registered successfully with role: " + savedUser.getRole());
        return ResponseEntity.ok(savedUser);
    }
    
    @PostMapping("/login")
    @Operation(summary = "Вход пользователя", description = "Аутентифицировать пользователя и вернуть JWT токен")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        if (request.getEmail() == null || request.getEmail().trim().isEmpty() ||
            request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        User user = userService.login(request.getEmail(), request.getPassword());
        String token = userService.generateTokenForUser(user);
        
        LoginResponse response = new LoginResponse(
            token, 
            user.getEmail(), 
            user.getRole().name(),
            user.getId(),
            user.getFirstName(),
            user.getLastName()
        );
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "Получить всех пользователей", description = "Получить список всех пользователей (только для администратора)")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Получить пользователя по ID", description = "Получить пользователя по идентификатору")
    public ResponseEntity<User> getUserById(@PathVariable("id") Long id) {
        Optional<User> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/role/{role}")
    @Operation(summary = "Получить пользователей по роли", description = "Получить пользователей по роли (CUSTOMER, COURIER, ADMIN)")
    public ResponseEntity<List<User>> getUsersByRole(@PathVariable Role role) {
        List<User> users = userService.getUsersByRole(role);
        return ResponseEntity.ok(users);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Обновить пользователя", description = "Обновить информацию о пользователе")
    public ResponseEntity<User> updateUser(@PathVariable("id") Long id, @RequestBody User userDetails) {
        User updatedUser = userService.updateUser(id, userDetails);
        return ResponseEntity.ok(updatedUser);
    }
    
    @PutMapping("/{id}/address")
    @Operation(summary = "Обновить адрес пользователя", description = "Обновить адрес доставки для пользователя")
    public ResponseEntity<User> updateUserAddress(
            @PathVariable("id") Long id, 
            @RequestBody(required = false) Map<String, String> request) {
        String address = request != null ? request.get("address") : null;
        User updatedUser = userService.updateUserAddress(id, address);
        return ResponseEntity.ok(updatedUser);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить пользователя", description = "Удалить пользователя по идентификатору")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/forgot-password")
    @Operation(summary = "Запрос на сброс пароля", description = "Запросить токен для сброса пароля по email пользователя")
    public ResponseEntity<Map<String, Object>> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Email is required");
            return ResponseEntity.badRequest().body(response);
        }
        
        String token = userService.requestPasswordReset(request.getEmail());
        
        Map<String, Object> response = new HashMap<>();
        if (token != null) {
            response.put("success", true);
            response.put("message", "Password reset token generated");
            response.put("token", token); // В реальном приложении токен должен отправляться по email
            return ResponseEntity.ok(response);
        } else {
            // Для безопасности не раскрываем, существует ли пользователь
            response.put("success", true);
            response.put("message", "If email exists, password reset token has been sent");
            return ResponseEntity.ok(response);
        }
    }
    
    @PostMapping("/reset-password")
    @Operation(summary = "Сбросить пароль", description = "Сбросить пароль пользователя используя токен сброса")
    public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody ResetPasswordRequest request) {
        if (request.getToken() == null || request.getToken().trim().isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Reset token is required");
            return ResponseEntity.badRequest().body(response);
        }
        
        if (request.getNewPassword() == null || request.getNewPassword().trim().isEmpty() || 
            request.getNewPassword().length() < 6) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "New password must be at least 6 characters long");
            return ResponseEntity.badRequest().body(response);
        }
        
        boolean success = userService.resetPassword(request.getToken(), request.getNewPassword());
        
        Map<String, Object> response = new HashMap<>();
        if (success) {
            response.put("success", true);
            response.put("message", "Password has been reset successfully");
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "Invalid or expired reset token");
            return ResponseEntity.badRequest().body(response);
        }
    }
}
