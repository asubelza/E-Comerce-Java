package com.ecommerce.services;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.ecommerce.exceptions.ResourceNotFoundException;
import com.ecommerce.interfaces.CrudInterface;
import com.ecommerce.models.Categoria;
import com.ecommerce.models.Manga;
import com.ecommerce.repositories.CategoriaRepository;
import com.ecommerce.repositories.MangaRepository;

import jakarta.transaction.Transactional;

@Service
public class MangaService implements CrudInterface<Manga, Long> {

    private static final Logger log = LoggerFactory.getLogger(MangaService.class);

    @Autowired
    private MangaRepository mangaRepository;
    
    @Autowired
    private CategoriaRepository categoriaRepository;
    
    @Override
    public List<Manga> findAll() {
        log.debug("Fetching all mangas");
        return mangaRepository.findAll();
    }
    
    public Page<Manga> findAllPaged(Pageable pageable) {
        log.debug("Fetching mangas with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return mangaRepository.findAll(pageable);
    }

    @Override
    public Manga findById(Long id) {
        log.debug("Fetching manga by id: {}", id);
        return mangaRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Manga not found with id: {}", id);
                    return new ResourceNotFoundException("Manga no encontrado con ID: " + id);
                });
    }

    @Override
    @Transactional
    public Manga save(Manga nuevoManga) {
        log.info("Creating new manga: {}", nuevoManga.getNombre());
        Manga saved = mangaRepository.save(nuevoManga);
        log.info("Manga created successfully with id: {}", saved.getId());
        return saved;
    }

    @Override
    @Transactional
    public Manga update(Long id, Manga mangaActualizado) {
        log.info("Updating manga with id: {}", id);
        Manga manga = mangaRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Manga not found for update with id: {}", id);
                    return new ResourceNotFoundException("Manga no encontrado con ID: " + id);
                });
        
        if(mangaActualizado.getNombre() != null && !mangaActualizado.getNombre().isEmpty()) {
            manga.setNombre(mangaActualizado.getNombre());
        }
        if(mangaActualizado.getPrecio() != null) {
            manga.setPrecio(mangaActualizado.getPrecio());
        }
        if(mangaActualizado.getStock() != null) {
            manga.setStock(mangaActualizado.getStock());
        }
        
        Manga updated = mangaRepository.save(manga);
        log.info("Manga updated successfully: {}", id);
        return updated;
    }

    @Override
    public void deleteById(Long id) {
        log.warn("Deleting manga with id: {}", id);
        if(!mangaRepository.existsById(id)) {
            log.warn("Manga not found for deletion with id: {}", id);
            throw new ResourceNotFoundException("Manga no encontrado con ID: " + id);
        }
        mangaRepository.deleteById(id);
        log.info("Manga deleted successfully: {}", id);
    }
    
    @Transactional
    public Manga asignarCategoriaAManga(Long mangaId, Long categoriaId) {
        log.info("Assigning categoria {} to manga {}", categoriaId, mangaId);
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + categoriaId));
        Manga manga = mangaRepository.findById(mangaId)
                .orElseThrow(() -> new ResourceNotFoundException("Manga no encontrado con ID: " + mangaId));
        
        if(manga.getCategoria() != null && manga.getCategoria().getId().equals(categoriaId)) {
            log.warn("Manga {} already has categoria {} assigned", mangaId, categoriaId);
            throw new IllegalStateException("El manga ya tiene esta categoría asignada");
        }
        manga.setCategoria(categoria);
        
        Manga updated = mangaRepository.save(manga);
        log.info("Categoria {} assigned to manga {} successfully", categoriaId, mangaId);
        return updated;
    }

}
