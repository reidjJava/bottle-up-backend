package com.bottleup.backend.configs;

import com.auth0.jwt.exceptions.TokenExpiredException;
import com.bottleup.backend.configuration.UserAuthProvider;
import com.bottleup.backend.exception.WebAppException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final UserAuthProvider userAuthProvider;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NotNull HttpServletResponse response,
            @NotNull FilterChain filterChain
    ) throws ServletException, IOException {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader != null) {
            String[] authStringSegments = authHeader.split(" ");
            if (authStringSegments.length == 2 && "Bearer".equals(authStringSegments[0])) {
                try {
                    SecurityContextHolder.getContext()
                            .setAuthentication(userAuthProvider.validateToken(authStringSegments[1]));
                } catch (TokenExpiredException exception) {
                    SecurityContextHolder.clearContext();
                    throw new WebAppException("The token has expired", HttpStatus.UNAUTHORIZED);
                } catch (RuntimeException exception) {
                    SecurityContextHolder.clearContext();
                    throw new WebAppException("Token verification error", HttpStatus.UNAUTHORIZED);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || header.isBlank()) {
            return false;
        }

        String[] authorizationParts = header.split(" ");

        return authorizationParts.length == 2 && "Bearer".equals(authorizationParts[0]);
    }
}
