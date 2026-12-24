package br.com.horizonte.contact.config;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

// Temporarily blocks an address after several wrong passwords in a row
@Component
public class LoginRateLimiter {

    private static final int MAX_FAILURES = 5;
    private static final Duration LOCKOUT = Duration.ofMinutes(15);

    private record Failures(int total, Instant last) {
        boolean expired() {
            return last.plus(LOCKOUT).isBefore(Instant.now());
        }
    }

    private final Map<String, Failures> failuresByAddress = new ConcurrentHashMap<>();

    public boolean isBlocked(HttpServletRequest request) {
        Failures failures = failuresByAddress.get(address(request));
        return failures != null && !failures.expired() && failures.total() >= MAX_FAILURES;
    }

    public void registerFailure(HttpServletRequest request) {
        failuresByAddress.values().removeIf(Failures::expired);
        failuresByAddress.merge(address(request), new Failures(1, Instant.now()),
                (current, latest) -> new Failures(current.total() + 1, latest.last()));
    }

    public void clear(HttpServletRequest request) {
        failuresByAddress.remove(address(request));
    }

    // Railway provides the visitor's real address in X-Real-IP
    private String address(HttpServletRequest request) {
        String realIp = request.getHeader("X-Real-IP");
        return realIp != null ? realIp : request.getRemoteAddr();
    }
}
