package ku.restaurant.listener;

import ku.restaurant.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * Lab 5: accountability - log successful and failed login attempts.
 * Users get a generic error message, but the log records the detailed reason.
 */
@Component
public class AuthenticationEventListener {

    Logger logger = LoggerFactory.getLogger(AuthenticationEventListener.class);

    private UserService userService;

    @Autowired
    public AuthenticationEventListener(UserService userService) {
        this.userService = userService;
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        User user = (User) event.getAuthentication().getPrincipal();
        logger.info(user.getUsername() + " has successfully logged in at "
                + Instant.now());

        // Homework (Lab 5): access control logging - record the roles of the user signing in
        List<String> roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        logger.info("Authorization: user '{}' signed in with roles {}",
                user.getUsername(), roles);
    }

    @EventListener
    public void onFailure(AuthenticationFailureBadCredentialsEvent event) {
        String username = (String) event.getAuthentication().getPrincipal();

        if (userService.userExists(username))
            logger.warn("Failed login attempt [incorrect PASSWORD]");
        else
            logger.warn("Failed login attempt [incorrect USERNAME]");
    }
}
