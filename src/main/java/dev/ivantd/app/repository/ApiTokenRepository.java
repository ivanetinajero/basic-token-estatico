package dev.ivantd.app.repository;

import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import dev.ivantd.app.model.ApiToken;

public interface ApiTokenRepository extends JpaRepository<ApiToken, Long> {
    
    // Buscar token activo
    Optional<ApiToken> findByTokenAndIsActiveTrue(String token);
    
    // Actualizar última vez usado
    @Modifying
    @Transactional
    @Query("UPDATE ApiToken a SET a.lastUsedAt = :lastUsed WHERE a.token = :token")
    void updateLastUsedAt(@Param("token") String token, @Param("lastUsed") LocalDateTime lastUsed);
    
}