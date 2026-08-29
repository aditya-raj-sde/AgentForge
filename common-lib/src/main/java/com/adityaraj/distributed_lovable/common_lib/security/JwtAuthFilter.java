package com.adityaraj.distributed_lovable.common_lib.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JwtAuthFilter extends OncePerRequestFilter {
    // =====================================================================================================================
    AuthUtil authUtil;
    HandlerExceptionResolver handlerExceptionResolver;
    // =====================================================================================================================

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            log.info("incoming request: {} {}", request.getMethod(), request.getRequestURI());
            final String requestHeaderToken = request.getHeader("Authorization");
            log.info("Token: {}", requestHeaderToken);
            if (requestHeaderToken == null || !requestHeaderToken.startsWith("Bearer ")) {
                log.info("Invalid token");
                filterChain.doFilter(request, response);
                return;
            }
            String accessToken = requestHeaderToken.substring(7);
            log.info("Extracted Token: {}", accessToken);
            JwtUserPrincipal principal = authUtil.verifyAccessToken(accessToken);
            log.info("Principal: {}", principal);
            if (principal != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                log.info("Setting authentication for appUser: {}", principal.username());
                UsernamePasswordAuthenticationToken authenticationToken =
                        new UsernamePasswordAuthenticationToken(principal, accessToken, principal.authorities());
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            log.error("Error while processing request", e);
            handlerExceptionResolver.resolveException(request, response, null, e);
        }
    }

    // =====================================================================================================================
}

