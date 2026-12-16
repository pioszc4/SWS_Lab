package ku.restaurant.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class JwtUtil {

    // Lab 8: Key: token -> value: username
    // we usually store these tokens in an in-memory database such as Redis
    private final Map<String, String> tokenStore = new ConcurrentHashMap<>();

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private int jwtExpirationMs;

    private SecretKey key;

    // Initializes the key after the class is instantiated and
    // the jwtSecret is injected, preventing the repeated creation
    // of the key and enhancing performance
    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    // Generate JWT token
    public String generateToken(String username) {
        String token = Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
        tokenStore.put(token, username);
        return token;
    }

    // Get username from JWT token
    public String getUsernameFromToken(String token) {
        return Jwts.parser()
                .verifyWith(key).build()
                .parseSignedClaims(token)
                .getPayload().getSubject();
    }

    /**
     * Validate JWT token.
     * Instead of catching and printing errors here, every failure is thrown as a
     * {@link JwtException} subclass and handled centrally in GlobalExceptionHandler:
     * <ul>
     *   <li>{@link io.jsonwebtoken.security.SignatureException} - invalid signature</li>
     *   <li>{@link MalformedJwtException} - malformed or empty token</li>
     *   <li>{@link ExpiredJwtException} - token expired</li>
     *   <li>{@link UnsupportedJwtException} - unsupported token</li>
     *   <li>{@link JwtException} - token was invalidated by logout</li>
     * </ul>
     * @return true if the token is valid (never returns false; throws instead)
     */
    public boolean validateJwtToken(String token) {
        if (token == null || token.isBlank())
            throw new MalformedJwtException("JWT claims string is empty");

        Jwts.parser()
                .verifyWith(key).build()
                .parseSignedClaims(token);

        // Lab 8: a token that was invalidated by logout is no longer accepted
        if (!tokenStore.containsKey(token))
            throw new JwtException("JWT token has been invalidated (logged out)");

        return true;
    }

    // Lab 8: logout
    public void invalidateToken(String token) {
        tokenStore.remove(token);
    }
}
