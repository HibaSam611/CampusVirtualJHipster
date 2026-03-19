package com.app.campusvirtual.service.mapper;

import com.app.campusvirtual.domain.Material;
import com.app.campusvirtual.domain.Tema;
import com.app.campusvirtual.service.dto.MaterialDTO;
import com.app.campusvirtual.service.dto.TemaDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Material} and its DTO {@link MaterialDTO}.
 */
@Mapper(componentModel = "spring")
public interface MaterialMapper extends EntityMapper<MaterialDTO, Material> {
    @Mapping(target = "tema", source = "tema", qualifiedByName = "temaTitulo")
    MaterialDTO toDto(Material s);

    @Named("temaTitulo")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "titulo", source = "titulo")
    TemaDTO toDtoTemaTitulo(Tema tema);
}
