package dev.ivantd.app.security;

import java.io.IOException;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import dev.ivantd.app.service.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class ApiKeyAuthFilterDb extends OncePerRequestFilter {

    private static final Logger logger = LogManager.getLogger(ApiKeyAuthFilter.class);

    @Autowired
    private TokenService tokenService;

    public ApiKeyAuthFilterDb() {
        logger.info("ApiKeyAuthFilter created by Spring");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        logger.info("Authorization Header: {}", authHeader);

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); // Quitar "Bearer "
            
            if (tokenService.isValidToken(token)) {
                logger.info("Authorized request to {}", request.getRequestURI());                
                // Creamos una autenticación válida
                var authentication = new UsernamePasswordAuthenticationToken("api-client", null, List.of(new SimpleGrantedAuthority("ROLE_USER"), new SimpleGrantedAuthority("ROLE_ADMIN")));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else {
                logger.warn("Unauthorized request to {} - Invalid token", request.getRequestURI());                
                response.getWriter().write("{\"error\":\"Invalid or inactive token\"}");
                response.setContentType("application/json");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        } else {
            logger.warn("Unauthorized request to {} - Missing Authorization header", request.getRequestURI());            
            response.getWriter().write("{\"error\":\"Missing Authorization header\"}");
            response.setContentType("application/json");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        filterChain.doFilter(request, response);
    }

}