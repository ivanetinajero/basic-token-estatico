package dev.ivantd.app.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ApiTokens")
public class ApiToken {

   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

   @Column(name = "token", unique = true, nullable = false, length = 255)
   private String token;

   @Column(name = "description")
   private String description;

   @Column(name = "isActive")
   private Boolean isActive = true;

   @Column(name = "createdAt")
   private LocalDateTime createdAt;

   @Column(name = "lastUsedAt")
   private LocalDateTime lastUsedAt;

   // Constructor por defecto
   public ApiToken() {
      this.createdAt = LocalDateTime.now();
   }

   // Constructor con token
   public ApiToken(String token, String description) {
      this();
      this.token = token;
      this.description = description;
   }

   // Getters y Setters
   public Long getId() {
      return id;
   }

   public void setId(Long id) {
      this.id = id;
   }

   public String getToken() {
      return token;
   }

   public void setToken(String token) {
      this.token = token;
   }

   public String getDescription() {
      return description;
   }

   public void setDescription(String description) {
      this.description = description;
   }

   public Boolean getIsActive() {
      return isActive;
   }

   public void setIsActive(Boolean isActive) {
      this.isActive = isActive;
   }

   public LocalDateTime getCreatedAt() {
      return createdAt;
   }

   public void setCreatedAt(LocalDateTime createdAt) {
      this.createdAt = createdAt;
   }

   public LocalDateTime getLastUsedAt() {
      return lastUsedAt;
   }

   public void setLastUsedAt(LocalDateTime lastUsedAt) {
      this.lastUsedAt = lastUsedAt;
   }

}