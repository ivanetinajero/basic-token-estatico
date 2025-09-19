# 🔐 Basic Token Estático - Spring Security Filter Demo

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.0--M3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.4+-blue.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> **Proyecto educativo para entender el funcionamiento de filtros personalizados en Spring Security usando `OncePerRequestFilter`**

## 🎯 Objetivo del Proyecto

Este proyecto demuestra cómo implementar **autenticación personalizada basada en tokens** usando Spring Security de forma manual, sin librerías externas como JWT. Es ideal para:

- 📚 **Aprender** cómo funcionan los filtros de seguridad por dentro
- 🔧 **Entender** el ciclo de vida de `OncePerRequestFilter`
- 🗄️ **Integrar** autenticación con base de datos MySQL
- 🏗️ **Implementar** buenas prácticas de Spring Boot

## 🏗️ Arquitectura del Sistema

### **Flujo de Autenticación:**
```
Request → ApiKeyAuthFilterDb → TokenService → MySQL → SecurityContext → Controller
```

### **Componentes Principales:**

| Componente | Responsabilidad |
|------------|----------------|
| **`ApiKeyAuthFilterDb`** | Intercepta requests y valida tokens |
| **`TokenService`** | Lógica de validación contra BD |
| **`ApiToken`** | Entity JPA para tokens |
| **`SecurityConfig`** | Configuración de Spring Security |
| **`ProductosController`** | API REST protegida |

## 🛠️ Tecnologías Utilizadas

- **Spring Boot 4.0.0-M3** - Framework principal
- **Spring Security** - Manejo de autenticación
- **Spring Data JPA** - Persistencia de datos
- **MySQL 8.4+** - Base de datos
- **Jakarta Validation** - Validación de datos
- **Maven** - Gestión de dependencias
- **Java 21** - Lenguaje de programación

## 📁 Estructura del Proyecto

```
src/main/java/dev/ivantd/app/
├── 🔐 security/
│   ├── ApiKeyAuthFilterDb.java      # Filtro personalizado principal
│   ├── ApiKeyAuthFilter.java        # Filtro con token estático
│   └── SecurityConfig.java          # Configuración de seguridad
├── 🗄️ model/
│   ├── ApiToken.java                # Entity para tokens
│   └── Producto.java                # Entity para productos
├── 📊 repository/
│   ├── ApiTokenRepository.java      # Repository para tokens
│   └── IProductosRepository.java    # Repository para productos
├── 🛠️ service/
│   ├── TokenService.java            # Lógica de validación
│   ├── IProductosService.java       # Interface de productos
│   └── ProductosServiceImpl.java    # Implementación de productos
├── 🎮 controller/
│   ├── ProductosController.java     # API REST completa
│   └── GlobalExceptionHandler.java  # Manejo global de errores
└── BasicTokenEstaticoApplication.java
```

## 🚀 Instalación y Configuración

### **1. Prerrequisitos**
```bash
- Java 21+
- Maven 3.8+
- MySQL 8.4+
```

### **2. Clonar el Repositorio**
```bash
git clone https://github.com/tu-usuario/basic-token-estatico.git
cd basic-token-estatico
```

### **3. Configurar Base de Datos**

**Crear base de datos:**
```sql
CREATE DATABASE test;
USE test;

-- La tabla se crea automáticamente con Hibernate
-- Pero puedes crearla manualmente:
CREATE TABLE ApiTokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(500),
    isActive BOOLEAN DEFAULT TRUE,
    createdAt DATETIME DEFAULT CURRENT_TIMESTAMP,
    lastUsedAt DATETIME,
    INDEX idx_token_active (token, isActive)
);

-- Insertar token de ejemplo
INSERT INTO ApiTokens (token, description) 
VALUES ('MI_TOKEN_SECRETO_SUPERLARGO', 'Token de desarrollo');
```

### **4. Configurar Application Properties**

Editar `src/main/resources/application.properties`:
```properties
# Configuración de la base de datos
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/test?useSSL=false&serverTimezone=America/Mexico_City&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=tu_password

# Token de API (también puede venir de BD)
app.security.api-token=MI_TOKEN_SECRETO_SUPERLARGO
```

### **5. Ejecutar la Aplicación**
```bash
mvn spring-boot:run
```

La aplicación estará disponible en: `http://localhost:8080`

## 🧪 Cómo Probar la API

### **Endpoints Disponibles:**

| Método | Endpoint | Descripción | Autenticación |
|--------|----------|-------------|---------------|
| `GET` | `/api/productos` | Listar productos | ✅ Requerida |
| `GET` | `/api/productos/{id}` | Obtener producto | ✅ Requerida |
| `POST` | `/api/productos` | Crear producto | ✅ Requerida |
| `PUT` | `/api/productos/{id}` | Actualizar producto | ✅ Requerida |
| `DELETE` | `/api/productos/{id}` | Eliminar producto | ✅ Requerida |
| `GET` | `/actuator/health` | Health check | ❌ Público |

### **Ejemplos de Uso:**

**✅ Request Autorizado:**
```bash
curl -H "Authorization: Bearer MI_TOKEN_SECRETO_SUPERLARGO" \
     http://localhost:8080/api/productos
```

**❌ Request No Autorizado:**
```bash
curl http://localhost:8080/api/productos
# Respuesta: 401 Unauthorized
```

**📝 Crear Producto:**
```bash
curl -X POST \
  -H "Authorization: Bearer MI_TOKEN_SECRETO_SUPERLARGO" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Laptop Gaming",
    "descripcion": "Laptop para gaming de alta gama",
    "precio": 1500.99,
    "detalle": "16GB RAM, RTX 4060",
    "stock": 10
  }' \
  http://localhost:8080/api/productos
```

## 🔍 Funcionamiento del Filtro

### **Ciclo de Vida del Filtro:**

1. **Request llega** → Spring Security intercepta
2. **`doFilterInternal()`** se ejecuta
3. **Extrae header** `Authorization: Bearer TOKEN`
4. **Valida token** con `TokenService.isValidToken()`
5. **Consulta BD** para verificar token activo
6. **Si es válido**: Crea `Authentication` en `SecurityContext`
7. **Si es inválido**: Responde `401 Unauthorized` y **BLOQUEA**
8. **Continúa** con la cadena de filtros hacia el Controller

### **Código Clave del Filtro:**

```java
@Component
public class ApiKeyAuthFilterDb extends OncePerRequestFilter {
    
    @Autowired
    private TokenService tokenService;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {
        
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            
            if (tokenService.isValidToken(token)) {
                // ✅ Token válido - Crear autenticación
                var authentication = new UsernamePasswordAuthenticationToken(
                    "api-client", null, List.of(new SimpleGrantedAuthority("ROLE_USER")));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else {
                // ❌ Token inválido - Bloquear request
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        } else {
            // ❌ Sin header - Bloquear request
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        filterChain.doFilter(request, response);
    }
}
```

## 🎓 Conceptos Aprendidos

### **1. OncePerRequestFilter vs Filter**
- **`OncePerRequestFilter`**: Se ejecuta **una sola vez** por request
- **`Filter`**: Puede ejecutarse múltiples veces
- **Thread-safe**: Cada request tiene su propio contexto

### **2. Spring Security Integration**
- **Orden de filtros**: Tu filtro se ejecuta ANTES que otros
- **SecurityContext**: Almacena información de autenticación
- **FilterChain**: Cadena de responsabilidad de filtros

### **3. Inyección de Dependencias**
- **`@Component`**: Spring gestiona el ciclo de vida del filtro
- **`@Autowired`**: Inyección automática de servicios
- **`@Value`**: Inyección de configuración desde properties

### **4. Autenticación vs Autorización**
- **Autenticación**: ¿Quién eres? (Token válido)
- **Autorización**: ¿Qué puedes hacer? (Roles/Permisos)

## 📊 Gestión de Tokens

### **Tokens Dinámicos desde Base de Datos:**

**Ventajas:**
- ✅ **Cambios en tiempo real** sin reiniciar app
- ✅ **Múltiples tokens** simultáneos
- ✅ **Revocación inmediata** eliminando de BD
- ✅ **Auditoria** con timestamps de uso
- ✅ **Escalabilidad** para múltiples usuarios

**Operaciones:**

```sql
-- Ver todos los tokens
SELECT * FROM ApiTokens WHERE isActive = TRUE;

-- Crear nuevo token
INSERT INTO ApiTokens (token, description) 
VALUES ('NUEVO_TOKEN_123', 'Token para aplicación móvil');

-- Desactivar token
UPDATE ApiTokens SET isActive = FALSE WHERE token = 'TOKEN_VIEJO';

-- Ver estadísticas de uso
SELECT token, description, lastUsedAt 
FROM ApiTokens 
ORDER BY lastUsedAt DESC;
```

## 🛡️ Consideraciones de Seguridad

### **Buenas Prácticas Implementadas:**
- ✅ **Headers seguros** en responses
- ✅ **Logging detallado** para auditoria
- ✅ **Tokens en BD** para control granular
- ✅ **Validación robusta** de headers

### **Para Producción Considerar:**
- 🔄 **Rotación de tokens** periódica
- ⏰ **Expiración de tokens** con timestamps
- 🔐 **Hashing de tokens** en BD
- 🌐 **HTTPS obligatorio**
- 📊 **Rate limiting** para evitar ataques

## 🔧 Desarrollo y Testing

### **Compilar:**
```bash
mvn clean compile
```

### **Ejecutar Tests:**
```bash
mvn test
```

### **Ejecutar con Profile:**
```bash
mvn spring-boot:run -Dspring.profiles.active=dev
```

### **Logs de Debug:**
```properties
logging.level.dev.ivantd.app=DEBUG
logging.level.org.springframework.security=DEBUG
```

## 🤝 Contribuciones

Este es un proyecto educativo, pero las mejoras son bienvenidas:

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/nueva-funcionalidad`)
3. Commit tus cambios (`git commit -m 'Agregar nueva funcionalidad'`)
4. Push a la rama (`git push origin feature/nueva-funcionalidad`)
5. Abre un Pull Request

## 📚 Recursos Adicionales

- [Spring Security Documentation](https://docs.spring.io/spring-security/reference/)
- [OncePerRequestFilter Javadoc](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/filter/OncePerRequestFilter.html)
- [Spring Boot Security Auto-configuration](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/#web.security)

## 📝 Licencia

Este proyecto está bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para detalles.

## 👨‍💻 Autor

**Ivan Tinajero** - *Proyecto educativo para demostrar filtros de Spring Security*

---

⭐ **¡Si este proyecto te ayudó a entender Spring Security, dale una estrella!** ⭐