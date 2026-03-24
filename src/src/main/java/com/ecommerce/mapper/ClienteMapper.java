package com.ecommerce.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.ecommerce.dto.response.ClienteResponseDTO;
import com.ecommerce.models.Cliente;

@Mapper(componentModel = "spring")
public interface ClienteMapper {

    @Mapping(target = "cantidadMangas", expression = "java(cliente.getMangas() != null ? cliente.getMangas().size() : 0)")
    ClienteResponseDTO toResponseDTO(Cliente cliente);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "mangas", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Cliente toEntity(ClienteResponseDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "mangas", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Cliente updateEntity(ClienteResponseDTO dto, @MappingTarget Cliente cliente);
}
