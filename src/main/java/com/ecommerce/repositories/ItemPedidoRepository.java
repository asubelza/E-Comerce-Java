package com.ecommerce.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.models.ItemPedido;


public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Long> {
}
