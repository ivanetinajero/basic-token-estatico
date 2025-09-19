package dev.ivantd.app.service;

import java.time.LocalDateTime;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import dev.ivantd.app.model.ApiToken;
import dev.ivantd.app.repository.ApiTokenRepository;

@Service
public class TokenService {
    
    private static final Logger logger = LogManager.getLogger(TokenService.class);
    
    @Autowired
    private ApiTokenRepository tokenRepository;
    
    /**
     * Valida si un token existe y está activo
     */
    public boolean isValidToken(String token) {
        try {
            var apiToken = tokenRepository.findByTokenAndIsActiveTrue(token);
            
            if (apiToken.isPresent()) {
                logger.info("Valid token found: {}", apiToken.get().getDescription());               
                // Actualizar último uso
                tokenRepository.updateLastUsedAt(token, LocalDateTime.now());                
                return true;
            } else {
                logger.warn("Invalid or inactive token: {}", token);
                return false;
            }
            
        } catch (Exception e) {
            logger.error("Error validating token: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Crea un nuevo token en la base de datos
     */
    public ApiToken createToken(String token, String description) {
        var apiToken = new ApiToken(token, description);
        return tokenRepository.save(apiToken);
    }
    
    /**
     * Desactiva un token
     */
    public void deactivateToken(String token) {
        var apiToken = tokenRepository.findByTokenAndIsActiveTrue(token);
        if (apiToken.isPresent()) {
            apiToken.get().setIsActive(false);
            tokenRepository.save(apiToken.get());
            logger.info("Token deactivated: {}", token);
        }
    }
    
}