package ku.restaurant.controller;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    // Lab 5: log detailed errors, return generic messages to the client
    Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Generic message for every JWT problem - details only go to the log
    private static final String INVALID_TOKEN_MESSAGE = "Error: Invalid or expired authentication token";

    // Lab 4: thrown by @Valid when a DTO violates its constraints
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));

        logger.error("JSON Input Error: {}", errors);

        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<String> handleEntityNotFoundExceptions(
            EntityNotFoundException ex) {
        logger.error("Entity not found: {}", ex.getMessage());
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    // Restaurant name already exists, and (homework) username already taken
    @ExceptionHandler(EntityExistsException.class)
    public ResponseEntity<String> handleEntityExistsExceptions(
            EntityExistsException ex) {
        logger.error("Entity already exists: {}", ex.getMessage());
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    // Lab 4: failed login (thrown by Spring's AuthenticationManager)
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<String> handleBadCredentialsExceptions(
            BadCredentialsException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    // ------------------------------------------------------------------
    // Homework (Lab 4): exceptions that JwtUtil / JwtAuthFilter /
    // JwtCookieAuthFilter used to catch and System.out.println() themselves
    // ------------------------------------------------------------------

    @ExceptionHandler(SignatureException.class)
    public ResponseEntity<String> handleJwtSignatureException(SignatureException ex) {
        logger.warn("Invalid JWT signature: {}", ex.getMessage());
        return new ResponseEntity<>(INVALID_TOKEN_MESSAGE, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(MalformedJwtException.class)
    public ResponseEntity<String> handleMalformedJwtException(MalformedJwtException ex) {
        logger.warn("Invalid JWT token: {}", ex.getMessage());
        return new ResponseEntity<>(INVALID_TOKEN_MESSAGE, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<String> handleExpiredJwtException(ExpiredJwtException ex) {
        logger.warn("JWT token is expired: {}", ex.getMessage());
        return new ResponseEntity<>(INVALID_TOKEN_MESSAGE, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(UnsupportedJwtException.class)
    public ResponseEntity<String> handleUnsupportedJwtException(UnsupportedJwtException ex) {
        logger.warn("JWT token is unsupported: {}", ex.getMessage());
        return new ResponseEntity<>(INVALID_TOKEN_MESSAGE, HttpStatus.UNAUTHORIZED);
    }

    // Any other JWT problem, e.g. a token invalidated by logout
    @ExceptionHandler(JwtException.class)
    public ResponseEntity<String> handleJwtException(JwtException ex) {
        logger.warn("JWT token rejected: {}", ex.getMessage());
        return new ResponseEntity<>(INVALID_TOKEN_MESSAGE, HttpStatus.UNAUTHORIZED);
    }

    // A valid token whose user no longer exists in the database
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<String> handleUsernameNotFoundException(UsernameNotFoundException ex) {
        logger.warn("Cannot set user authentication: {}", ex.getMessage());
        return new ResponseEntity<>(INVALID_TOKEN_MESSAGE, HttpStatus.UNAUTHORIZED);
    }

    // ------------------------------------------------------------------
    // Other classes (Lab 4 homework: "add exception handlers to other classes")
    // ------------------------------------------------------------------

    // Lab 6: ?sortBy=<unknown property> used to produce a 500
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<String> handlePropertyReferenceException(PropertyReferenceException ex) {
        logger.error("Invalid sort property: {}", ex.getMessage());
        return new ResponseEntity<>("Error: Invalid sortBy parameter", HttpStatus.BAD_REQUEST);
    }

    // Lab 9: e.g. a malformed Google credential passed to GoogleIdTokenVerifier
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
        logger.error("Illegal argument: {}", ex.getMessage(), ex);
        return new ResponseEntity<>("Error: Invalid request", HttpStatus.BAD_REQUEST);
    }
}
