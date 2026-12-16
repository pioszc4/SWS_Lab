package ku.restaurant.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    // Lab 8: name of the HttpOnly cookie holding the JWT (DRY: shared by controller + filter)
    public static final String AUTH_COOKIE_NAME = "__Host-token";

    private UnauthorizedEntryPointJwt unauthorizedHandler;
    private CustomAccessDeniedHandler accessDeniedHandler;
    private JwtCookieAuthFilter jwtCookieAuthFilter;

    @Autowired
    public SecurityConfig(UnauthorizedEntryPointJwt unauthorizedHandler,
                          CustomAccessDeniedHandler accessDeniedHandler,
                          JwtCookieAuthFilter jwtCookieAuthFilter) {
        this.unauthorizedHandler = unauthorizedHandler;
        this.accessDeniedHandler = accessDeniedHandler;
        this.jwtCookieAuthFilter = jwtCookieAuthFilter;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration
    ) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Lab 8: use the CorsFilter bean from CorsConfig
                .cors(Customizer.withDefaults())

                // Disable CSRF (not needed for stateless JWT; cookie is SameSite=Strict)
                .csrf(csrf -> csrf.disable())

                // Set session management to stateless
                .sessionManagement(sessionMnt ->
                        sessionMnt.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Set unauthorized (401) and access denied (403, logged with roles) handlers
                .exceptionHandling(exceptionHandling ->
                        exceptionHandling
                                .authenticationEntryPoint(unauthorizedHandler)
                                .accessDeniedHandler(accessDeniedHandler)
                )

                // Set permissions on endpoints
                .authorizeHttpRequests(authorizeRequests ->
                        authorizeRequests
                                // Our public endpoints
                                .requestMatchers("/api/auth/**").permitAll()

                                // Lab 3: Role-based endpoints (RBAC)
                                .requestMatchers(HttpMethod.GET, "/api/restaurants/**")
                                    .hasAnyAuthority("ROLE_USER", "ROLE_ADMIN")
                                .requestMatchers(HttpMethod.POST, "/api/restaurants")
                                    .hasAnyAuthority("ROLE_ADMIN")
                                .requestMatchers(HttpMethod.PUT, "/api/restaurants")
                                    .hasAnyAuthority("ROLE_ADMIN")
                                // "/**" so DELETE /api/restaurants/{id} is also admin-only
                                .requestMatchers(HttpMethod.DELETE, "/api/restaurants/**")
                                    .hasAnyAuthority("ROLE_ADMIN")
                                .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")

                                // All other endpoints require authentication
                                .anyRequest().authenticated()
                );

        // Lab 8: authenticate with the JWT from the HttpOnly cookie (replaces the Bearer filter)
        http.addFilterBefore(jwtCookieAuthFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // The JWT filters are @Components, so Spring Boot would ALSO register them as plain
    // servlet filters outside the security chain. Disable that so they only run inside it.
    @Bean
    public FilterRegistrationBean<JwtCookieAuthFilter> jwtCookieFilterRegistration(JwtCookieAuthFilter filter) {
        FilterRegistrationBean<JwtCookieAuthFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public FilterRegistrationBean<JwtAuthFilter> jwtBearerFilterRegistration(JwtAuthFilter filter) {
        FilterRegistrationBean<JwtAuthFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Lab 2: Argon2id (needs the bcprov-jdk18on dependency).
        // Recommended values are at least 19 MiB memory, 2 iterations, and 1 parallelism.
        return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
        // Or specify custom parameters:
        // return new Argon2PasswordEncoder(16, 32, 1, 19 * 1024, 2);
    }

    // Only needed for the H2 console (test profile). Remove when only using MySQL/PostgreSQL.
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring()
                .requestMatchers("/h2-console/**");
    }
}
