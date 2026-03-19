package com.app.campusvirtual.service.mapper;

import com.app.campusvirtual.domain.Curso;
import com.app.campusvirtual.domain.Tema;
import com.app.campusvirtual.service.dto.CursoDTO;
import com.app.campusvirtual.service.dto.TemaDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Tema} and its DTO {@link TemaDTO}.
 */
@Mapper(componentModel = "spring")
public interface TemaMapper extends EntityMapper<TemaDTO, Tema> {
    @Mapping(target = "curso", source = "curso", qualifiedByName = "cursoNombre")
    TemaDTO toDto(Tema s);

    @Named("cursoNombre")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nombre", source = "nombre")
    CursoDTO toDtoCursoNombre(Curso curso);
}
