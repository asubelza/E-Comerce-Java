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
import com.ecommerce.models.Cliente;
import com.ecommerce.models.Manga;
import com.ecommerce.repositories.ClienteRepository;
import com.ecommerce.repositories.MangaRepository;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private MangaRepository mangaRepository;

    @InjectMocks
    private ClienteService clienteService;

    private Cliente cliente;

    @BeforeEach
    void setUp() {
        cliente = Cliente.builder()
                .id(1L)
                .nombre("Juan")
                .apellido("Perez")
                .dni(12345678)
                .membresia("Gold")
                .edad(30)
                .build();
    }

    @Test
    @DisplayName("Debe retornar todos los clientes")
    void findAll_ShouldReturnAllClientes() {
        Cliente cliente2 = Cliente.builder()
                .id(2L)
                .nombre("Maria")
                .apellido("Garcia")
                .dni(87654321)
                .membresia("Silver")
                .edad(25)
                .build();
        when(clienteRepository.findAll()).thenReturn(Arrays.asList(cliente, cliente2));

        List<Cliente> result = clienteService.findAll();

        assertEquals(2, result.size());
        verify(clienteRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Debe retornar cliente por ID")
    void findById_ShouldReturnCliente_WhenExists() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        Cliente result = clienteService.findById(1L);

        assertNotNull(result);
        assertEquals("Juan", result.getNombre());
        verify(clienteRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Debe lanzar ResourceNotFoundException cuando no existe")
    void findById_ShouldThrowException_WhenNotFound() {
        when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> clienteService.findById(999L));
    }

    @Test
    @DisplayName("Debe guardar un cliente correctamente")
    void save_ShouldPersistCliente() {
        Cliente newCliente = Cliente.builder()
                .nombre("Carlos")
                .apellido("Lopez")
                .dni(11111111)
                .membresia("Bronze")
                .edad(35)
                .build();
        when(clienteRepository.save(any(Cliente.class))).thenReturn(cliente);

        Cliente result = clienteService.save(newCliente);

        assertNotNull(result);
        verify(clienteRepository, times(1)).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Debe actualizar un cliente correctamente")
    void update_ShouldUpdateCliente_WhenExists() {
        Cliente updatedData = Cliente.builder()
                .nombre("Juan Updated")
                .apellido("Perez Updated")
                .membresia("Platinum")
                .build();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(any(Cliente.class))).thenReturn(cliente);

        Cliente result = clienteService.update(1L, updatedData);

        assertNotNull(result);
        verify(clienteRepository, times(1)).findById(1L);
        verify(clienteRepository, times(1)).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Debe lanzar ResourceNotFoundException al actualizar cliente inexistente")
    void update_ShouldThrowException_WhenNotFound() {
        when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> clienteService.update(999L, cliente));
    }

    @Test
    @DisplayName("Debe eliminar un cliente por ID")
    void deleteById_ShouldDelete_WhenExists() {
        when(clienteRepository.existsById(1L)).thenReturn(true);
        doNothing().when(clienteRepository).deleteById(1L);

        assertDoesNotThrow(() -> clienteService.deleteById(1L));
        verify(clienteRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Debe lanzar ResourceNotFoundException al eliminar cliente inexistente")
    void deleteById_ShouldThrowException_WhenNotFound() {
        when(clienteRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> clienteService.deleteById(999L));
    }

    @Test
    @DisplayName("Debe retornar clientes paginados")
    void findAllPaged_ShouldReturnPaginatedClientes() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Cliente> page = new PageImpl<>(Arrays.asList(cliente));
        when(clienteRepository.findAll(pageable)).thenReturn(page);

        Page<Cliente> result = clienteService.findAllPaged(pageable);

        assertEquals(1, result.getTotalElements());
        verify(clienteRepository, times(1)).findAll(pageable);
    }
}
