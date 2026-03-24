package com.ecommerce.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import com.ecommerce.dto.response.PedidoResponseDTO.ItemPedidoResponseDTO;
import com.ecommerce.models.ItemPedido;

@Mapper(componentModel = "spring")
public interface ItemPedidoMapper {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "mangaNombre", expression = "java(item.getManga() != null ? item.getManga().getNombre() : null)")
    @Mapping(target = "cantidad", source = "cantidad")
    @Mapping(target = "precioUnitario", source = "precioUnitario")
    @Mapping(target = "subtotal", expression = "java(item.getPrecioUnitario() * item.getCantidad())")
    ItemPedidoResponseDTO toResponseDTO(ItemPedido item);
}
