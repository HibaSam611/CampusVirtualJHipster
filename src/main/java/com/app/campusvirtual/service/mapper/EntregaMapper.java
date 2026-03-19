package com.app.campusvirtual.service.mapper;

import com.app.campusvirtual.domain.Entrega;
import com.app.campusvirtual.domain.Tarea;
import com.app.campusvirtual.domain.User;
import com.app.campusvirtual.service.dto.EntregaDTO;
import com.app.campusvirtual.service.dto.TareaDTO;
import com.app.campusvirtual.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Entrega} and its DTO {@link EntregaDTO}.
 */
@Mapper(componentModel = "spring")
public interface EntregaMapper extends EntityMapper<EntregaDTO, Entrega> {
    @Mapping(target = "tarea", source = "tarea", qualifiedByName = "tareaTitulo")
    @Mapping(target = "alumno", source = "alumno", qualifiedByName = "userLogin")
    EntregaDTO toDto(Entrega s);

    @Named("tareaTitulo")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "titulo", source = "titulo")
    TareaDTO toDtoTareaTitulo(Tarea tarea);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
