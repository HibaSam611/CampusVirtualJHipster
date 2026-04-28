package com.app.campusvirtual.service.mapper;

import com.app.campusvirtual.domain.Curso;
import com.app.campusvirtual.domain.User;
import com.app.campusvirtual.service.dto.CursoDTO;
import com.app.campusvirtual.service.dto.UserDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Curso} and its DTO {@link CursoDTO}.
 */
@Mapper(componentModel = "spring")
public interface CursoMapper extends EntityMapper<CursoDTO, Curso> {
    @Mapping(target = "profesor", source = "profesor", qualifiedByName = "userLogin")
    @Mapping(target = "alumnoses", source = "alumnoses", qualifiedByName = "userLoginSet")
    @Mapping(target = "contrasenaAcceso", ignore = true)
    CursoDTO toDto(Curso s);

    @Mapping(target = "removeAlumnos", ignore = true)
    Curso toEntity(CursoDTO cursoDTO);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("userLoginSet")
    default Set<UserDTO> toDtoUserLoginSet(Set<User> user) {
        return user.stream().map(this::toDtoUserLogin).collect(Collectors.toSet());
    }
}
