package com.transparentprocure.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.lang.NonNull;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
        @NonNull HttpServletRequest request,
        @NonNull HttpServletResponse response,
        @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        final String contextPath = request.getContextPath(); // e.g. "/api"
        final String requestURI = request.getRequestURI(); // e.g. "/api/auth/login"
        final String path = requestURI.substring(contextPath.length()); // e.g. "/auth/login"

        // Only skip JWT validation for specific public endpoints.
        // /auth/me is intentionally NOT in this list — it must go through JWT validation.
        if (
            path.equals("/auth/login") ||
            path.equals("/auth/register") ||
            path.equals("/auth/logout") ||
            path.equals("/auth/refresh") ||
            path.equals("/health") ||
            path.equals("/utils/counties") ||
            path.equals("/utils/wards")
        ) {
            filterChain.doFilter(request, response);
            return;
        }

        final String requestTokenHeader = request.getHeader("Authorization");

        String username = null;
        String jwtToken = null;

        if (
            requestTokenHeader != null &&
            requestTokenHeader.startsWith("Bearer ")
        ) {
            jwtToken = requestTokenHeader.substring(7);
            try {
                username = jwtTokenUtil.extractUsername(jwtToken);
            } catch (Exception e) {
                logger.warn(
                    "Unable to get JWT Token or token is invalid: " +
                        e.getMessage()
                );
            }
        } else {
            logger.debug(
                "JWT Token does not begin with Bearer String for path: " + path
            );
        }

        if (
            username != null &&
            SecurityContextHolder.getContext().getAuthentication() == null
        ) {
            UserDetails userDetails =
                this.userDetailsService.loadUserByUsername(username);

            if (
                jwtTokenUtil.validateToken(jwtToken, userDetails.getUsername())
            ) {
                UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                    );
                authToken.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request)
                );
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}
