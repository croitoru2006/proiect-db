package ro.fuelflow.server.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {
    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"/api/auth/login".equals(request.getServletPath());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        // Pastram ID-ul clientului ca sa putem urmari acelasi login in ambele loguri.
        String flowId = request.getHeader("X-Flow-ID");
        if (flowId == null || !flowId.matches("[A-Za-z0-9_-]{1,64}")) {
            flowId = "login-" + UUID.randomUUID().toString().substring(0, 8);
        }
        long started = System.nanoTime();
        try (MDC.MDCCloseable ignored = MDC.putCloseable("flow", flowId)) {
            response.setHeader("X-Flow-ID", flowId);
            logger.info("{} {}", request.getMethod(), request.getRequestURI());
            try {
                chain.doFilter(request, response);
            } finally {
                long elapsedMs = Duration.ofNanos(System.nanoTime() - started).toMillis();
                logger.info("{} {} -> HTTP {} ({} ms)", request.getMethod(), request.getRequestURI(), response.getStatus(), elapsedMs);
            }
        }
    }
}
