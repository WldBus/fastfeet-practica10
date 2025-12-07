package com.fastfeet.restaurantservice.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * CORS фильтр только для прямых подключений (не через Gateway).
 * Проверяет, идет ли запрос через Gateway, и добавляет CORS только для прямых подключений.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DirectCorsFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        
        String origin = request.getHeader("Origin");
        
        // Проверяем, идет ли запрос через Gateway
        // Если есть X-Forwarded-* заголовки или Host указывает на Gateway порт - это запрос через Gateway
        boolean isFromGateway = request.getHeader("X-Forwarded-Host") != null ||
                                request.getHeader("X-Forwarded-Proto") != null ||
                                request.getHeader("X-Forwarded-Port") != null ||
                                (request.getHeader("Host") != null && request.getHeader("Host").contains(":8080"));
        
        // Добавляем CORS заголовки ТОЛЬКО для прямых запросов (не через Gateway)
        if (origin != null && origin.equals("http://localhost:3001") && !isFromGateway) {
            response.setHeader("Access-Control-Allow-Origin", origin);
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, PATCH");
            response.setHeader("Access-Control-Allow-Headers", "*");
            response.setHeader("Access-Control-Max-Age", "3600");
        }
        
        // Обрабатываем preflight запросы (OPTIONS)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }
        
        chain.doFilter(req, res);
    }
}








