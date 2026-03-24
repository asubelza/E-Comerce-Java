# 🛒 E-commerce Manga Store - Backend API REST

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-blue.svg" alt="Java">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5-green.svg" alt="Spring Boot">
  <img src="https://img.shields.io/badge/PostgreSQL-16-orange.svg" alt="PostgreSQL">
  <img src="https://img.shields.io/badge/Tests-92-success.svg" alt="Tests">
  <img src="https://img.shields.io/badge/License-MIT-yellow.svg" alt="License">
  <img src="https://github.com/asubelza/Ecomerce_java/actions/workflows/ci.yml/badge.svg" alt="CI">
</p>

> API REST profesional para gestión de tienda de mangas, construida con Spring Boot 3.5, PostgreSQL y las mejores prácticas de desarrollo en 2026. Incluye: 92 tests (unitarios, integración, rendimiento), cobertura de código con JaCoCo, documentación OpenAPI completa y CI/CD con GitHub Actions.

## 🚀 Características

- **Autenticación JWT** - Seguridad robusta con tokens de acceso y refresh
- **Arquitectura Limpia** - Separación clara de capas (Controller → Service → Repository)
- **Mapeo con MapStruct** - Conversión automática y type-safe entre DTOs y entidades
- **Validación Jakarta** - Validación de datos en capa de API
- **Manejo Global de Excepciones** - Respuestas de error consistentes
- **Documentación OpenAPI** - Swagger UI integrado
- **Observabilidad** - Spring Actuator + Prometheus metrics
- **Seguridad** - Spring Security con roles y permisos
- **Paginación** - Soporte para paginación en listados
- **Docker Ready** - Containerización completa con Docker Compose

## 📁 Estructura del Proyecto

```
src/main/java/com/ecommerce/
├── config/                    # Configuración general
│   ├── ActuatorConfig.java
│   ├── CorsConfig.java
│   └── OpenApiConfig.java
├── constants/                # Constantes de la API
│   └── ApiConstants.java
├── controllers/              # Controladores REST
│   ├── AuthController.java
│   ├── ClienteController.java
│   ├── MangaController.java
│   ├── PedidoController.java
│   └── CategoriaController.java
├── dto/                      # Data Transfer Objects
│   ├── request/              # DTOs de entrada
│   └── response/             # DTOs de salida
├── exceptions/               # Manejo de excepciones
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
├── mapper/                   # Mapeadores MapStruct
│   ├── ClienteMapper.java
│   ├── MangaMapper.java
│   ├── PedidoMapper.java
│   └── CategoriaMapper.java
├── models/                   # Entidades JPA
│   ├── Categoria.java
│   ├── Cliente.java
│   ├── ItemPedido.java
│   ├── Manga.java
│   ├── Pedido.java
│   └── User.java
├── repositories/             # Acceso a datos
│   ├── CategoriaRepository.java
│   ├── ClienteRepository.java
│   ├── ItemPedidoRepository.java
│   ├── MangaRepository.java
│   ├── PedidoRepository.java
│   └── UserRepository.java
├── security/                 # Seguridad JWT
│   ├── AuthenticationService.java
│   ├── CustomUserDetailsService.java
│   ├── config/
│   │   └── SecurityConfig.java
│   ├── filter/
│   │   └── JwtAuthenticationFilter.java
│   └── jwt/
│       └── JwtService.java
└── services/                 # Lógica de negocio
    ├── CategoriaService.java
    ├── ClienteService.java
    ├── MangaService.java
    └── PedidoService.java
```

## 🛠️ Tecnologías

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| Java | 21 | Lenguaje de programación |
| Spring Boot | 3.5.0 | Framework principal |
| Spring Security | 6.x | Autenticación y autorización |
| Spring Data JPA | 3.x | Acceso a datos |
| PostgreSQL | 16 | Base de datos |
| MapStruct | 1.5.5 | Mapeo de objetos |
| JWT (jjwt) | 0.12.6 | Tokens de autenticación |
| SpringDoc OpenAPI | 2.4.0 | Documentación API |
| Spring Actuator | 3.x | Observabilidad |
| Lombok | 1.18.x | Reducción de boilerplate |

## 📋 Requisitos Previos

- **Java 21** o superior (solo si se ejecuta sin Docker)
- **Maven 3.8+** (solo si se ejecuta sin Docker)
- **Docker** 20.10+ (para ejecución containerizada)
- **Docker Compose** 2.0+ (para orquestación)
- **Docker** (opcional)

## ⚙️ Instalación

### 1. Clonar el repositorio

```bash
git clone https://github.com/tu-usuario/EcommerceTemplate.git
cd EcommerceTemplate
```

### 2. Configurar base de datos

Crea una base de datos PostgreSQL:

```sql
CREATE DATABASE ecommerce;
```

### 3. Configurar variables de entorno

Crea un archivo `application-dev.properties` o establece las variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/ecommerce
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=tu_password
export JWT_SECRET=tu_clave_secreta_base64
```

### 4. Generar clave JWT

Genera una clave secreta en Base64 (mínimo 256 bits):

```bash
# Linux/Mac
openssl rand -base64 32

# Docker
docker run --rm openjdk:21-alpine openssl rand -base64 32
```

### 5. Ejecutar la aplicación

```bash
# Desarrollo
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Producción
mvn clean package
java -jar target/EcommerceTemplate-1.0.0.jar --spring.profiles.active=prod
```

## 🔐 Autenticación

### Registro de Usuario

```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "usuario123",
  "email": "usuario@email.com",
  "password": "password123"
}
```

### Inicio de Sesión

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "usuario123",
  "password": "password123"
}
```

### Respuesta de Autenticación

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "username": "usuario123",
  "role": "ROLE_USER"
}
```

### Uso del Token

Incluye el token en el header `Authorization`:

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

## 📡 Endpoints de la API

### Autenticación

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/auth/register` | Registrar nuevo usuario |
| POST | `/api/auth/login` | Iniciar sesión |
| POST | `/api/auth/refresh` | Refrescar token |

### Clientes

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/clientes` | Listar clientes (paginado) |
| GET | `/api/clientes/{id}` | Obtener cliente por ID |
| POST | `/api/clientes` | Crear cliente |
| PUT | `/api/clientes/{id}` | Actualizar cliente |
| DELETE | `/api/clientes/{id}` | Eliminar cliente |

### Mangas

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/mangas` | Listar mangas (paginado) |
| GET | `/api/mangas/{id}` | Obtener manga por ID |
| POST | `/api/mangas` | Crear manga |
| PUT | `/api/mangas/{id}` | Actualizar manga |
| DELETE | `/api/mangas/{id}` | Eliminar manga |
| POST | `/api/mangas/asignar-categoria` | Asignar categoría |

### Pedidos

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/pedidos` | Listar pedidos (paginado) |
| GET | `/api/pedidos/{id}` | Obtener pedido por ID |
| POST | `/api/pedidos` | Crear pedido |
| GET | `/api/pedidos/cliente/{id}` | Pedidos por cliente |

### Categorías

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/categorias` | Listar categorías (paginado) |
| GET | `/api/categorias/{id}` | Obtener categoría por ID |
| POST | `/api/categorias` | Crear categoría |
| PUT | `/api/categorias/{id}` | Actualizar categoría |
| DELETE | `/api/categorias/{id}` | Eliminar categoría |

## 🔍 Documentación API

### Swagger UI

Accede a la documentación interactiva:

- **Desarrollo**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## 📊 Observabilidad

### Health Check

```http
GET /actuator/health
```

### Métricas Prometheus

```http
GET /actuator/prometheus
```

### Información

```http
GET /actuator/info
```

## 🐳 Docker

### Requisitos

- **Docker** 20.10+ 
- **Docker Compose** 2.0+

### Inicio Rápido

```bash
# 1. Clonar y entrar al proyecto
cd EcommerceTemplate

# 2. Copiar archivo de variables de entorno
cp .env.example .env

# 3. Generar clave JWT (Linux/Mac)
openssl rand -base64 32
# Actualiza JWT_SECRET en .env con el valor generado

# 4. Iniciar todos los servicios
docker-compose up -d

# 5. Verificar que todo funciona
make info
```

### Comandos con Makefile

```bash
# Construir imágenes
make build

# Iniciar servicios
make up

# Ver logs
make logs

# Detener servicios
make down

# Reiniciar
make restart

# Limpiar todo (contenedores + volúmenes)
make clean

# Generar nueva clave JWT
make generate-jwt

# Abrir shell en la API
make shell-api

# Abrir shell en PostgreSQL
make shell-db
```

### Comandos Docker Directos

```bash
# Construir imagen
docker-compose build

# Iniciar (background)
docker-compose up -d

# Ver logs
docker-compose logs -f

# Ver estado
docker-compose ps

# Detener
docker-compose down

# Detener y eliminar volúmenes
docker-compose down -v

# Reconstruir e iniciar
docker-compose up -d --build
```

### Endpoints Disponibles

| Servicio | URL |
|---------|-----|
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Health Check | http://localhost:8080/actuator/health |
| Prometheus | http://localhost:8080/actuator/prometheus |
| PostgreSQL | localhost:5432 |

### Variables de Entorno (.env)

```bash
# Base de datos
POSTGRES_DB=ecommerce
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres123
POSTGRES_PORT=5432

# API
API_PORT=8080
SPRING_PROFILES_ACTIVE=prod

# JWT - IMPORTANTE: Cambia esta clave
JWT_SECRET=ZnJhc2VIZWFkcnNIZWNyZXRha2VzMDY0Yml0c3NlY3JldGtleXRoYXRpc2F0bGVhc3QyNTZiaXRz
```

### Construir sin Docker (Usando Make)

```bash
# Si prefieres usar Make (requiere make instalado)
make build     # Construir imagen
make up        # Iniciar
make logs      # Ver logs
make down      # Detener
```

### Build Multi-Stage

El Dockerfile usa multi-stage build para:
1. **Build stage**: Compila con Maven
2. **Runtime stage**: Ejecuta con JRE (imagen más pequeña)

Ventajas:
- Imagen final ~200MB (vs ~600MB sin multi-stage)
- Sin código fuente en producción
- Sin Maven en producción

## 🧪 Testing

```bash
# Ejecutar todos los tests
mvn test

# Tests con cobertura
mvn test jacoco:report
```

## 📝 Formato de Respuesta Estándar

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

## 🔒 Seguridad

- Contraseñas encriptadas con BCrypt
- Tokens JWT con expiración
- Refresh tokens para sesiones prolongadas
- Roles y permisos con Spring Security
- CORS configurado
- Headers de seguridad

## 📈 Mejores Prácticas Implementadas

- [x] FetchType.LAZY en todas las relaciones
- [x] @Transactional en operaciones de escritura
- [x] Validación en DTOs con Jakarta Validation
- [x] Manejo global de excepciones
- [x] API Response Wrapper consistente
- [x] Mapeo con MapStruct (no BeanUtils)
- [x] Documentación OpenAPI
- [x] Observabilidad con Actuator
- [x] Seguridad con JWT
- [x] Paginación en listados
- [x] Docker multi-stage build
- [x] Docker Compose con PostgreSQL
- [x] Health checks en contenedores
- [x] Makefile para automatización

## 🤝 Contribuir

1. Fork el repositorio
2. Crea una rama (`git checkout -b feature/nueva-funcionalidad`)
3. Commit tus cambios (`git commit -m 'Agregar nueva funcionalidad'`)
4. Push a la rama (`git push origin feature/nueva-funcionalidad`)
5. Abre un Pull Request

## 📄 Licencia

Este proyecto está bajo la licencia MIT. Ver el archivo [LICENSE](LICENSE) para más detalles.

## 👤 Autor

**Tu Nombre**
- GitHub: [@tu-usuario](https://github.com/tu-usuario)
- Email: tu@email.com

---

<p align="center">
  Hecho con ❤️ para la comunidad de desarrolladores
</p>
