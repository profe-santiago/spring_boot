# Scaffolding: Spring Boot + JPA + JWT + PostgreSQL
### Arquitectura Multicapa · DSD-2303

> **¿Cuándo usar este enfoque?**  
> Proyectos Java donde se necesita una API REST robusta con tipado estático estricto, inyección de dependencias nativa y un ecosistema maduro. Spring Boot es el framework backend más usado en entornos enterprise y el más cercano en filosofía a NestJS dentro del mundo JVM.

---

## Diferencia clave vs. los otros stacks

| | Spring Boot | NestJS | FastAPI | Express |
|---|---|---|---|---|
| Lenguaje | Java | TypeScript | Python | TypeScript |
| Estructura | Impuesta (anotaciones) | Impuesta (módulos) | Manual | Manual |
| ORM | Spring Data JPA + Hibernate | TypeORM | SQLAlchemy | Prisma |
| Migraciones | Flyway (`V1__*.sql`) | `migration:generate` | `alembic upgrade head` | `prisma migrate dev` |
| Validación | Bean Validation (`@NotBlank`) | `class-validator` | Pydantic | Zod |
| Documentación | SpringDoc OpenAPI (Swagger) | `@nestjs/swagger` | Swagger integrado | swagger-jsdoc |
| DI Container | Nativo (`@Autowired` / constructor) | Nativo (`@Injectable`) | `Depends()` | Manual |
| Servidor dev | `./gradlew bootRun` | `nest start --watch` | `uvicorn --reload` | `tsx watch` |

---

## Stack

| Componente | Versión recomendada |
|---|---|
| Java | 21 (LTS) |
| Spring Boot | 3.x |
| Gradle | 8.x (wrapper incluido) |
| spring-boot-starter-web | incluido en Spring Boot 3.x |
| spring-boot-starter-data-jpa | incluido en Spring Boot 3.x |
| spring-boot-starter-security | incluido en Spring Boot 3.x |
| spring-boot-starter-validation | incluido en Spring Boot 3.x |
| postgresql (driver) | incluido en Spring Boot 3.x |
| flyway-core | incluido en Spring Boot 3.x |
| flyway-database-postgresql | 10.x |
| jjwt-api | 0.12.x |
| jjwt-impl | 0.12.x |
| jjwt-jackson | 0.12.x |
| springdoc-openapi-starter-webmvc-ui | 2.x |

---

## Estructura de Carpetas

```
mi_proyecto/
├── src/
│   ├── main/
│   │   ├── java/com/example/{nombre-proyecto}/
│   │   │   ├── {NombreProyecto}Application.java  ← Punto de entrada (generado por Initializr)
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java         ← Configuración Spring Security + JWT   ⚠️ crear manualmente
│   │   │   │   └── OpenApiConfig.java          ← Configuración Swagger UI              ⚠️ crear manualmente
│   │   │   └── users/
│   │   │       ├── User.java                   ← Entidad JPA (esquema de BD)           ⚠️ crear manualmente
│   │   │       ├── UserController.java         ← Endpoints HTTP                        ⚠️ crear manualmente
│   │   │       ├── UserService.java            ← Lógica de negocio                     ⚠️ crear manualmente
│   │   │       ├── UserRepository.java         ← Acceso a datos (Spring Data JPA)      ⚠️ crear manualmente
│   │   │       └── dto/
│   │   │           ├── CreateUserRequest.java  ← Validación de entrada                 ⚠️ crear manualmente
│   │   │           └── UserResponse.java       ← Forma de la respuesta al cliente      ⚠️ crear manualmente
│   │   └── resources/
│   │       ├── application.properties          ← Configuración de la app (generado, reemplazar)
│   │       └── db/migration/
│   │           └── V1__create_users_table.sql  ← Primera migración Flyway              ⚠️ crear manualmente
│   └── test/
│       └── java/com/example/{nombre-proyecto}/
│           └── {NombreProyecto}ApplicationTests.java ← Test de contexto (generado)
├── .env                                        ← Variables de entorno (NO subir a Git)
├── .env.example
├── .gitignore
├── build.gradle
├── settings.gradle
└── gradlew / gradlew.bat                       ← Gradle wrapper (generado por Initializr)
```

> **¿Por qué no hay `UserServiceImpl.java`?**  
> El patrón clásico de Java enterprise separa la interfaz (`UserService`) de la implementación (`UserServiceImpl`). Para el scaffolding usamos la clase directamente anotada con `@Service` — suficiente para proyectos de un solo proveedor de implementación y más claro para el aprendizaje.

---

## Arquitectura Multicapa

| Capa | Archivo | Responsabilidad |
|------|---------|-----------------|
| Controller | `UserController.java` | Endpoints HTTP, recibe y responde requests |
| DTO | `CreateUserRequest.java`, `UserResponse.java` | Valida entradas y define forma de salidas |
| Servicio | `UserService.java` | Lógica de negocio |
| Repositorio | `UserRepository.java` | Acceso a datos, abstrae JPA |
| Entidad | `User.java` | Esquema de BD (JPA / Hibernate) |

---

## Paso a Paso

### 1. Generar el proyecto con Spring Initializr

Ir a **https://start.spring.io** y configurar:

| Campo | Valor |
|---|---|
| Project | **Gradle - Groovy** |
| Language | **Java** |
| Spring Boot | **3.x** (la más reciente estable) |
| Group | `com.ejemplo` |
| Artifact | `mi-proyecto` |
| Packaging | **Jar** |
| Java | **21** |

**Dependencias a agregar (buscar por nombre):**
- Spring Web
- Spring Data JPA
- Spring Security
- Validation
- PostgreSQL Driver
- Flyway Migration

Hacer clic en **Generate** → descomprimir el ZIP → abrir la carpeta en IntelliJ IDEA.

> IntelliJ detecta automáticamente que es un proyecto Gradle y descarga las dependencias al abrir.

### 2. Reemplazar `build.gradle`

Spring Initializr genera un `build.gradle` base. Reemplazar el contenido completo con:

```groovy
plugins {
    id 'java'
    id 'org.springframework.boot' version '3.5.0'
    id 'io.spring.dependency-management' version '1.1.7'
}

group = 'com.example'
version = '0.0.1-SNAPSHOT'

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

repositories {
    mavenCentral()
}

dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    implementation 'org.springframework.boot:spring-boot-starter-security'
    implementation 'org.springframework.boot:spring-boot-starter-validation'
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.flywaydb:flyway-core'
    implementation 'org.flywaydb:flyway-database-postgresql'
    runtimeOnly 'org.postgresql:postgresql'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
    testImplementation 'org.springframework.security:spring-security-test'
    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'

    // JWT
    implementation 'io.jsonwebtoken:jjwt-api:0.12.6'
    runtimeOnly    'io.jsonwebtoken:jjwt-impl:0.12.6'
    runtimeOnly    'io.jsonwebtoken:jjwt-jackson:0.12.6'

    // Swagger UI
    implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.8'
}

tasks.named('test') {
    useJUnitPlatform()
}
```

> **¿Por qué `sourceCompatibility` en lugar del bloque `toolchain`?**  
> El bloque `toolchain` intenta descargar automáticamente la versión de Java especificada, lo que requiere configuración adicional en `settings.gradle`. `sourceCompatibility` es más directo: le dice a Gradle "compila con sintaxis de Java 21" usando el Java que ya está instalado en el sistema, sin intentar descargar nada.

Después de guardar, hacer clic en el ícono de Gradle (elefante) en IntelliJ para sincronizar las dependencias.

### 3. Crear la estructura de carpetas y archivos

#### 3a. Activar vista expandida de paquetes en IntelliJ

Por defecto IntelliJ colapsa paquetes vacíos en una sola línea (`users.dto` en lugar de mostrar `users` y `dto` por separado), lo que dificulta navegar el árbol. Desactivarlo antes de crear los paquetes:

En el panel **Project**, buscar el ícono **`...`** (tres puntitos) en la barra superior del panel → desmarcar **Compact Middle Packages**.

A partir de ahora el árbol muestra cada paquete en su propia línea.

#### 3b. Crear los paquetes

Hacer clic derecho sobre **`com.example.backend`** → New → Package. Escribir **solo el nombre del paquete nuevo** (no la ruta completa):

| Clic derecho sobre | Escribir |
|---|---|
| `com.example.backend` | `config` |
| `com.example.backend` | `users` |
| `users` | `dto` |

> ⚠️ Para crear `dto`, hacer clic derecho sobre el paquete `users` recién creado, no sobre `com.example.backend`. Si se escribe `users.dto` desde el paquete raíz, IntelliJ los colapsa visualmente aunque la estructura en disco sea correcta.

El árbol debe quedar así:
```
com.example.backend
├── config
└── users
    └── dto
```

#### 3c. Crear las clases Java

Hacer clic derecho sobre cada paquete → New → Java Class → escribir el nombre exacto:

| Paquete | Clases a crear |
|---|---|
| `config` | `SecurityConfig`, `OpenApiConfig` |
| `users` | `User`, `UserController`, `UserService`, `UserRepository` |
| `users.dto` | `CreateUserRequest`, `UserResponse` |

#### 3d. Crear carpeta de migraciones y archivos de entorno

La carpeta `db/migration` puede que ya exista si se seleccionó Flyway en Initializr. Si no existe:

```
Clic derecho sobre resources → New → Directory → db/migration
```

Crear los archivos de entorno en la **raíz del proyecto** (junto a `build.gradle`):

```
Clic derecho sobre la carpeta raíz del proyecto → New → File → .env
Clic derecho sobre la carpeta raíz del proyecto → New → File → .env.example
```

> El `.gitignore` ya fue generado por Initializr — solo hay que agregar `.env` si no está incluido.

---

## Archivos de Configuración

### `.env`
```ini
DB_NAME=springboot_db
DB_USER=testuser
DB_PASSWORD=testuser
DB_HOST=localhost
DB_PORT=5432
JWT_SECRET=MySecretKeyForSpringBootAppThatIsAtLeast256BitsLong
JWT_EXPIRATION_MS=1800000
APP_NAME=My Spring Boot App
APP_DESCRIPTION=A simple Spring Boot app
APP_VERSION=1.0.0
SERVER_PORT=8080
```

> ⚠️ La contraseña **no debe contener caracteres especiales** (acentos, ñ, símbolos). Usa solo letras, números, guiones y guiones bajos.  
> ⚠️ `JWT_SECRET` debe tener **al menos 32 caracteres** (256 bits) para el algoritmo HS256 que usa JJWT 0.12.x. Una clave más corta lanzará error al arrancar.

### `.env.example`
```ini
DB_NAME=
DB_USER=
DB_PASSWORD=
DB_HOST=
DB_PORT=
JWT_SECRET=
JWT_EXPIRATION_MS=
APP_NAME=
APP_DESCRIPTION=
APP_VERSION=
SERVER_PORT=
```

### `.gitignore`
```
.gradle/
build/
.env
*.class
*.jar
!gradle-wrapper.jar
.DS_Store
.idea/
```

### `src/main/resources/application.properties`

Reemplazar el contenido generado con:

```properties
# Servidor
server.port=${SERVER_PORT}

# PostgreSQL
spring.datasource.url=jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA / Hibernate
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false

# Flyway
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration

# SpringDoc / Swagger
springdoc.api-docs.path=/api/schema
springdoc.swagger-ui.path=/api/docs
springdoc.swagger-ui.operationsSorter=method

# App info (para OpenApiConfig)
app.name=${APP_NAME}
app.description=${APP_DESCRIPTION}
app.version=${APP_VERSION}

# JWT
app.jwt.secret=${JWT_SECRET}
app.jwt.expiration-ms=${JWT_EXPIRATION_MS}
```

> **`ddl-auto=validate`** — Hibernate verifica que el esquema de la BD coincida con las entidades, pero nunca lo modifica. Las migraciones las maneja Flyway. En los demás stacks el equivalente es `synchronize: false` en NestJS o `alembic upgrade head` en FastAPI.

### Cargar el `.env` en Spring Boot

Spring Boot no carga `.env` automáticamente. Hay dos opciones:

**Opción A — Variable de entorno del sistema operativo (recomendada para producción):**
```bash
export $(cat .env | xargs) && ./gradlew bootRun
```

**Opción B — Agregar la dependencia `dotenv-java` (recomendada para desarrollo):**

En `build.gradle`:
```groovy
implementation 'io.github.cdimascio:dotenv-java:3.0.2'
```

Y al inicio de `MiProyectoApplication.java`:
```java
import io.github.cdimascio.dotenv.Dotenv;

@SpringBootApplication
public class MiProyectoApplication {
    public static void main(String[] args) {
        // Carga el .env antes de que Spring lea application.properties
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        dotenv.entries().forEach(e -> System.setProperty(e.getKey(), e.getValue()));

        SpringApplication.run(MiProyectoApplication.class, args);
    }
}
```

> **¿Por qué `System.setProperty` en lugar de cargar automáticamente?**  
> Spring lee `application.properties` durante el arranque del contexto. `dotenv-java` necesita poblar las variables del sistema *antes* de ese momento — por eso se llama explícitamente en `main()`, antes de `SpringApplication.run()`.

---

## Migración Flyway

### `src/main/resources/db/migration/V1__create_users_table.sql`

```sql
CREATE TABLE users (
    id         BIGSERIAL    PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(255) NOT NULL UNIQUE,
    is_active  BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW()
);
```

> **Convención de nombres Flyway:** `V{versión}__{descripción}.sql`  
> - `V1__` → versión 1  
> - El doble guion bajo `__` es obligatorio  
> - Flyway ejecuta los archivos en orden ascendente de versión y nunca vuelve a ejecutar uno ya aplicado

---

## Esqueleto de Capas — Arquitectura Multicapa

### `User.java` — Entidad JPA
```java
package com.ejemplo.miproyecto.users;

// Entidad JPA: define el esquema de la tabla 'users' en PostgreSQL.
// Los decoradores @Entity, @Column, etc. son leídos por Hibernate en runtime.

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(length = 255, nullable = false, unique = true)
    private String email;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Constructores
    public User() {}

    public User(String name, String email) {
        this.name  = name;
        this.email = email;
    }

    // Getters y setters
    public Long getId()                    { return id; }
    public String getName()                { return name; }
    public void setName(String name)       { this.name = name; }
    public String getEmail()               { return email; }
    public void setEmail(String email)     { this.email = email; }
    public boolean isActive()              { return isActive; }
    public void setActive(boolean active)  { isActive = active; }
    public LocalDateTime getCreatedAt()    { return createdAt; }
}
```

> **¿Por qué no usar Lombok (`@Data`, `@Getter`)?**  
> Lombok genera getters, setters y constructores en tiempo de compilación. Es muy común en proyectos Spring Boot reales. Para el scaffolding se omite para que los estudiantes vean exactamente qué genera Java — una vez comprendido el patrón, pueden adoptarlo.

### `dto/CreateUserRequest.java`
```java
package com.ejemplo.miproyecto.users.dto;

// DTO de entrada: valida el body del request al crear un usuario.
// Bean Validation actúa cuando el controller usa @Valid.

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateUserRequest {

    @NotBlank(message = "El nombre es requerido")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    private String name;

    @NotBlank(message = "El email es requerido")
    @Email(message = "Formato de email inválido")
    private String email;

    public CreateUserRequest() {}

    public String getName()        { return name; }
    public void setName(String n)  { this.name = n; }
    public String getEmail()       { return email; }
    public void setEmail(String e) { this.email = e; }
}
```

### `dto/UserResponse.java`
```java
package com.ejemplo.miproyecto.users.dto;

// DTO de salida: define la forma del objeto devuelto al cliente.
// Evita exponer campos internos (contraseñas, tokens, etc.)

import java.time.LocalDateTime;

public class UserResponse {
    private Long          id;
    private String        name;
    private String        email;
    private boolean       isActive;
    private LocalDateTime createdAt;

    // Constructor de mapeo desde entidad
    public UserResponse(Long id, String name, String email,
                        boolean isActive, LocalDateTime createdAt) {
        this.id        = id;
        this.name      = name;
        this.email     = email;
        this.isActive  = isActive;
        this.createdAt = createdAt;
    }

    public Long getId()                { return id; }
    public String getName()            { return name; }
    public String getEmail()           { return email; }
    public boolean isActive()          { return isActive; }
    public LocalDateTime getCreatedAt(){ return createdAt; }
}
```

### `UserRepository.java`
```java
package com.ejemplo.miproyecto.users;

// Repositorio: Spring Data JPA genera la implementación automáticamente.
// Solo se declaran los métodos necesarios — Spring los implementa en runtime.

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
```

> **¿Por qué es una `interface` y no una clase?**  
> Spring Data JPA genera la implementación en runtime a partir de la convención de nombres. `findByEmail` → `SELECT * FROM users WHERE email = ?`. No hay código SQL ni ORM manual — el framework lo infiere del nombre del método.

### `UserService.java`
```java
package com.ejemplo.miproyecto.users;

// Servicio: lógica de negocio del dominio User.
// @Service lo registra en el contenedor de Spring para inyección.
// Solo conoce el repositorio — nunca toca JPA directamente.

import com.ejemplo.miproyecto.users.dto.CreateUserRequest;
import com.ejemplo.miproyecto.users.dto.UserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    // Inyección por constructor — práctica recomendada en Spring Boot 3.x
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private UserResponse toDto(User user) {
        return new UserResponse(
            user.getId(), user.getName(), user.getEmail(),
            user.isActive(), user.getCreatedAt()
        );
    }

    public List<UserResponse> getAll() {
        return userRepository.findAll()
                             .stream()
                             .map(this::toDto)
                             .toList();
    }

    public UserResponse getById(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        return toDto(user);
    }

    public UserResponse create(CreateUserRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "El email ya está registrado");
        }
        User user = new User(req.getName(), req.getEmail());
        return toDto(userRepository.save(user));
    }

    public UserResponse deactivate(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        user.setActive(false);
        return toDto(userRepository.save(user));
    }
}
```

### `UserController.java`
```java
package com.ejemplo.miproyecto.users;

// Controller: endpoints HTTP del dominio User.
// Solo recibe requests y delega al servicio — sin lógica de negocio aquí.
// @RestController = @Controller + @ResponseBody en cada método.

import com.ejemplo.miproyecto.users.dto.CreateUserRequest;
import com.ejemplo.miproyecto.users.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los usuarios")
    public List<UserResponse> getAll() {
        return userService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario por ID")
    public UserResponse getById(@PathVariable Long id) {
        return userService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un nuevo usuario")
    public UserResponse create(@Valid @RequestBody CreateUserRequest req) {
        return userService.create(req);
    }

    @PostMapping("/{id}/deactivate")
    @Operation(summary = "Desactivar un usuario")
    public UserResponse deactivate(@PathVariable Long id) {
        return userService.deactivate(id);
    }
}
```

> **`@Valid`** activa Bean Validation en el `CreateUserRequest`. Si alguna restricción falla (`@NotBlank`, `@Email`), Spring devuelve automáticamente un `400 Bad Request` antes de llegar al servicio — equivalente al `ValidationPipe` global de NestJS.

### `config/OpenApiConfig.java`
```java
package com.ejemplo.miproyecto.config;

// Configura Swagger UI: título, descripción, versión y esquema de seguridad JWT.

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Value("${app.name}")        private String appName;
    @Value("${app.description}") private String appDescription;
    @Value("${app.version}")     private String appVersion;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title(appName)
                .description(appDescription)
                .version(appVersion))
            .components(new Components()
                .addSecuritySchemes("bearerAuth",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }
}
```

### `config/SecurityConfig.java`
```java
package com.ejemplo.miproyecto.config;

// Configuración de Spring Security.
// Para el scaffolding: desactiva CSRF (API REST stateless) y deja todos
// los endpoints públicos. En la siguiente fase se agrega el filtro JWT.

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())               // API REST stateless — no necesita CSRF
            .sessionManagement(sm -> sm
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll());              // ← Abrir todo durante el scaffolding

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("*"));
        config.setAllowedMethods(List.of("*"));
        config.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
```

---

## Verificación Final

```bash
./gradlew bootRun
```

- `http://localhost:8080/api/docs` → Swagger UI carga correctamente ✅
- `http://localhost:8080/api/v1/users` → `[]` (lista vacía) ✅

> ⚠️ Asegúrate de que la base de datos exista antes de arrancar:
> ```sql
> CREATE DATABASE springboot_db;
> ```
> Flyway ejecuta las migraciones automáticamente al arrancar la app — no hay comando separado.

---

## Endpoints disponibles tras el scaffolding

| Método | URL | Acción | Auth |
|--------|-----|--------|------|
| GET | `/api/v1/users` | Listar usuarios | JWT |
| POST | `/api/v1/users` | Crear usuario | JWT |
| GET | `/api/v1/users/{id}` | Ver usuario | JWT |
| POST | `/api/v1/users/{id}/deactivate` | Desactivar usuario | JWT |
| GET | `/api/schema` | Esquema OpenAPI (JSON) | No |
| GET | `/api/docs` | Swagger UI interactivo | No |

> Cuando el proyecto crezca y necesite una `v2`, basta con agregar un nuevo `@RequestMapping("/api/v2/users")` en un controlador nuevo sin romper los clientes que usan `v1`.

---

## Errores frecuentes y soluciones

| Error | Causa | Solución |
|-------|-------|----------|
| `Could not resolve placeholder '${DB_NAME}'` | Variable no cargada desde `.env` | Verificar que `dotenv-java` está instalado y se llama antes de `SpringApplication.run()` |
| `Connection refused` al arrancar | BD no creada o PostgreSQL no corre | Crear la BD con `CREATE DATABASE springboot_db;` e iniciar PostgreSQL |
| `Flyway: found more than one migration` | Archivo de migración duplicado | Verificar que no hay dos archivos con el mismo número de versión en `db/migration/` |
| `Schema-validation: missing table [users]` | Flyway no ejecutó la migración | Verificar que `spring.flyway.enabled=true` y que el archivo SQL existe en `db/migration/` |
| `JwtException: JWT strings must contain exactly 2 period characters` | Token malformado en el header | Enviar `Authorization: Bearer <token>` — verificar que no falta el prefijo `Bearer ` |
| `Weak key: the signing key's size is 256 bits` o similar | `JWT_SECRET` demasiado corto | Usar una clave de al menos 32 caracteres ASCII en `.env` |
| `No qualifying bean of type 'UserRepository'` | Spring no encuentra el bean | Verificar que `UserRepository` extiende `JpaRepository` y está en el paquete escaneado |
| `HttpMessageNotReadableException` | Body del request no es JSON válido | Verificar `Content-Type: application/json` en el request |
| `MethodArgumentNotValidException` | Bean Validation falló (`@NotBlank`, `@Email`) | Spring devuelve 400 automáticamente — revisar el cuerpo del request |

---

*DSD-2303 · Desarrollo de Servicios Web · Instituto Tecnológico de Oaxaca*
