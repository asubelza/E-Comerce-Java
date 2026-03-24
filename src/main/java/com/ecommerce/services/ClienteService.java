package com.ecommerce.services;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.ecommerce.dto.CompraClienteDTO;
import com.ecommerce.exceptions.ResourceNotFoundException;
import com.ecommerce.interfaces.CrudInterface;
import com.ecommerce.models.Cliente;
import com.ecommerce.models.Manga;
import com.ecommerce.repositories.ClienteRepository;
import com.ecommerce.repositories.MangaRepository;

import jakarta.transaction.Transactional;

@Service
public class ClienteService implements CrudInterface<Cliente, Long> {

    private static final Logger log = LoggerFactory.getLogger(ClienteService.class);

    @Autowired
    private ClienteRepository clienteRepository;
    
    @Autowired
    private MangaRepository mangaRepository;
    
    @Override
    public List<Cliente> findAll() {
        log.debug("Fetching all clientes");
        return clienteRepository.findAll();
    }
    
    public Page<Cliente> findAllPaged(Pageable pageable) {
        log.debug("Fetching clientes with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return clienteRepository.findAll(pageable);
    }

    @Override
    public Cliente findById(Long id) {
        log.debug("Fetching cliente by id: {}", id);
        return clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Cliente not found with id: {}", id);
                    return new ResourceNotFoundException("Cliente no encontrado con ID: " + id);
                });
    }

    @Override
    @Transactional
    public Cliente save(Cliente nuevoCliente) {
        log.info("Creating new cliente: {} {}", nuevoCliente.getNombre(), nuevoCliente.getApellido());
        Cliente saved = clienteRepository.save(nuevoCliente);
        log.info("Cliente created successfully with id: {}", saved.getId());
        return saved;
    }

    @Override
    @Transactional
    public Cliente update(Long id, Cliente clienteActualizado) {
        log.info("Updating cliente with id: {}", id);
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Cliente not found for update with id: {}", id);
                    return new ResourceNotFoundException("Cliente no encontrado con ID: " + id);
                });
        
        if(clienteActualizado.getNombre() != null && !clienteActualizado.getNombre().isEmpty()) {
            cliente.setNombre(clienteActualizado.getNombre());
        }
        if(clienteActualizado.getApellido() != null && !clienteActualizado.getApellido().isEmpty()) {
            cliente.setApellido(clienteActualizado.getApellido());
        }
        if(clienteActualizado.getDni() != 0) {
            cliente.setDni(clienteActualizado.getDni());
        }
        if(clienteActualizado.getMembresia() != null && !clienteActualizado.getMembresia().isEmpty()) {
            cliente.setMembresia(clienteActualizado.getMembresia());
        }
        if(clienteActualizado.getEdad() != 0) {
            cliente.setEdad(clienteActualizado.getEdad());
        }
        
        Cliente updated = clienteRepository.save(cliente);
        log.info("Cliente updated successfully: {}", id);
        return updated;
    }

    @Override
    public void deleteById(Long id) {
        log.warn("Deleting cliente with id: {}", id);
        if(!clienteRepository.existsById(id)) {
            log.warn("Cliente not found for deletion with id: {}", id);
            throw new ResourceNotFoundException("Cliente no encontrado con ID: " + id);
        }
        clienteRepository.deleteById(id);
        log.info("Cliente deleted successfully: {}", id);
    }
    
    @Transactional
    public Cliente compraClienteDeMangas(CompraClienteDTO dto) {
        log.info("Processing manga purchase for cliente id: {} with {} mangas", dto.getClienteId(), dto.getMangaIds().size());
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + dto.getClienteId()));
        
        for (Long mangaId : dto.getMangaIds()) {
            Manga manga = mangaRepository.findById(mangaId)
                    .orElseThrow(() -> new ResourceNotFoundException("Manga no encontrado con ID: " + mangaId));
            
            if(cliente.getMangas().contains(manga)) {
                log.warn("Cliente {} already owns manga {}", dto.getClienteId(), mangaId);
                throw new IllegalStateException("El cliente ya adquirió este producto de ID: " + mangaId);
            }
            cliente.getMangas().add(manga);
            manga.getClientes().add(cliente);
            
            mangaRepository.save(manga);
            log.debug("Manga {} added to cliente {}", mangaId, dto.getClienteId());
        }
        
        Cliente updated = clienteRepository.save(cliente);
        log.info("Manga purchase completed for cliente {}", dto.getClienteId());
        return updated;
    }
}
