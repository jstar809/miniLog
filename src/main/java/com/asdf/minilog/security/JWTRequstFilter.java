package com.asdf.minilog.security;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JWTRequstFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JWTRequstFilter.class);

    @Autowired private UserDetailsService userDetailsService;

    @Autowired private JwtUtill jwtUtill;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String requsetTokenHeader = request.getHeader("Authorization");
        String username = null;
        String jwt = null;

        if (requsetTokenHeader != null && requsetTokenHeader.startsWith("Bearer ")) {
            jwt = requsetTokenHeader.substring(7);

            try {
                username = jwtUtill.getUsernameFromToken(jwt);
            } catch (IllegalArgumentException e) {
                log.error("unable to get JWT", e);
            } catch (ExpiredJwtException e) {
                log.warn("jwt has expire", e);
            }
        } else {
            log.warn("jwt does not begin with Bearer");
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            if (jwtUtill.valiDateToken(jwt, userDetails)) {
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());

                SecurityContextHolder.getContext()
                        .setAuthentication(usernamePasswordAuthenticationToken);
            } else {
                log.warn("jwt is not valid");
            }
            filterChain.doFilter(request, response);
        }
    }
}
