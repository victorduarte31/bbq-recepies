package com.texasbbq.auth;

import com.texasbbq.common.ErrorResponse;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.HttpHeaders;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate limit por IP para /api/auth/login e /api/auth/register (sliding window in-memory).
 * Limitação conhecida: contagem é por-instância. Em deploy multi-instância, mover para Redis ou similar.
 */
@Provider
@Priority(Priorities.AUTHENTICATION - 100)
public class AuthRateLimitFilter implements ContainerRequestFilter {

    private static final Logger LOG = Logger.getLogger(AuthRateLimitFilter.class);

    @ConfigProperty(name = "app.auth.rate-limit.max-requests", defaultValue = "10")
    int maxRequests;

    @ConfigProperty(name = "app.auth.rate-limit.window-seconds", defaultValue = "60")
    long windowSeconds;

    @Inject
    HttpHeaders headers;

    @Context
    jakarta.ws.rs.core.UriInfo uriInfo;

    private final ConcurrentHashMap<String, Deque<Instant>> hits = new ConcurrentHashMap<>();

    @Override
    public void filter(ContainerRequestContext ctx) {
        String path = uriInfo.getPath();
        if (!path.endsWith("auth/login") && !path.endsWith("auth/register")) return;

        String key = clientIp() + ":" + path;
        Instant now = Instant.now();
        Duration window = Duration.ofSeconds(windowSeconds);

        Deque<Instant> bucket = hits.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (bucket) {
            while (!bucket.isEmpty() && Duration.between(bucket.peekFirst(), now).compareTo(window) > 0) {
                bucket.pollFirst();
            }
            if (bucket.size() >= maxRequests) {
                LOG.warnf("Rate limit excedido em %s para %s", path, clientIp());
                ctx.abortWith(Response.status(429)
                        .type(MediaType.APPLICATION_JSON)
                        .entity(ErrorResponse.of(429, "Muitas tentativas. Tente novamente em instantes."))
                        .build());
                return;
            }
            bucket.addLast(now);
        }
    }

    private String clientIp() {
        String fwd = headers.getHeaderString("X-Forwarded-For");
        if (fwd != null && !fwd.isBlank()) {
            int comma = fwd.indexOf(',');
            return (comma > 0 ? fwd.substring(0, comma) : fwd).trim();
        }
        String real = headers.getHeaderString("X-Real-IP");
        return real != null && !real.isBlank() ? real.trim() : "unknown";
    }
}
