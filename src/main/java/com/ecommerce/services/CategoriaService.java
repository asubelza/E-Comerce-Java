package com.ecommerce.services;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.ecommerce.exceptions.ResourceNotFoundException;
import com.ecommerce.interfaces.CrudInterface;
import com.ecommerce.models.Categoria;
import com.ecommerce.repositories.CategoriaRepository;
import jakarta.transaction.Transactional;

@Service
public class CategoriaService implements CrudInterface<Categoria, Long> {

	@Autowired
	private CategoriaRepository categoriaRepository;
	
	@Override
	public List<Categoria> findAll() {
		return categoriaRepository.findAll();
	}
	
	public Page<Categoria> findAllPaged(Pageable pageable) {
		return categoriaRepository.findAll(pageable);
	}

	@Override
	public Categoria findById(Long id) {
		return categoriaRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + id));
	}

	@Override
	@Transactional
	public Categoria save(Categoria nuevaCategoria) {
		return categoriaRepository.save(nuevaCategoria);
	}

	@Override
	@Transactional
	public Categoria update(Long id, Categoria categoriaActualizada) {
		Categoria categoria = categoriaRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + id));
		
		if(categoriaActualizada.getNombre() != null && !categoriaActualizada.getNombre().isEmpty()) {
		categoria.setNombre(categoriaActualizada.getNombre());
		}
		
		return categoriaRepository.save(categoria);
	}

	@Override
	public void deleteById(Long id) {
		if(!categoriaRepository.existsById(id)) {
			throw new ResourceNotFoundException("Categoría no encontrada con ID: " + id);
		}
		categoriaRepository.deleteById(id);
	}


}
