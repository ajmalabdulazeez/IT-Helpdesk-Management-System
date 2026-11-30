package com.example.helpdesk.config;

import com.example.helpdesk.model.AuthSession;
import com.example.helpdesk.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private AuthService authService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws IOException {

        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        String header = request.getHeader("Authorization");
        String token = (header != null && header.startsWith("Bearer "))
                ? header.substring(7) : null;

        AuthSession session = authService.getSession(token);

        if (session == null) {
            return deny(response, 401, "Please log in");
        }

        if (!allowed(session.getRole(), request.getMethod(), request.getRequestURI())) {
            return deny(response, 403, "You do not have access to this");
        }

        request.setAttribute("session", session);
        return true;
    }

    private boolean allowed(String role, String method, String path) {
        if ("ADMIN".equals(role)) {
            return true;
        }

        if (!path.startsWith("/api/tickets")) {
            return false;
        }

        if ("EMPLOYEE".equals(role)) {
            return "GET".equals(method) || ("POST".equals(method) && path.equals("/api/tickets"));
        }

        if ("TECHNICIAN".equals(role)) {
            return "GET".equals(method) || ("PUT".equals(method) && path.endsWith("/status"));
        }

        return false;
    }

    private boolean deny(HttpServletResponse response, int status, String text)
            throws IOException {
        response.setStatus(status);
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().write(text);
        return false;
    }
}