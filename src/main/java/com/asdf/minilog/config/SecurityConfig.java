package com.asdf.minilog.config;

import com.asdf.minilog.security.JWTAuthenticationEntryPoint;
import com.asdf.minilog.security.JWTRequstFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = false)
public class SecurityConfig {
    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    private final JWTAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JWTRequstFilter jwtRequstFilter;

    public SecurityConfig(
            JWTAuthenticationEntryPoint jwtAuthenticationEntryPoint,
            JWTRequstFilter jwtRequstFilter) {
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
        this.jwtRequstFilter = jwtRequstFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
            throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(
                        (requset) ->
                                requset.requestMatchers(
                                                "/api/v2/auth/login",
                                                "/swagger-ui/**",
                                                "/v3.api-docs/**")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/v2/user")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.GET, "/api/v2/user")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.DELETE, "/api/v2/user/{userId}")
                                        .hasRole("ADMIN")
                                        .anyRequest()
                                        .authenticated())
                .exceptionHandling(
                        httpSecurityExceptionHandlingConfigurer ->
                                httpSecurityExceptionHandlingConfigurer.authenticationEntryPoint(
                                        jwtAuthenticationEntryPoint))
                .sessionManagement(
                        httpSecuritySessionManagementConfigurer ->
                                httpSecuritySessionManagementConfigurer.sessionCreationPolicy(
                                        SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtRequstFilter, UsernamePasswordAuthenticationFilter.class);

        return httpSecurity.build();
    }
}
