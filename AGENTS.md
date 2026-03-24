# Plantilla E-commerce Java - Guía de Implementación

Este documento describe los pasos realizados para mejorar y documentar el proyecto e-commerce Java. Sirve como referencia para agentes de IA y desarrolladores que trabajen con este proyecto.

## Tabla de Contenidos

1. [Estructura del Proyecto](#estructura-del-proyecto)
2. [Mejoras Implementadas](#mejoras-implementadas)
3. [Seguridad JWT](#seguridad-jwt)
4. [MapStruct](#mapstruct)
5. [Actuator](#actuator)
6. [Configuración](#configuración)
7. [Cómo Usar Esta Plantilla](#cómo-usar-esta-plantilla)
8. [Endpoints Disponibles](#endpoints-disponibles)
9. [Formato de Respuesta](#formato-de-respuesta)
10. [Testing](#testing)
11. [CI/CD con GitHub Actions](#cicd-con-github-actions)

---

## Estructura del Proyecto

```
src/main/java/com/ecommerce/
├── EcommerceTemplateApplication.java       # Clase principal
├── config/                                # Configuración
│   ├── ActuatorConfig.java
│   ├── CorsConfig.java
│   └── OpenApiConfig.java
├── constants/                             # Constantes
│   └── ApiConstants.java
├── controllers/                           # Controladores REST
│   ├── AuthController.java
│   ├── ClienteController.java
│   ├── MangaController.java
│   ├── PedidoController.java
│   └── CategoriaController.java
├── dto/                                   # Data Transfer Objects
│   ├── request/
│   │   ├── AsignacionCategoriaMangaDTO.java
│   │   ├── CompraClienteDTO.java
│   │   ├── ItemPedidoDTO.java
│   │   ├── LoginRequestDTO.java
│   │   ├── PedidoRequestDTO.java
│   │   └── RegisterRequestDTO.java
│   └── response/
│       ├── ApiErrorResponse.java
│       ├── ApiResponse.java
│       ├── AuthResponseDTO.java
│       ├── ClienteResponseDTO.java
│       ├── MangaResponseDTO.java
│       ├── PageResponse.java
│       ├── PedidoResponseDTO.java
│       └── CategoriaResponseDTO.java
├── exceptions/                            # Manejo de excepciones
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
├── mapper/                                # Mapeadores MapStruct
│   ├── ClienteMapper.java
│   ├── MangaMapper.java
│   ├── PedidoMapper.java
│   └── CategoriaMapper.java
├── models/                                # Entidades JPA
│   ├── Categoria.java
│   ├── Cliente.java
│   ├── ItemPedido.java
│   ├── Manga.java
│   ├── Pedido.java
│   └── User.java
├── repositories/                           # Acceso a datos
│   ├── CategoriaRepository.java
│   ├── ClienteRepository.java
│   ├── ItemPedidoRepository.java
│   ├── MangaRepository.java
│   ├── PedidoRepository.java
│   └── UserRepository.java
├── security/                               # Seguridad
│   ├── AuthenticationService.java
│   ├── CustomUserDetailsService.java
│   ├── config/
│   │   └── SecurityConfig.java
│   ├── filter/
│   │   └── JwtAuthenticationFilter.java
│   └── jwt/
│       └── JwtService.java
└── services/                              # Lógica de negocio
    ├── CategoriaService.java
    ├── ClienteService.java
    ├── MangaService.java
    └── PedidoService.java
```

---

## Mejoras Implementadas

### 1. FetchType.LAZY en Entidades

**Problema**: Se usaba `FetchType.EAGER` en todas las relaciones, causando problemas de rendimiento y posibles excepciones de recursion infinita.

**Solución**: Cambiar a `FetchType.LAZY` con `@JsonIgnore` donde sea necesario.

```java
// Antes
@ManyToMany(fetch = FetchType.EAGER)
private List<Manga> mangas;

// Después
@ManyToMany(mappedBy = "clientes", fetch = FetchType.LAZY)
@JsonIgnore
private List<Manga> mangas;
```

### 2. Manejo Global de Excepciones

**Problema**: Cada controller manejaba excepciones con try-catch repetidos.

**Solución**: Crear `@RestControllerAdvice` para manejo centralizado.

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex, WebRequest request) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex, WebRequest request) {
        // Manejo de errores de validación
    }
}
```

### 3. Validación con Jakarta Validation

**Problema**: No había validación de datos en los endpoints.

**Solución**: Agregar anotaciones de validación en DTOs y usar `@Valid` en controllers.

```java
// Ejemplo de validación en DTO
public class RegisterRequestDTO {
    @NotBlank(message = "El nombre de usuario es requerido")
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
    private String username;

    @NotBlank(message = "El email es requerido")
    @Email(message = "El formato del email es inválido")
    private String email;

    @NotBlank(message = "La contraseña es requerida")
    @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres")
    private String password;
}
```

### 4. Separación de Servicios

**Problema**: `ClienteService` contenía lógica de pedidos.

**Solución**: Crear `PedidoService` independiente.

### 5. API Response Wrapper

**Problema**: Las respuestas de API no tenían un formato consistente.

**Solución**: Crear wrapper genérico `ApiResponse<T>`.

```java
@Data
@Builder
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private int status;
    private T data;
    private LocalDateTime timestamp;
}
```

### 6. Paginación

**Problema**: Los endpoints de lista no soportaban paginación.

**Solución**: Implementar Spring Data pagination.

```java
@GetMapping
public ResponseEntity<PageResponse<Cliente>> getAllClientes(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
    Pageable pageable = PageRequest.of(page, size);
    Page<Cliente> clientesPage = clienteService.findAllPaged(pageable);
    
    PageResponse<Cliente> response = new PageResponse<>(
            clientesPage.getContent(),
            clientesPage.getNumber(),
            clientesPage.getSize(),
            clientesPage.getTotalElements(),
            clientesPage.getTotalPages(),
            clientesPage.isFirst(),
            clientesPage.isLast()
    );
    return ResponseEntity.ok(response);
}
```

---

## Seguridad JWT

### Flujo de Autenticación

1. Usuario envía credenciales a `/api/auth/login`
2. `AuthenticationService` valida credenciales
3. `JwtService` genera access token y refresh token
4. Tokens almacenados en cliente
5. Cliente incluye access token en header `Authorization`
6. `JwtAuthenticationFilter` valida token en cada request

### Configuración de Tokens

```properties
jwt.secret=base64_encoded_secret_key
jwt.expiration=86400000
jwt.refresh-expiration=604800000
```

### Roles

```java
public enum Role {
    ROLE_USER,
    ROLE_ADMIN,
    ROLE_MODERATOR
}
```

### Endpoints Públicos vs Protegidos

```java
.requestMatchers("/api/auth/**").permitAll()
.requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
.requestMatchers("/actuator/health", "/actuator/prometheus").permitAll()
.requestMatchers("/api/admin/**").hasRole("ADMIN")
.anyRequest().authenticated()
```

---

## MapStruct

### Beneficios

- Compilador genera código de mapeo en tiempo de compilación
- Type-safe (errores en tiempo de compilación, no runtime)
- Mayor rendimiento que BeanUtils o ModelMapper
- Integración con Lombok

### Ejemplo de Mapper

```java
@Mapper(componentModel = "spring")
public interface ClienteMapper {

    @Mapping(target = "cantidadMangas", 
             expression = "java(cliente.getMangas() != null ? cliente.getMangas().size() : 0)")
    ClienteResponseDTO toResponseDTO(Cliente cliente);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "mangas", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Cliente toEntity(ClienteResponseDTO dto);
}
```

### Uso en Servicio

```java
@Service
@RequiredArgsConstructor
public class ClienteService {
    
    private final ClienteMapper clienteMapper;
    
    public ClienteResponseDTO findById(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
        return clienteMapper.toResponseDTO(cliente);
    }
}
```

---

## Actuator

### Endpoints Disponibles

| Endpoint | Descripción |
|----------|-------------|
| `/actuator/health` | Estado de salud de la aplicación |
| `/actuator/info` | Información de la aplicación |
| `/actuator/metrics` | Métricas de la JVM |
| `/actuator/prometheus` | Métricas en formato Prometheus |

### Configuración

```properties
management.endpoints.web.exposure.include=health,info,metrics,prometheus
management.endpoint.health.show-details=when_authorized
management.endpoint.prometheus.enabled=true
management.metrics.export.prometheus.enabled=true
```

---

## Configuración

### Profiles

```bash
# Desarrollo
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Producción
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### application.properties

```properties
# Base de datos
spring.datasource.url=jdbc:postgresql://localhost:5432/ecommerce
spring.datasource.username=postgres
spring.datasource.password=tu_password

# JWT
jwt.secret=tu_clave_secreta_base64
jwt.expiration=86400000
jwt.refresh-expiration=604800000

# Swagger
springdoc.swagger-ui.path=/swagger-ui.html
```

### Variables de Entorno Recomendadas

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/ecommerce
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=tu_password
export JWT_SECRET=tu_clave_secreta_base64
```

---

## Cómo Usar Esta Plantilla

### 1. Renombrar el Dominio

Cambia `com.ecommerce` por tu package base en todos los archivos.

### 2. Configurar la Base de Datos

En `application.properties` o variables de entorno.

### 3. Generar Clave JWT

```bash
openssl rand -base64 32
```

### 4. Agregar Nuevos Módulos

1. Crear modelo en `/models`
2. Crear repository en `/repositories`
3. Crear mapper en `/mapper` (opcional)
4. Crear service en `/services`
5. Crear DTOs en `/dto/request` y `/dto/response`
6. Crear controller en `/controllers`
7. Agregar endpoints públicos/protegidos en `SecurityConfig`

### 5. Ejecutar la Aplicación

```bash
mvn spring-boot:run
```

---

## Endpoints Disponibles

### Autenticación
- `POST /api/auth/register` - Registrar usuario
- `POST /api/auth/login` - Iniciar sesión
- `POST /api/auth/refresh` - Refrescar token

### Clientes
- `GET /api/clientes?page=0&size=10` - Listar con paginación
- `GET /api/clientes/{id}` - Obtener por ID
- `POST /api/clientes` - Crear
- `PUT /api/clientes/{id}` - Actualizar
- `DELETE /api/clientes/{id}` - Eliminar

### Mangas
- `GET /api/mangas?page=0&size=10` - Listar con paginación
- `GET /api/mangas/{id}` - Obtener por ID
- `POST /api/mangas` - Crear
- `PUT /api/mangas/{id}` - Actualizar
- `DELETE /api/mangas/{id}` - Eliminar
- `POST /api/mangas/asignar-categoria` - Asignar categoría

### Pedidos
- `GET /api/pedidos?page=0&size=10` - Listar con paginación
- `GET /api/pedidos/{id}` - Obtener por ID
- `POST /api/pedidos` - Crear pedido
- `GET /api/pedidos/cliente/{clienteId}` - Pedidos por cliente

### Categorías
- `GET /api/categorias?page=0&size=10` - Listar con paginación
- `GET /api/categorias/{id}` - Obtener por ID
- `POST /api/categorias` - Crear
- `PUT /api/categorias/{id}` - Actualizar
- `DELETE /api/categorias/{id}` - Eliminar

---

## Formato de Respuesta

### Éxito

```json
{
  "success": true,
  "message": "Operación exitosa",
  "data": { ... },
  "timestamp": "2026-03-23T12:00:00"
}
```

### Paginación

```json
{
  "content": [...],
  "pageNumber": 0,
  "pageSize": 10,
  "totalElements": 100,
  "totalPages": 10,
  "first": true,
  "last": false
}
```

### Error

```json
{
  "success": false,
  "message": "Recurso no encontrado",
  "status": 404,
  "timestamp": "2026-03-23T12:00:00"
}
```

---

## Dependencias Principales

- Spring Boot 3.5.0
- Spring Security 6.x
- Spring Data JPA 3.x
- PostgreSQL Driver
- MapStruct 1.5.5
- JWT (jjwt) 0.12.6
- Lombok
- SpringDoc OpenAPI (Swagger)
- Jakarta Validation
- Spring Actuator
- Micrometer Prometheus

---

## Testing

### Estructura de Tests

```
src/test/java/com/ecommerce/
├── controllers/                           # Integration tests
│   ├── AuthControllerIntegrationTest.java
│   ├── ClienteControllerIntegrationTest.java
│   └── MangaControllerIntegrationTest.java
├── services/                             # Unit tests
│   ├── MangaServiceTest.java
│   ├── ClienteServiceTest.java
│   └── CategoriaServiceTest.java
└── repositories/                        # Repository tests
    ├── MangaRepositoryTest.java
    ├── ClienteRepositoryTest.java
    ├── CategoriaRepositoryTest.java
    └── UserRepositoryTest.java
```

### Tipos de Tests

#### 1. Integration Tests (`@SpringBootTest`)
Prueban los controllers con Tomcat embebido y base de datos real.

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testRegisterSuccess() {
        // Test con HTTP real
    }
}
```

#### 2. Unit Tests (`@ExtendWith(MockitoExtension.class)`)
Prueban servicios con dependencias mockeadas.

```java
@ExtendWith(MockitoExtension.class)
class MangaServiceTest {

    @Mock
    private MangaRepository mangaRepository;

    @InjectMocks
    private MangaService mangaService;

    @Test
    void findById_ShouldReturnManga_WhenExists() {
        when(mangaRepository.findById(1L)).thenReturn(Optional.of(manga));
        Manga result = mangaService.findById(1L);
        assertNotNull(result);
    }
}
```

#### 3. Repository Tests (`@DataJpaTest`)
Prueban repositories con H2 en memoria.

```java
@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByUsername_ShouldReturnUser_WhenExists() {
        userRepository.save(testUser);
        Optional<User> found = userRepository.findByUsername("testuser");
        assertTrue(found.isPresent());
    }
}
```

### Configuración de Tests

#### application-test.properties
```properties
spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1
spring.datasource.username=sa
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect

jwt.secret=test-secret-key-for-testing
jwt.expiration=86400000
jwt.refresh-expiration=604800000
```

#### TestConfig.java
Datos de prueba para tests de integración.

```java
@Configuration
@Profile("test")
public class TestConfig {

    @Bean
    public CommandLineRunner initTestData(
            UserRepository userRepository,
            ClienteRepository clienteRepository,
            CategoriaRepository categoriaRepository,
            MangaRepository mangaRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            // Crear usuario admin para tests
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .role(User.Role.ROLE_ADMIN)
                    .build();
            userRepository.save(admin);

            // Crear datos de prueba para Cliente, Categoria, Manga...
        };
    }
}
```

### Ejecutar Tests

```bash
# Todos los tests
mvn test

# Solo tests unitarios
mvn test -Dtest="*ServiceTest"

# Solo tests de integración
mvn test -Dtest="*IntegrationTest"

# Solo tests de repositorios
mvn test -Dtest="*RepositoryTest"

# Tests en Docker (sin JDK local)
docker run --rm -v "$(pwd):/app" -w /app maven:3.9-eclipse-temurin-21 mvn test
```

### Métricas de Cobertura

**Total de Tests: 73**
- Integration Tests: 17
- Unit Tests: 27
- Repository Tests: 29

---

## CI/CD con GitHub Actions

### Pipeline de CI/CD

El proyecto incluye un workflow de GitHub Actions en `.github/workflows/ci.yml` que:

1. **Build**: Compila el proyecto con Maven
2. **Test**: Ejecuta todos los tests con PostgreSQL
3. **Docker Build**: Construye imagen Docker en push a main/develop
4. **Upload Artifacts**: Sube reportes de tests y cobertura

### Configuración Requerida

#### Secrets de GitHub
Para que funcione el push a Docker Hub, configurar:
- `DOCKERHUB_USERNAME`: Tu usuario de Docker Hub
- `DOCKERHUB_TOKEN`: Token de acceso a Docker Hub

#### Pasos para Configurar

1. Ir a Settings > Secrets and variables > Actions
2. Agregar `DOCKERHUB_USERNAME`
3. Agregar `DOCKERHUB_TOKEN`
4. Hacer push a main o develop

### Plantillas de GitHub

El proyecto incluye:
- `PULL_REQUEST_TEMPLATE.md`: Template para PRs
- `.github/ISSUE_TEMPLATE/bug_report.md`: Template para bugs
- `.github/ISSUE_TEMPLATE/feature_request.md`: Template para features
- `.github/CODEOWNERS`: Propietarios del código

### Docker Build

La imagen Docker se construye automáticamente en push a:
- `main` -> tag `latest`
- `develop` -> tag `develop`
- Ramas -> tag con nombre de rama
