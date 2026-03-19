package com.app.campusvirtual.service.mapper;

import com.app.campusvirtual.domain.Tarea;
import com.app.campusvirtual.domain.Tema;
import com.app.campusvirtual.service.dto.TareaDTO;
import com.app.campusvirtual.service.dto.TemaDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Tarea} and its DTO {@link TareaDTO}.
 */
@Mapper(componentModel = "spring")
public interface TareaMapper extends EntityMapper<TareaDTO, Tarea> {
    @Mapping(target = "tema", source = "tema", qualifiedByName = "temaTitulo")
    TareaDTO toDto(Tarea s);

    @Named("temaTitulo")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "titulo", source = "titulo")
    TemaDTO toDtoTemaTitulo(Tema tema);
}
