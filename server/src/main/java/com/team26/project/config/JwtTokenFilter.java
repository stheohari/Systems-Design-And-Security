package com.team26.project.config;

import com.team26.project.service.CustomUserDetailsService;
import com.team26.project.service.TokenService;
import com.team26.project.stores.TokenRefreshStore;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtTokenFilter extends OncePerRequestFilter {
    private final TokenService tokenService;
    private final CustomUserDetailsService userDetailsService;
    private final TokenRefreshStore tokenRefreshStore;

    public JwtTokenFilter(TokenService tokenService, CustomUserDetailsService userDetailsService, TokenRefreshStore tokenRefreshStore) {
        this.tokenService = tokenService;
        this.userDetailsService = userDetailsService;
        this.tokenRefreshStore = tokenRefreshStore;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String email;

        if (authHeader == null || !authHeader.startsWith("Bearer ") || request.getRequestURI().equals("/api/login")) {
            filterChain.doFilter(request, response);
            return;
        }

        jwt = authHeader.substring(7);

        try {
            email = tokenService.extractEmail(jwt);

            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                if (tokenRefreshStore.isUserForRefresh(email)) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("Roles updated. Please log in again.");
                    return;
                }


                UserDetails userDetails = this.userDetailsService.loadUserByUsername(email);

                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );


                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Invalid or expired token.");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
