package com.medibook.backend;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwt;

    public AuthInterceptor(JwtUtil jwt) {
        this.jwt = jwt;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler)
            throws Exception {
        String header = req.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return reject(res, "Please log in first");
        }
        try {
            Claims c = jwt.parse(header.substring(7));
            req.setAttribute("userId", Long.valueOf(c.getSubject()));
            req.setAttribute("userName", c.get("name", String.class));
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return reject(res, "Invalid or expired token");
        }
    }

    private boolean reject(HttpServletResponse res, String msg) throws Exception {
        res.setStatus(401);
        res.setContentType("text/plain;charset=UTF-8");
        res.getWriter().write(msg);
        return false;
    }
}