package ku.restaurant.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

/**
 * Homework (Lab 5): log access-control (authorization) failures together with the
 * roles of the authenticated user, e.g. a ROLE_USER trying to POST /api/restaurants.
 * Returns 403 Forbidden (authenticated but not allowed) instead of 401.
 */
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    Logger logger = LoggerFactory.getLogger(CustomAccessDeniedHandler.class);

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null) ? auth.getName() : "anonymous";
        List<String> roles = (auth != null)
                ? auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList()
                : List.of();

        logger.warn("Access denied: user '{}' with roles {} attempted {} {}",
                username, roles, request.getMethod(), request.getRequestURI());

        // Write the response directly (sendError would forward to /error)
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.TEXT_PLAIN_VALUE);
        response.getWriter().write("Error: Forbidden");
    }
}
