package com.scholario.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int AUTH_LIMIT_PER_MINUTE = 60;
    private final Map<String, Deque<Long>> buckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String path = req.getRequestURI();
        if (path != null && path.startsWith("/api/auth/")) {
            String key = (req.getRemoteAddr() != null ? req.getRemoteAddr() : "local") + ":" + path;
            long now = System.currentTimeMillis();
            Deque<Long> q = buckets.computeIfAbsent(key, k -> new ConcurrentLinkedDeque<>());
            synchronized (q) {
                while (!q.isEmpty() && now - q.peekFirst() > 60_000L) {
                    q.pollFirst();
                }
                if (q.size() >= AUTH_LIMIT_PER_MINUTE) {
                    res.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                    res.setContentType("application/json");
                    res.getWriter().write("{\"success\":false,\"message\":\"Too many authentication requests. Please retry in a minute.\"}");
                    return;
                }
                q.addLast(now);
            }
        }
        chain.doFilter(req, res);
    }
}
