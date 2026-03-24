package com.ecommerce.constants;

public final class ApiConstants {
    
    private ApiConstants() {
        throw new IllegalStateException("Utility class");
    }

    public static final String API_VERSION = "/api/v1";
    
    public static final class Path {
        private Path() {}
        
        public static final String CLIENTES = API_VERSION + "/clientes";
        public static final String MANGAS = API_VERSION + "/mangas";
        public static final String PEDIDOS = API_VERSION + "/pedidos";
        public static final String CATEGORIAS = API_VERSION + "/categorias";
        public static final String AUTH = API_VERSION + "/auth";
    }
    
    public static final class Message {
        private Message() {}
        
        public static final String RESOURCE_NOT_FOUND = "Recurso no encontrado";
        public static final String VALIDATION_ERROR = "Error de validación";
        public static final String INTERNAL_ERROR = "Error interno del servidor";
        public static final String SUCCESS = "Operación exitosa";
        public static final String CREATED = "Recurso creado exitosamente";
        public static final String UPDATED = "Recurso actualizado exitosamente";
        public static final String DELETED = "Recurso eliminado exitosamente";
    }
}
