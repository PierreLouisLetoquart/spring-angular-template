package com.hexaly.backend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Simple per-IP rate limiter using a fixed-window counter.
 *
 * <p>Configure via {@code application.properties}:
 *
 * <pre>
 *   app.rate-limit.enabled=true
 *   app.rate-limit.requests-per-minute=120
 * </pre>
 *
 * <p>This is a basic placeholder — replace with a distributed solution (e.g. Redis + bucket4j) if
 * you run multiple instances behind a load balancer.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RateLimitFilter extends OncePerRequestFilter {

  private final boolean enabled;
  private final int requestsPerMinute;
  private final ConcurrentHashMap<String, RateWindow> clients = new ConcurrentHashMap<>();

  public RateLimitFilter(
      @Value("${app.rate-limit.enabled:true}") boolean enabled,
      @Value("${app.rate-limit.requests-per-minute:120}") int requestsPerMinute) {
    this.enabled = enabled;
    this.requestsPerMinute = requestsPerMinute;
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getRequestURI();
    return path.startsWith("/actuator/")
        || path.startsWith("/swagger-ui/")
        || path.startsWith("/v3/api-docs");
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    if (!enabled) {
      filterChain.doFilter(request, response);
      return;
    }

    String clientIp = resolveClientIp(request);
    RateWindow window = clients.computeIfAbsent(clientIp, k -> new RateWindow());

    if (window.tryAcquire(requestsPerMinute)) {
      filterChain.doFilter(request, response);
    } else {
      response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
      response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
      response
          .getWriter()
          .write(
              """
          {"type":"about:blank","title":"Too Many Requests","status":429,\
          "detail":"Rate limit exceeded. Try again later."}\
          """);
    }
  }

  private static String resolveClientIp(HttpServletRequest request) {
    String forwarded = request.getHeader("X-Forwarded-For");
    if (forwarded != null && !forwarded.isEmpty()) {
      return forwarded.split(",")[0].trim();
    }
    return request.getRemoteAddr();
  }

  /** Fixed-window counter that resets every 60 seconds. */
  private static class RateWindow {
    private final AtomicInteger count = new AtomicInteger(0);
    private volatile long windowStart = System.currentTimeMillis();

    boolean tryAcquire(int limit) {
      long now = System.currentTimeMillis();
      if (now - windowStart >= 60_000) {
        synchronized (this) {
          if (now - windowStart >= 60_000) {
            count.set(0);
            windowStart = now;
          }
        }
      }
      return count.incrementAndGet() <= limit;
    }
  }
}
