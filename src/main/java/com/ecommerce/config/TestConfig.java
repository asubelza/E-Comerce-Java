package com.ecommerce.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ecommerce.models.Categoria;
import com.ecommerce.models.Cliente;
import com.ecommerce.models.Manga;
import com.ecommerce.models.User;
import com.ecommerce.repositories.CategoriaRepository;
import com.ecommerce.repositories.ClienteRepository;
import com.ecommerce.repositories.MangaRepository;
import com.ecommerce.repositories.UserRepository;

@Configuration
@Profile("test")
public class TestConfig {

    @Bean
    public CommandLineRunner initTestData(
            UserRepository userRepository,
            ClienteRepository clienteRepository,
            CategoriaRepository categoriaRepository,
            MangaRepository mangaRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = User.builder()
                        .username("admin")
                        .email("admin@test.com")
                        .password(passwordEncoder.encode("admin123"))
                        .role(User.Role.ROLE_ADMIN)
                        .enabled(true)
                        .accountNonLocked(true)
                        .credentialsNonExpired(true)
                        .accountNonExpired(true)
                        .build();
                userRepository.save(admin);
            }

            if (clienteRepository.count() == 0) {
                Cliente cliente = Cliente.builder()
                        .nombre("Juan")
                        .apellido("Perez")
                        .dni(12345678)
                        .membresia("Gold")
                        .edad(30)
                        .build();
                clienteRepository.save(cliente);
            }

            if (categoriaRepository.count() == 0) {
                Categoria categoria = Categoria.builder()
                        .nombre("Shonen")
                        .build();
                categoriaRepository.save(categoria);
            }

            if (mangaRepository.count() == 0) {
                Manga manga = Manga.builder()
                        .nombre("Naruto")
                        .precio(999L)
                        .stock(100L)
                        .build();
                mangaRepository.save(manga);
            }
        };
    }
}
