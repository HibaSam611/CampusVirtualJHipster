package com.app.campusvirtual.service.mapper;

import com.app.campusvirtual.domain.Chat;
import com.app.campusvirtual.domain.Curso;
import com.app.campusvirtual.domain.User;
import com.app.campusvirtual.service.dto.ChatDTO;
import com.app.campusvirtual.service.dto.CursoDTO;
import com.app.campusvirtual.service.dto.UserDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Chat} and its DTO {@link ChatDTO}.
 */
@Mapper(componentModel = "spring")
public interface ChatMapper extends EntityMapper<ChatDTO, Chat> {
    @Mapping(target = "curso", source = "curso", qualifiedByName = "cursoNombre")
    @Mapping(target = "admin", source = "admin", qualifiedByName = "userLogin")
    @Mapping(target = "usuarioses", source = "usuarioses", qualifiedByName = "userLoginSet")
    ChatDTO toDto(Chat s);

    @Mapping(target = "removeUsuarios", ignore = true)
    Chat toEntity(ChatDTO chatDTO);

    @Named("cursoNombre")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nombre", source = "nombre")
    CursoDTO toDtoCursoNombre(Curso curso);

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
