package com.ecommerce.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.ecommerce.dto.response.PedidoResponseDTO;
import com.ecommerce.models.Pedido;

@Mapper(componentModel = "spring", uses = ItemPedidoMapper.class)
public interface PedidoMapper {

    @Mapping(target = "clienteNombre", expression = "java(pedido.getCliente() != null ? pedido.getCliente().getNombre() + \" \" + pedido.getCliente().getApellido() : null)")
    @Mapping(target = "clienteId", expression = "java(pedido.getCliente() != null ? pedido.getCliente().getId() : null)")
    @Mapping(target = "totalItems", expression = "java(pedido.getItems() != null ? pedido.getItems().size() : 0)")
    @Mapping(target = "montoTotal", expression = "java(calcularMontoTotal(pedido))")
    PedidoResponseDTO toResponseDTO(Pedido pedido);

    List<PedidoResponseDTO> toResponseDTOList(List<Pedido> pedidos);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cliente", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    Pedido toEntity(PedidoResponseDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cliente", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    void updateEntity(PedidoResponseDTO dto, @MappingTarget Pedido pedido);

    default Long calcularMontoTotal(Pedido pedido) {
        if (pedido.getItems() == null || pedido.getItems().isEmpty()) {
            return 0L;
        }
        return pedido.getItems().stream()
                .mapToLong(item -> item.getPrecioUnitario() * item.getCantidad())
                .sum();
    }
}
