package com.ecommerce.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.ecommerce.dto.response.CategoriaResponseDTO;
import com.ecommerce.models.Categoria;

@Mapper(componentModel = "spring")
public interface CategoriaMapper {

    @Mapping(target = "cantidadMangas", expression = "java(categoria.getMangas() != null ? categoria.getMangas().size() : 0)")
    CategoriaResponseDTO toResponseDTO(Categoria categoria);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "mangas", ignore = true)
    Categoria toEntity(CategoriaResponseDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "mangas", ignore = true)
    void updateEntity(CategoriaResponseDTO dto, @MappingTarget Categoria categoria);
}
