package net.landry.sharemebackend.security.ratelimit;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Filtre HTTP pour appliquer le rate limiting sur toutes les requêtes.
 * Exécuté en premier dans la chaîne de filtres.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;
    private final ObjectMapper objectMapper;

    private static final String[] AUTH_PATHS = {
            "/api/v1/auth/login",
            "/api/v1/auth/register"
    };

    private static final String[] QR_SCAN_PATHS = {
            "/api/v1/share/tokens/",
            "/api/v1/qr/scan/"
    };

    private static final String[] TOKEN_GEN_PATHS = {
            "/api/v1/share/users/",
            "/api/v1/qr/generate"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // Ignorer les requêtes OPTIONS (CORS preflight)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = extractClientIp(request);
        String path = request.getRequestURI();

        RateLimitService.RateLimitResult result = determineAndApplyRateLimit(request, clientIp, path);

        if (!result.allowed()) {
            sendRateLimitExceededResponse(response, result, path);
            return;
        }

        // Ajouter les headers de rate limit à la réponse
        addRateLimitHeaders(response, result);

        filterChain.doFilter(request, response);
    }

    private RateLimitService.RateLimitResult determineAndApplyRateLimit(
            HttpServletRequest request, String clientIp, String path) {

        // Rate limit pour authentification
        if (isAuthPath(path)) {
            return rateLimitService.tryConsumeAuth(clientIp);
        }

        // Rate limit pour scan QR (publics)
        if (isQrScanPath(path)) {
            return rateLimitService.tryConsumeQrScan(clientIp);
        }

        // Rate limit pour génération de tokens
        if (isTokenGenerationPath(path) && "POST".equalsIgnoreCase(request.getMethod())) {
            String userId = extractUserIdFromPath(path);
            if (userId != null) {
                return rateLimitService.tryConsumeTokenGeneration(userId);
            }
        }

        // Rate limit API général
        return rateLimitService.tryConsumeApi(clientIp);
    }

    private boolean isAuthPath(String path) {
        for (String authPath : AUTH_PATHS) {
            if (path.startsWith(authPath)) {
                return true;
            }
        }
        return false;
    }

    private boolean isQrScanPath(String path) {
        for (String qrPath : QR_SCAN_PATHS) {
            if (path.contains(qrPath) && !path.contains("/revoke")) {
                return true;
            }
        }
        return false;
    }

    private boolean isTokenGenerationPath(String path) {
        for (String tokenPath : TOKEN_GEN_PATHS) {
            if (path.contains(tokenPath) && path.contains("/tokens")) {
                return true;
            }
        }
        return path.contains("/qr/generate");
    }

    private String extractUserIdFromPath(String path) {
        // Pattern: /api/v1/share/users/{userId}/tokens
        String[] parts = path.split("/");
        for (int i = 0; i < parts.length - 1; i++) {
            if ("users".equals(parts[i]) && i + 1 < parts.length) {
                return parts[i + 1];
            }
        }
        return null;
    }

    private String extractClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }

    private void addRateLimitHeaders(HttpServletResponse response, RateLimitService.RateLimitResult result) {
        response.setHeader("X-RateLimit-Remaining", String.valueOf(result.remainingTokens()));
    }

    private void sendRateLimitExceededResponse(HttpServletResponse response,
                                                RateLimitService.RateLimitResult result,
                                                String path) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader("Retry-After", String.valueOf(result.retryAfterSeconds()));
        response.setHeader("X-RateLimit-Remaining", "0");

        Map<String, Object> errorBody = new HashMap<>();
        errorBody.put("status", HttpStatus.TOO_MANY_REQUESTS.value());
        errorBody.put("error", "Too Many Requests");
        errorBody.put("message", "Rate limit exceeded. Please try again later.");
        errorBody.put("retryAfterSeconds", result.retryAfterSeconds());
        errorBody.put("path", path);
        errorBody.put("timestamp", Instant.now().toString());

        response.getWriter().write(objectMapper.writeValueAsString(errorBody));
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // Ne pas filtrer les endpoints statiques et documentation
        return path.startsWith("/swagger-ui") ||
               path.startsWith("/v3/api-docs") ||
               path.startsWith("/actuator");
    }
}
