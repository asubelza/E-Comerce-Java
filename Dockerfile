# ==============================================
# ETAPA 1: BUILD - Compilar aplicación
# ==============================================
FROM maven:3.9-eclipse-temurin-21-alpine AS build

WORKDIR /app

# Copiar solo pom.xml primero para cache
COPY pom.xml .

# Descargar dependencias (cachado en capa)
RUN mvn dependency:go-offline -B -q

# Copiar código fuente
COPY src ./src

# Compilar y empaquetar
RUN mvn clean package -DskipTests -B -q

# ==============================================
# ETAPA 2: RUNTIME - Imagen optimizada
# ==============================================
FROM eclipse-temurin:21-jre-alpine AS runtime

# Labels de información
LABEL maintainer="asubelza@github.com"
LABEL description="E-commerce Manga Store API REST"
LABEL version="1.0.0"
LABEL org.opencontainers.image.title="Ecommerce Java API"
LABEL org.opencontainers.image.description="API REST profesional para gestión de tienda de mangas"
LABEL org.opencontainers.image.source="https://github.com/asubelza/Ecomerce_java"

# Crear usuario no-root para seguridad
RUN addgroup -S spring && adduser -S spring -G spring

WORKDIR /app

# Copiar solo el JAR ejecutable
COPY --from=build /app/target/*.jar app.jar

# Cambiar ownership
RUN chown -R spring:spring /app

# Cambiar a usuario no-root
USER spring:spring

# Exponer puerto
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s \
    --start-period=30s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# JVM tuning para contenedores
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -XX:+ExitOnOutOfMemoryError"

# Metadatos de la aplicación
ENV SPRING_APPLICATION_NAME="ecommerce-api"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
