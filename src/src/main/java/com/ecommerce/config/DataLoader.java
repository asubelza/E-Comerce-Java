package com.ecommerce.config;

import java.util.Arrays;
import java.util.List;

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

import lombok.extern.slf4j.Slf4j;

@Configuration
@Profile("!test")
@Slf4j
public class DataLoader {

    @Bean
    CommandLineRunner initDatabase(
            UserRepository userRepository,
            ClienteRepository clienteRepository,
            CategoriaRepository categoriaRepository,
            MangaRepository mangaRepository,
            PasswordEncoder passwordEncoder) {
        
        return args -> {
            if (userRepository.count() > 0) {
                log.info("Database already initialized, skipping data loader");
                return;
            }

            log.info("Loading initial data...");

            User admin = User.builder()
                    .username("admin")
                    .email("admin@ecommerce.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(User.Role.ROLE_ADMIN)
                    .enabled(true)
                    .accountNonExpired(true)
                    .accountNonLocked(true)
                    .credentialsNonExpired(true)
                    .build();
            userRepository.save(admin);
            log.info("Created admin user: admin/admin123");

            User user1 = User.builder()
                    .username("juanperez")
                    .email("juan.perez@email.com")
                    .password(passwordEncoder.encode("user123"))
                    .role(User.Role.ROLE_USER)
                    .enabled(true)
                    .accountNonExpired(true)
                    .accountNonLocked(true)
                    .credentialsNonExpired(true)
                    .build();
            userRepository.save(user1);
            log.info("Created user: juanperez/user123");

            List<Categoria> categorias = Arrays.asList(
                    Categoria.builder().nombre("Shonen").build(),
                    Categoria.builder().nombre("Seinen").build(),
                    Categoria.builder().nombre("Shojo").build(),
                    Categoria.builder().nombre("Kodomo").build(),
                    Categoria.builder().nombre("Isekai").build(),
                    Categoria.builder().nombre("Mecha").build(),
                    Categoria.builder().nombre(" slice-of-life").build()
            );
            categoriaRepository.saveAll(categorias);
            log.info("Created {} categorias", categorias.size());

            Manga manga1 = Manga.builder()
                    .nombre("One Piece")
                    .precio(1299L)
                    .stock(500L)
                    .categoria(categorias.get(0))
                    .build();
            mangaRepository.save(manga1);

            Manga manga2 = Manga.builder()
                    .nombre("Naruto")
                    .precio(999L)
                    .stock(300L)
                    .categoria(categorias.get(0))
                    .build();
            mangaRepository.save(manga2);

            Manga manga3 = Manga.builder()
                    .nombre("Attack on Titan")
                    .precio(1199L)
                    .stock(200L)
                    .categoria(categorias.get(1))
                    .build();
            mangaRepository.save(manga3);

            Manga manga4 = Manga.builder()
                    .nombre("Sword Art Online")
                    .precio(899L)
                    .stock(150L)
                    .categoria(categorias.get(4))
                    .build();
            mangaRepository.save(manga4);

            Manga manga5 = Manga.builder()
                    .nombre("Evangelion")
                    .precio(1499L)
                    .stock(80L)
                    .categoria(categorias.get(5))
                    .build();
            mangaRepository.save(manga5);

            Manga manga6 = Manga.builder()
                    .nombre("Dragon Ball Super")
                    .precio(1099L)
                    .stock(400L)
                    .categoria(categorias.get(0))
                    .build();
            mangaRepository.save(manga6);

            Manga manga7 = Manga.builder()
                    .nombre("My Hero Academia")
                    .precio(899L)
                    .stock(250L)
                    .categoria(categorias.get(0))
                    .build();
            mangaRepository.save(manga7);

            Manga manga8 = Manga.builder()
                    .nombre("Chainsaw Man")
                    .precio(799L)
                    .stock(180L)
                    .categoria(categorias.get(1))
                    .build();
            mangaRepository.save(manga8);

            log.info("Created {} mangas", 8);

            Cliente cliente1 = Cliente.builder()
                    .nombre("Carlos")
                    .apellido("Rodriguez")
                    .dni(12345678)
                    .membresia("Oro")
                    .edad(28)
                    .build();
            clienteRepository.save(cliente1);

            Cliente cliente2 = Cliente.builder()
                    .nombre("Maria")
                    .apellido("Garcia")
                    .dni(87654321)
                    .membresia("Plata")
                    .edad(35)
                    .build();
            clienteRepository.save(cliente2);

            Cliente cliente3 = Cliente.builder()
                    .nombre("Pedro")
                    .apellido("Martinez")
                    .dni(11223344)
                    .membresia("Bronce")
                    .edad(22)
                    .build();
            clienteRepository.save(cliente3);

            log.info("Created {} clientes", 3);

            cliente1.getMangas().add(manga1);
            cliente1.getMangas().add(manga2);
            cliente1.getMangas().add(manga6);
            manga1.getClientes().add(cliente1);
            manga2.getClientes().add(cliente1);
            manga6.getClientes().add(cliente1);
            clienteRepository.save(cliente1);
            mangaRepository.saveAll(Arrays.asList(manga1, manga2, manga6));

            cliente2.getMangas().add(manga3);
            cliente2.getMangas().add(manga4);
            cliente2.getMangas().add(manga5);
            manga3.getClientes().add(cliente2);
            manga4.getClientes().add(cliente2);
            manga5.getClientes().add(cliente2);
            clienteRepository.save(cliente2);
            mangaRepository.saveAll(Arrays.asList(manga3, manga4, manga5));

            log.info("Asignado mangas a clientes");

            log.info("=================================");
            log.info("DATABASE INITIALIZED SUCCESSFULLY");
            log.info("=================================");
            log.info("Users:");
            log.info("  - admin / admin123 (ROLE_ADMIN)");
            log.info("  - juanperez / user123 (ROLE_USER)");
            log.info("=================================");
        };
    }
}
