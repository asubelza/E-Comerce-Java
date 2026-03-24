package com.ecommerce.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.ecommerce.exceptions.ResourceNotFoundException;
import com.ecommerce.models.Categoria;
import com.ecommerce.repositories.CategoriaRepository;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    private Categoria categoria;

    @BeforeEach
    void setUp() {
        categoria = Categoria.builder()
                .id(1L)
                .nombre("Shonen")
                .build();
    }

    @Test
    @DisplayName("Debe retornar todas las categorias")
    void findAll_ShouldReturnAllCategorias() {
        Categoria categoria2 = Categoria.builder().id(2L).nombre("Shojo").build();
        when(categoriaRepository.findAll()).thenReturn(Arrays.asList(categoria, categoria2));

        List<Categoria> result = categoriaService.findAll();

        assertEquals(2, result.size());
        verify(categoriaRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Debe retornar categoria por ID")
    void findById_ShouldReturnCategoria_WhenExists() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));

        Categoria result = categoriaService.findById(1L);

        assertNotNull(result);
        assertEquals("Shonen", result.getNombre());
        verify(categoriaRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Debe lanzar ResourceNotFoundException cuando no existe")
    void findById_ShouldThrowException_WhenNotFound() {
        when(categoriaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoriaService.findById(999L));
    }

    @Test
    @DisplayName("Debe guardar una categoria correctamente")
    void save_ShouldPersistCategoria() {
        Categoria newCategoria = Categoria.builder().nombre("Seinen").build();
        when(categoriaRepository.save(any(Categoria.class))).thenReturn(categoria);

        Categoria result = categoriaService.save(newCategoria);

        assertNotNull(result);
        verify(categoriaRepository, times(1)).save(any(Categoria.class));
    }

    @Test
    @DisplayName("Debe actualizar una categoria correctamente")
    void update_ShouldUpdateCategoria_WhenExists() {
        Categoria updatedData = Categoria.builder().nombre("Shonen Actualizado").build();
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(categoriaRepository.save(any(Categoria.class))).thenReturn(categoria);

        Categoria result = categoriaService.update(1L, updatedData);

        assertNotNull(result);
        verify(categoriaRepository, times(1)).findById(1L);
        verify(categoriaRepository, times(1)).save(any(Categoria.class));
    }

    @Test
    @DisplayName("Debe lanzar ResourceNotFoundException al actualizar categoria inexistente")
    void update_ShouldThrowException_WhenNotFound() {
        when(categoriaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoriaService.update(999L, categoria));
    }

    @Test
    @DisplayName("Debe eliminar una categoria por ID")
    void deleteById_ShouldDelete_WhenExists() {
        when(categoriaRepository.existsById(1L)).thenReturn(true);
        doNothing().when(categoriaRepository).deleteById(1L);

        assertDoesNotThrow(() -> categoriaService.deleteById(1L));
        verify(categoriaRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Debe lanzar ResourceNotFoundException al eliminar categoria inexistente")
    void deleteById_ShouldThrowException_WhenNotFound() {
        when(categoriaRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> categoriaService.deleteById(999L));
    }

    @Test
    @DisplayName("Debe retornar categorias paginadas")
    void findAllPaged_ShouldReturnPaginatedCategorias() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Categoria> page = new PageImpl<>(Arrays.asList(categoria));
        when(categoriaRepository.findAll(pageable)).thenReturn(page);

        Page<Categoria> result = categoriaService.findAllPaged(pageable);

        assertEquals(1, result.getTotalElements());
        verify(categoriaRepository, times(1)).findAll(pageable);
    }
}
