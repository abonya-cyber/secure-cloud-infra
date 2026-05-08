package kz.narxoz.securecloud.security;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class AuthorizationFailureHandler implements AccessDeniedHandler {

    private final Counter authorizationFailureCounter;

    public AuthorizationFailureHandler(MeterRegistry meterRegistry) {
        this.authorizationFailureCounter = Counter.builder("security_authorization_failures_total")
                .description("Total number of authorization failures with HTTP 403")
                .register(meterRegistry);
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException, ServletException {
        authorizationFailureCounter.increment();
        response.sendRedirect("/access-denied");
    }
}