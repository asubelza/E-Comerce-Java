package com.ecommerce.repositories;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.ecommerce.models.Manga;

@DataJpaTest
@ActiveProfiles("test")
class MangaRepositoryTest {

    @Autowired
    private MangaRepository mangaRepository;

    private Manga testManga;

    @BeforeEach
    void setUp() {
        mangaRepository.deleteAll();
        
        testManga = Manga.builder()
                .nombre("Naruto")
                .precio(999L)
                .stock(100L)
                .build();
    }

    @Test
    @DisplayName("Debe guardar un manga correctamente")
    void save_ShouldPersistManga() {
        Manga saved = mangaRepository.save(testManga);

        assertNotNull(saved.getId());
        assertEquals("Naruto", saved.getNombre());
        assertEquals(999L, saved.getPrecio());
        assertEquals(100L, saved.getStock());
    }

    @Test
    @DisplayName("Debe encontrar manga por ID")
    void findById_ShouldReturnManga_WhenExists() {
        Manga saved = mangaRepository.save(testManga);

        Optional<Manga> found = mangaRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Naruto", found.get().getNombre());
    }

    @Test
    @DisplayName("Debe retornar Optional.empty cuando no existe el manga")
    void findById_ShouldReturnEmpty_WhenNotExists() {
        Optional<Manga> found = mangaRepository.findById(999L);

        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Debe retornar todos los mangas")
    void findAll_ShouldReturnAllMangas() {
        Manga manga2 = Manga.builder().nombre("One Piece").precio(899L).stock(50L).build();
        mangaRepository.save(testManga);
        mangaRepository.save(manga2);

        var allMangas = mangaRepository.findAll();

        assertEquals(2, allMangas.size());
    }

    @Test
    @DisplayName("Debe verificar si existe manga por ID")
    void existsById_ShouldReturnTrue_WhenExists() {
        Manga saved = mangaRepository.save(testManga);

        assertTrue(mangaRepository.existsById(saved.getId()));
    }

    @Test
    @DisplayName("Debe retornar false cuando no existe manga por ID")
    void existsById_ShouldReturnFalse_WhenNotExists() {
        assertFalse(mangaRepository.existsById(999L));
    }

    @Test
    @DisplayName("Debe contar los mangas")
    void count_ShouldReturnCorrectCount() {
        mangaRepository.save(testManga);
        Manga manga2 = Manga.builder().nombre("One Piece").precio(899L).stock(50L).build();
        mangaRepository.save(manga2);

        long count = mangaRepository.count();

        assertEquals(2, count);
    }

    @Test
    @DisplayName("Debe eliminar un manga")
    void delete_ShouldRemoveManga() {
        Manga saved = mangaRepository.save(testManga);
        
        mangaRepository.deleteById(saved.getId());

        assertFalse(mangaRepository.existsById(saved.getId()));
    }

    @Test
    @DisplayName("Debe actualizar un manga")
    void update_ShouldModifyManga() {
        Manga saved = mangaRepository.save(testManga);
        
        saved.setNombre("Naruto Shippuden");
        saved.setPrecio(1299L);
        Manga updated = mangaRepository.save(saved);

        assertEquals("Naruto Shippuden", updated.getNombre());
        assertEquals(1299L, updated.getPrecio());
        assertEquals(saved.getId(), updated.getId());
    }
}
