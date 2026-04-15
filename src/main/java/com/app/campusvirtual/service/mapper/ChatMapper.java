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

@Mapper(componentModel = "spring")
public interface ChatMapper extends EntityMapper<ChatDTO, Chat> {
    @Mapping(target = "curso", source = "curso", qualifiedByName = "cursoNombre")
    @Mapping(target = "admin", source = "admin", qualifiedByName = "userLoginWithImage")
    @Mapping(target = "usuarioses", source = "usuarioses", qualifiedByName = "userLoginSetWithImage")
    ChatDTO toDto(Chat s);

    @Mapping(target = "removeUsuarios", ignore = true)
    Chat toEntity(ChatDTO chatDTO);

    @Named("cursoNombre")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nombre", source = "nombre")
    CursoDTO toDtoCursoNombre(Curso curso);

    @Named("userLoginWithImage")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    @Mapping(target = "imageUrl", source = "imageUrl")
    UserDTO toDtoUserLoginWithImage(User user);

    @Named("userLoginSetWithImage")
    default Set<UserDTO> toDtoUserLoginSetWithImage(Set<User> user) {
        return user.stream().map(this::toDtoUserLoginWithImage).collect(Collectors.toSet());
    }
}
