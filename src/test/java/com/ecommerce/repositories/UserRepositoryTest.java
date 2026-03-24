package com.ecommerce.repositories;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.ecommerce.models.User;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        
        testUser = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .role(User.Role.ROLE_USER)
                .enabled(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .accountNonExpired(true)
                .build();
    }

    @Test
    @DisplayName("Debe guardar un usuario correctamente")
    void save_ShouldPersistUser() {
        User saved = userRepository.save(testUser);

        assertNotNull(saved.getId());
        assertEquals("testuser", saved.getUsername());
        assertEquals("test@example.com", saved.getEmail());
    }

    @Test
    @DisplayName("Debe encontrar usuario por username")
    void findByUsername_ShouldReturnUser_WhenExists() {
        userRepository.save(testUser);

        Optional<User> found = userRepository.findByUsername("testuser");

        assertTrue(found.isPresent());
        assertEquals("test@example.com", found.get().getEmail());
    }

    @Test
    @DisplayName("Debe retornar Optional.empty cuando no existe el username")
    void findByUsername_ShouldReturnEmpty_WhenNotExists() {
        Optional<User> found = userRepository.findByUsername("nonexistent");

        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Debe encontrar usuario por email")
    void findByEmail_ShouldReturnUser_WhenExists() {
        userRepository.save(testUser);

        Optional<User> found = userRepository.findByEmail("test@example.com");

        assertTrue(found.isPresent());
        assertEquals("testuser", found.get().getUsername());
    }

    @Test
    @DisplayName("Debe retornar Optional.empty cuando no existe el email")
    void findByEmail_ShouldReturnEmpty_WhenNotExists() {
        Optional<User> found = userRepository.findByEmail("nonexistent@example.com");

        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Debe verificar si existe username")
    void existsByUsername_ShouldReturnTrue_WhenExists() {
        userRepository.save(testUser);

        assertTrue(userRepository.existsByUsername("testuser"));
    }

    @Test
    @DisplayName("Debe retornar false cuando no existe username")
    void existsByUsername_ShouldReturnFalse_WhenNotExists() {
        assertFalse(userRepository.existsByUsername("nonexistent"));
    }

    @Test
    @DisplayName("Debe verificar si existe email")
    void existsByEmail_ShouldReturnTrue_WhenExists() {
        userRepository.save(testUser);

        assertTrue(userRepository.existsByEmail("test@example.com"));
    }

    @Test
    @DisplayName("Debe retornar false cuando no existe email")
    void existsByEmail_ShouldReturnFalse_WhenNotExists() {
        assertFalse(userRepository.existsByEmail("nonexistent@example.com"));
    }

    @Test
    @DisplayName("Debe eliminar un usuario")
    void delete_ShouldRemoveUser() {
        User saved = userRepository.save(testUser);
        
        userRepository.deleteById(saved.getId());

        assertFalse(userRepository.existsById(saved.getId()));
    }

    @Test
    @DisplayName("Debe actualizar un usuario")
    void update_ShouldModifyUser() {
        User saved = userRepository.save(testUser);
        
        saved.setUsername("updateduser");
        User updated = userRepository.save(saved);

        assertEquals("updateduser", updated.getUsername());
        assertEquals(saved.getId(), updated.getId());
    }
}
