package com.app.campusvirtual.service.mapper;

import com.app.campusvirtual.domain.Chat;
import com.app.campusvirtual.domain.Mensaje;
import com.app.campusvirtual.domain.User;
import com.app.campusvirtual.service.dto.ChatDTO;
import com.app.campusvirtual.service.dto.MensajeDTO;
import com.app.campusvirtual.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Mensaje} and its DTO {@link MensajeDTO}.
 */
@Mapper(componentModel = "spring")
public interface MensajeMapper extends EntityMapper<MensajeDTO, Mensaje> {
    @Mapping(target = "chat", source = "chat", qualifiedByName = "chatId")
    @Mapping(target = "creador", source = "creador", qualifiedByName = "userLogin")
    MensajeDTO toDto(Mensaje s);

    @Named("chatId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ChatDTO toDtoChatId(Chat chat);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
