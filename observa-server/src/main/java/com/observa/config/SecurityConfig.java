package com.observa.config;

import com.observa.security.ApiKeyAuthenticationEntryPoint;
import com.observa.security.ApiKeyAuthenticationFilter;
import com.observa.security.ApiKeyAuthenticationProvider;
import com.observa.security.JwtAccessDeniedHandler;
import com.observa.security.JwtAuthenticationEntryPoint;
import com.observa.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;

/**
 * Two independent filter chains:
 * <ol>
 *   <li>Telemetry ({@code /telemetry/**}): API-key authentication only.</li>
 *   <li>Everything else: JWT bearer authentication for administrators.</li>
 * </ol>
 * A request is handled by exactly one chain, so the two mechanisms never see each other's credentials.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    public static final String ADMIN_ROLE = "ADMIN";

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * One manager with two providers; each provider handles only its own token type:
     * ApiKeyAuthenticationToken → API-key provider, UsernamePasswordAuthenticationToken (login) → DAO provider.
     * ProviderManager erases credentials (raw key, password) from successful results by default.
     */
    @Bean
    public AuthenticationManager authenticationManager(ApiKeyAuthenticationProvider apiKeyAuthenticationProvider,
                                                       PasswordEncoder passwordEncoder,
                                                       @Value("${observa.admin.username}") String adminUsername,
                                                       @Value("${observa.admin.password-hash}") String adminPasswordHash) {
        if (adminUsername.isBlank()) {
            throw new IllegalStateException("observa.admin.username must not be blank");
        }
        if (!adminPasswordHash.matches("^\\$2[aby]?\\$\\d{2}\\$.{53}$")) {
            throw new IllegalStateException("observa.admin.password-hash must be a BCrypt hash, not a plaintext password");
        }

        // Single administrator from configuration; the password exists here only as a BCrypt hash.
        UserDetailsService administrators = new InMemoryUserDetailsManager(User.withUsername(adminUsername)
                .password(adminPasswordHash)
                .roles(ADMIN_ROLE)
                .build());
        DaoAuthenticationProvider adminProvider = new DaoAuthenticationProvider(administrators);
        adminProvider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(apiKeyAuthenticationProvider, adminProvider);
    }

    @Bean
    @Order(1)
    public SecurityFilterChain telemetrySecurityFilterChain(HttpSecurity http,
                                                            AuthenticationManager authenticationManager,
                                                            ApiKeyAuthenticationEntryPoint apiKeyEntryPoint) throws Exception {
        // Created here, not as a bean, so it is registered in this security chain only.
        ApiKeyAuthenticationFilter apiKeyFilter = new ApiKeyAuthenticationFilter(authenticationManager, apiKeyEntryPoint);

        statelessApi(http)
                .securityMatcher("/telemetry/**")
                .exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(apiKeyEntryPoint))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, ApiKeyAuthenticationFilter.TELEMETRY_PATH).authenticated()
                        // Other methods on /telemetry/** keep their existing behaviour (e.g. 405).
                        .anyRequest().permitAll())
                .addFilterBefore(apiKeyFilter, AnonymousAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain managementSecurityFilterChain(HttpSecurity http,
                                                             JwtDecoder jwtDecoder,
                                                             JwtAuthenticationEntryPoint jwtEntryPoint,
                                                             JwtAccessDeniedHandler jwtAccessDeniedHandler) throws Exception {
        // Created here, not as a bean, so it is registered in this security chain only.
        JwtAuthenticationFilter jwtFilter = new JwtAuthenticationFilter(jwtDecoder, jwtEntryPoint);

        statelessApi(http)
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(jwtEntryPoint)       // no/invalid/expired token → 401
                        .accessDeniedHandler(jwtAccessDeniedHandler))  // valid token, missing role → 403
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers("/error").permitAll()
                        // Application, environment and API-key management (create and revoke).
                        .requestMatchers("/applications", "/applications/**").hasRole(ADMIN_ROLE)
                        // Default deny: anything not explicitly public needs an authenticated user.
                        .anyRequest().authenticated())
                .addFilterBefore(jwtFilter, AnonymousAuthenticationFilter.class);

        return http.build();
    }

    private static HttpSecurity statelessApi(HttpSecurity http) throws Exception {
        return http
                // Credentials arrive in explicit headers, never in cookies, so CSRF does not apply.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable);
    }
}
