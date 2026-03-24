package com.ecommerce.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.ecommerce.dto.response.MangaResponseDTO;
import com.ecommerce.models.Manga;

@Mapper(componentModel = "spring")
public interface MangaMapper {

    @Mapping(target = "categoriaNombre", expression = "java(manga.getCategoria() != null ? manga.getCategoria().getNombre() : null)")
    @Mapping(target = "cantidadClientes", expression = "java(manga.getClientes() != null ? manga.getClientes().size() : 0)")
    MangaResponseDTO toResponseDTO(Manga manga);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "clientes", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    Manga toEntity(MangaResponseDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "clientes", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    void updateEntity(MangaResponseDTO dto, @MappingTarget Manga manga);
}
