-- ==============================================
-- Script de inicialización de base de datos
-- Se ejecuta automáticamente al crear el contenedor
-- ==============================================

-- Extensión para UUID
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Comentario
COMMENT ON DATABASE ecommerce IS 'Base de datos para E-commerce Template';

-- Crear índice para mejorar rendimiento en consultas frecuentes
-- Los índices se crean automáticamente con las tablas,
-- pero aquí puedes agregar índices personalizados si es necesario

-- Ejemplo: Índice para buscar clientes por DNI
-- CREATE INDEX IF NOT EXISTS idx_clientes_dni ON clientes(dni);

-- Ejemplo: Índice para buscar pedidos por fecha
-- CREATE INDEX IF NOT EXISTS idx_pedidos_fecha ON pedidos(fecha_creacion);

-- Mensaje de log
DO $$
BEGIN
    RAISE NOTICE 'Base de datos ecommerce inicializada correctamente';
END $$;
