package dev.ivantd.app.security;

import java.io.IOException;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

//@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    private static final Logger logger = LogManager.getLogger(ApiKeyAuthFilter.class);

    @Value("${app.security.api-token}")
    private String expectedToken;

    public ApiKeyAuthFilter() {
        logger.info("ApiKeyAuthFilter created by Spring");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        logger.info("Authorization Header: {}", authHeader);
        logger.debug("Expected token: {}", expectedToken);

        if (authHeader != null && authHeader.equals("Bearer " + expectedToken)) {
            logger.info("Authorized request to {}", request.getRequestURI());
            // Creamos una autenticación "ficticia" válida
            var authentication = new UsernamePasswordAuthenticationToken("api-client", null, List.of(new SimpleGrantedAuthority("ROLE_USER")));
            SecurityContextHolder.getContext().setAuthentication(authentication);            
        } else {
            logger.warn("Unauthorized request to {}", request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return; // 🚨 Bloquea la request
        }

        filterChain.doFilter(request, response);
    }

}
