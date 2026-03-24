package com.ecommerce.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.ecommerce.dto.PedidoRequestDTO;
import com.ecommerce.exceptions.ResourceNotFoundException;
import com.ecommerce.models.Cliente;
import com.ecommerce.models.ItemPedido;
import com.ecommerce.models.Manga;
import com.ecommerce.models.Pedido;
import com.ecommerce.repositories.ClienteRepository;
import com.ecommerce.repositories.MangaRepository;
import com.ecommerce.repositories.PedidoRepository;

import jakarta.transaction.Transactional;

@Service
public class PedidoService {

	@Autowired
	private PedidoRepository pedidoRepository;

	@Autowired
	private ClienteRepository clienteRepository;

	@Autowired
	private MangaRepository mangaRepository;

	@Transactional
	public Pedido crearPedido(PedidoRequestDTO dto) {
		Cliente cliente = clienteRepository.findById(dto.getClienteId())
				.orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + dto.getClienteId()));

		Pedido pedido = new Pedido();
		pedido.setCliente(cliente);
		pedido.setFechaCreacion(LocalDateTime.now());
		pedido.setEstado("pendiente");

		List<ItemPedido> items = dto.getItems().stream().map(itemDto -> {
			Manga manga = mangaRepository.findById(itemDto.getMangaId())
					.orElseThrow(() -> new ResourceNotFoundException("Manga no encontrado con ID: " + itemDto.getMangaId()));

			if (manga.getStock() < itemDto.getCantidad()) {
				throw new IllegalStateException("Stock insuficiente para el manga: " + manga.getNombre());
			}

			manga.setStock(manga.getStock() - itemDto.getCantidad());
			mangaRepository.save(manga);

			ItemPedido item = new ItemPedido();
			item.setManga(manga);
			item.setCantidad(itemDto.getCantidad());
			item.setPrecioUnitario(manga.getPrecio());
			item.setPedido(pedido);

			return item;
		}).collect(Collectors.toList());

		pedido.setItems(items);
		return pedidoRepository.save(pedido);
	}

	public List<Pedido> obtenerTodosLosPedidos() {
		return pedidoRepository.findAll();
	}
	
	public Page<Pedido> findAllPaged(Pageable pageable) {
		return pedidoRepository.findAll(pageable);
	}

	public Pedido obtenerPedidoPorId(Long id) {
		return pedidoRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con ID: " + id));
	}

	public List<Pedido> obtenerPedidosPorCliente(Long clienteId) {
		if (!clienteRepository.existsById(clienteId)) {
			throw new ResourceNotFoundException("Cliente no encontrado con ID: " + clienteId);
		}
		return pedidoRepository.findByClienteId(clienteId);
	}
}
