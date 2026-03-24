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
import com.ecommerce.models.Manga;
import com.ecommerce.repositories.MangaRepository;

@ExtendWith(MockitoExtension.class)
class MangaServiceTest {

    @Mock
    private MangaRepository mangaRepository;

    @InjectMocks
    private MangaService mangaService;

    private Manga manga;

    @BeforeEach
    void setUp() {
        manga = Manga.builder()
                .id(1L)
                .nombre("Naruto")
                .precio(999L)
                .stock(100L)
                .build();
    }

    @Test
    @DisplayName("Debe retornar todos los mangas")
    void findAll_ShouldReturnAllMangas() {
        Manga manga2 = Manga.builder().id(2L).nombre("One Piece").precio(899L).stock(50L).build();
        when(mangaRepository.findAll()).thenReturn(Arrays.asList(manga, manga2));

        List<Manga> result = mangaService.findAll();

        assertEquals(2, result.size());
        verify(mangaRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Debe retornar manga por ID")
    void findById_ShouldReturnManga_WhenExists() {
        when(mangaRepository.findById(1L)).thenReturn(Optional.of(manga));

        Manga result = mangaService.findById(1L);

        assertNotNull(result);
        assertEquals("Naruto", result.getNombre());
        verify(mangaRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Debe lanzar ResourceNotFoundException cuando no existe")
    void findById_ShouldThrowException_WhenNotFound() {
        when(mangaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> mangaService.findById(999L));
        verify(mangaRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Debe guardar un manga correctamente")
    void save_ShouldPersistManga() {
        Manga newManga = Manga.builder().nombre("Bleach").precio(799L).stock(75L).build();
        when(mangaRepository.save(any(Manga.class))).thenReturn(manga);

        Manga result = mangaService.save(newManga);

        assertNotNull(result);
        verify(mangaRepository, times(1)).save(any(Manga.class));
    }

    @Test
    @DisplayName("Debe actualizar un manga correctamente")
    void update_ShouldUpdateManga_WhenExists() {
        Manga updatedData = Manga.builder().nombre("Naruto Shippuden").precio(1299L).stock(150L).build();
        when(mangaRepository.findById(1L)).thenReturn(Optional.of(manga));
        when(mangaRepository.save(any(Manga.class))).thenReturn(manga);

        Manga result = mangaService.update(1L, updatedData);

        assertNotNull(result);
        verify(mangaRepository, times(1)).findById(1L);
        verify(mangaRepository, times(1)).save(any(Manga.class));
    }

    @Test
    @DisplayName("Debe lanzar ResourceNotFoundException al actualizar manga inexistente")
    void update_ShouldThrowException_WhenNotFound() {
        when(mangaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> mangaService.update(999L, manga));
    }

    @Test
    @DisplayName("Debe eliminar un manga por ID")
    void deleteById_ShouldDelete_WhenExists() {
        when(mangaRepository.existsById(1L)).thenReturn(true);
        doNothing().when(mangaRepository).deleteById(1L);

        assertDoesNotThrow(() -> mangaService.deleteById(1L));
        verify(mangaRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Debe lanzar ResourceNotFoundException al eliminar manga inexistente")
    void deleteById_ShouldThrowException_WhenNotFound() {
        when(mangaRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> mangaService.deleteById(999L));
    }

    @Test
    @DisplayName("Debe retornar mangas paginados")
    void findAllPaged_ShouldReturnPaginatedMangas() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Manga> page = new PageImpl<>(Arrays.asList(manga));
        when(mangaRepository.findAll(pageable)).thenReturn(page);

        Page<Manga> result = mangaService.findAllPaged(pageable);

        assertEquals(1, result.getTotalElements());
        verify(mangaRepository, times(1)).findAll(pageable);
    }
}
