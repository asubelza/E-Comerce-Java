# ==============================================
# MAKEFILE - E-COMMERCE TEMPLATE
# ==============================================
# Uso: make [comando]
# ==============================================

.PHONY: help build up down restart logs ps clean generate-jwt

# Colores
GREEN  := \033[0;32m
YELLOW := \033[0;33m
BLUE   := \033[0;34m
NC     := \033[0m # No Color

# ==============================================
# HELP
# ==============================================
help: ## Mostrar esta ayuda
	@echo ""
	@echo "$(BLUE)╔══════════════════════════════════════════════════════════╗$(NC)"
	@echo "$(BLUE)║     E-COMMERCE TEMPLATE - Comandos Docker              ║$(NC)"
	@echo "$(BLUE)╚══════════════════════════════════════════════════════════╝$(NC)"
	@echo ""
	@echo "Uso: $(GREEN)make [comando]$(NC)"
	@echo ""
	@echo "$(YELLOW)Comandos disponibles:$(NC)"
	@echo ""
	@awk 'BEGIN {FS = ":.*?## "} /^[a-zA-Z_-]+:.*?## / {printf "  $(GREEN)%-15s$(NC) %s\n", $$1, $$2}' $(MAKEFILE_LIST)
	@echo ""

# ==============================================
# DOCKER COMPOSE
# ==============================================
build: ## Construir las imágenes Docker
	@echo "$(BLUE)🔨 Construyendo imágenes Docker...$(NC)"
	docker-compose build --no-cache

build-nc: ## Construir sin caché (limpio)
	@echo "$(BLUE)🔨 Construyendo imágenes Docker (limpio)...$(NC)"
	docker-compose build --force-rm --no-cache

up: ## Iniciar todos los contenedores
	@echo "$(BLUE)🚀 Iniciando contenedores...$(NC)"
	docker-compose up -d
	@echo ""
	@echo "$(GREEN)✅ Servicios iniciados!$(NC)"
	@echo ""
	@echo "  - API:        http://localhost:8080"
	@echo "  - Swagger:    http://localhost:8080/swagger-ui.html"
	@echo "  - Health:     http://localhost:8080/actuator/health"
	@echo "  - Prometheus: http://localhost:8080/actuator/prometheus"
	@echo "  - Postgres:   localhost:5432"

up-build: ## Iniciar contenedores (reconstruyendo si es necesario)
	@echo "$(BLUE)🚀 Iniciando contenedores (con build)...$(NC)"
	docker-compose up -d --build

down: ## Detener y eliminar contenedores
	@echo "$(YELLOW)⏹️  Deteniendo contenedores...$(NC)"
	docker-compose down

restart: down up ## Reiniciar todos los contenedores

logs: ## Ver logs de todos los contenedores
	docker-compose logs -f

logs-api: ## Ver logs solo de la API
	docker-compose logs -f api

logs-db: ## Ver logs solo de la base de datos
	docker-compose logs -f postgres

ps: ## Ver estado de los contenedores
	docker-compose ps

# ==============================================
# UTILIDADES
# ==============================================
clean: ## Eliminar contenedores, volúmenes e imágenes orphaned
	@echo "$(YELLOW)🧹 Limpiando recursos Docker...$(NC)"
	docker-compose down -v --remove-orphans
	docker image prune -f
	@echo "$(GREEN)✅ Limpieza completada!$(NC)"

clean-all: ## Eliminar TODO (contenedores, volúmenes, imágenes, caché)
	@echo "$(YELLOW)🧹 Limpiando TODOS los recursos Docker...$(NC)"
	docker-compose down -v --remove-orphans --rmi local
	docker builder prune -f
	docker system prune -af
	@echo "$(GREEN)✅ Limpieza completa!$(NC)"

generate-jwt: ## Generar nueva clave JWT
	@echo "$(BLUE)🔑 Generando nueva clave JWT...$(NC)"
	@if command -v openssl &> /dev/null; then \
		KEY=$$(openssl rand -base64 32); \
		echo ""; \
		echo "$(GREEN)Clave JWT generada (cópiala y actualiza tu .env):$(NC)"; \
		echo ""; \
		echo "JWT_SECRET=$$KEY"; \
		echo ""; \
	else \
		echo "$(YELLOW)⚠️  OpenSSL no está instalado. Instálalo o genera la clave manualmente.$(NC)"; \
	fi

# ==============================================
# DESARROLLO
# ==============================================
dev: ## Iniciar en modo desarrollo (con logs visibles)
	docker-compose up

shell-api: ## Abrir shell en el contenedor de la API
	docker exec -it ecommerce-api sh

shell-db: ## Abrir shell en PostgreSQL
	docker exec -it ecommerce-postgres psql -U postgres -d ecommerce

rebuild: ## Reconstruir e iniciar
	@echo "$(BLUE)🔨 Reconstruyendo e iniciando...$(NC)"
	docker-compose down && docker-compose up -d --build
	@echo "$(GREEN)✅ Reconstrucción completada!$(NC)"

# ==============================================
# TESTING
# ==============================================
test-api: ## Ejecutar tests en el contenedor
	@echo "$(BLUE)🧪 Ejecutando tests...$(NC)"
	docker exec ecommerce-api mvn test

# ==============================================
# INFO
# ==============================================
info: ## Mostrar información de los servicios
	@echo ""
	@echo "$(BLUE)╔══════════════════════════════════════════════════════════╗$(NC)"
	@echo "$(BLUE)║         E-COMMERCE TEMPLATE - ESTADO                    ║$(NC)"
	@echo "$(BLUE)╚══════════════════════════════════════════════════════════╝$(NC)"
	@echo ""
	@echo "$(GREEN)Estado de contenedores:$(NC)"
	@docker-compose ps
	@echo ""
	@echo "$(GREEN)Puertos expuestos:$(NC)"
	@echo "  - API:        http://localhost:8080"
	@echo "  - Swagger:    http://localhost:8080/swagger-ui.html"
	@echo "  - Health:     http://localhost:8080/actuator/health"
	@echo "  - Prometheus: http://localhost:8080/actuator/prometheus"
	@echo "  - Postgres:   localhost:5432"
	@echo ""
