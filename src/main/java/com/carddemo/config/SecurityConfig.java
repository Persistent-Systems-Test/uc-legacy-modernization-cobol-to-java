package com.carddemo.config;

import com.carddemo.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security configuration replacing CICS USRSEC-based authentication.
 *
 * <p>The original COBOL application used:
 * <ul>
 *   <li>COSGN00C — sign-on screen, READ USRSEC VSAM to validate credentials</li>
 *   <li>SEC-USR-TYPE field (A/U) — routed to COADM01C (admin) or COMEN01C (user)</li>
 *   <li>CICS pseudo-conversational RETURN TRANSID with COMMAREA for session state</li>
 * </ul>
 *
 * <p>Modernized to:
 * <ul>
 *   <li>Stateless JWT authentication — no server-side session (replaces COMMAREA)</li>
 *   <li>Role-based access: ROLE_ADMIN for SEC-USR-TYPE='A', ROLE_USER for 'U'</li>
 *   <li>/admin/** endpoints restricted to ROLE_ADMIN (replaces COADM01C menu gating)</li>
 *   <li>All other /api/** endpoints require authentication (replaces sign-on check)</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/**").authenticated()
                        .anyRequest().permitAll()
                )
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
