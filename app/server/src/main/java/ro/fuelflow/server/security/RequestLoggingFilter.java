package ro.fuelflow.server.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.slf4j.event.Level;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.UUID;

// Leaga logurile HTTP de logurile clientului prin X-Flow-ID; este inregistrat automat de Spring.
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);

    // Filtreaza doar API-ul proiectului; Spring foloseste rezultatul inaintea fiecarei cereri.
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getServletPath().startsWith("/api/");
    }

    // Pastreaza ID-ul fluxului pana se termina cererea; polling-ul este logat doar la DEBUG.
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String flowId = request.getHeader("X-Flow-ID");

        if (flowId == null || !flowId.matches("[A-Za-z0-9_-]{1,64}")) {
            flowId = "request-" + UUID.randomUUID().toString().substring(0, 8);
        }

        Level level = "GET".equals(request.getMethod()) ? Level.DEBUG : Level.INFO;
        long started = System.nanoTime();

        try (MDC.MDCCloseable ignored = MDC.putCloseable("flow", flowId)) {
            response.setHeader("X-Flow-ID", flowId);
            logger.atLevel(level).log("{} {}", request.getMethod(), request.getRequestURI());

            chain.doFilter(request, response);

            long elapsed = Duration.ofNanos(System.nanoTime() - started).toMillis();
            logger.atLevel(level).log("{} {} -> HTTP {} ({} ms)",
                    request.getMethod(), request.getRequestURI(), response.getStatus(), elapsed);
        }
    }
}
