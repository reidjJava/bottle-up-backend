package com.bottleup.backend.configs;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;

@EnableWebFluxSecurity
@RequiredArgsConstructor
@Configuration()
public class SecurityConfig {

    private final UserAuthProvider userAuthProvider;

    @Bean
    public SecurityWebFilterChain filterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(authorize -> authorize.pathMatchers(
                                "/login",
                                "/register",
                                "/actuator/prometheus",
                                "/actuator/health",
                                "/actuator/monitoring/metrics"
                        ).permitAll()
                        .anyExchange()
                        .authenticated())
                .addFilterAt(authenticationFilter(), SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }

    @Bean
    public AuthenticationWebFilter authenticationFilter() {
        AuthenticationWebFilter filter = new AuthenticationWebFilter(authenticationManager());
        filter.setServerAuthenticationConverter(new JwtAuthenticationConverter(userAuthProvider));
        return filter;
    }

    @Bean
    public ReactiveAuthenticationManager authenticationManager() {
        return new JwtAuthenticationManager(userAuthProvider);
    }
}
