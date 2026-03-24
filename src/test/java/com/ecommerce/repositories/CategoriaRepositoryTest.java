package com.ecommerce.repositories;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.ecommerce.models.Categoria;

@DataJpaTest
@ActiveProfiles("test")
class CategoriaRepositoryTest {

    @Autowired
    private CategoriaRepository categoriaRepository;

    private Categoria testCategoria;

    @BeforeEach
    void setUp() {
        categoriaRepository.deleteAll();
        
        testCategoria = Categoria.builder()
                .nombre("Shonen")
                .build();
    }

    @Test
    @DisplayName("Debe guardar una categoria correctamente")
    void save_ShouldPersistCategoria() {
        Categoria saved = categoriaRepository.save(testCategoria);

        assertNotNull(saved.getId());
        assertEquals("Shonen", saved.getNombre());
    }

    @Test
    @DisplayName("Debe encontrar categoria por ID")
    void findById_ShouldReturnCategoria_WhenExists() {
        Categoria saved = categoriaRepository.save(testCategoria);

        Optional<Categoria> found = categoriaRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Shonen", found.get().getNombre());
    }

    @Test
    @DisplayName("Debe retornar Optional.empty cuando no existe la categoria")
    void findById_ShouldReturnEmpty_WhenNotExists() {
        Optional<Categoria> found = categoriaRepository.findById(999L);

        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Debe retornar todas las categorias")
    void findAll_ShouldReturnAllCategorias() {
        Categoria categoria2 = Categoria.builder().nombre("Shojo").build();
        categoriaRepository.save(testCategoria);
        categoriaRepository.save(categoria2);

        var allCategorias = categoriaRepository.findAll();

        assertEquals(2, allCategorias.size());
    }

    @Test
    @DisplayName("Debe verificar si existe categoria por ID")
    void existsById_ShouldReturnTrue_WhenExists() {
        Categoria saved = categoriaRepository.save(testCategoria);

        assertTrue(categoriaRepository.existsById(saved.getId()));
    }

    @Test
    @DisplayName("Debe retornar false cuando no existe categoria por ID")
    void existsById_ShouldReturnFalse_WhenNotExists() {
        assertFalse(categoriaRepository.existsById(999L));
    }

    @Test
    @DisplayName("Debe contar las categorias")
    void count_ShouldReturnCorrectCount() {
        categoriaRepository.save(testCategoria);
        Categoria categoria2 = Categoria.builder().nombre("Shojo").build();
        categoriaRepository.save(categoria2);

        long count = categoriaRepository.count();

        assertEquals(2, count);
    }

    @Test
    @DisplayName("Debe eliminar una categoria")
    void delete_ShouldRemoveCategoria() {
        Categoria saved = categoriaRepository.save(testCategoria);
        
        categoriaRepository.deleteById(saved.getId());

        assertFalse(categoriaRepository.existsById(saved.getId()));
    }

    @Test
    @DisplayName("Debe actualizar una categoria")
    void update_ShouldModifyCategoria() {
        Categoria saved = categoriaRepository.save(testCategoria);
        
        saved.setNombre("Shonen Actualizado");
        Categoria updated = categoriaRepository.save(saved);

        assertEquals("Shonen Actualizado", updated.getNombre());
        assertEquals(saved.getId(), updated.getId());
    }
}
