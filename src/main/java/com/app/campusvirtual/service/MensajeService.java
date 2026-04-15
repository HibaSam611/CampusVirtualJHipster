package com.app.campusvirtual.service;

import com.app.campusvirtual.domain.Chat;
import com.app.campusvirtual.domain.Mensaje;
import com.app.campusvirtual.domain.User;
import com.app.campusvirtual.repository.ChatRepository;
import com.app.campusvirtual.repository.MensajeRepository;
import com.app.campusvirtual.repository.UserRepository;
import com.app.campusvirtual.service.dto.MensajeDTO;
import com.app.campusvirtual.service.mapper.MensajeMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MensajeService {

    private static final Logger LOG = LoggerFactory.getLogger(MensajeService.class);

    private final MensajeRepository mensajeRepository;
    private final MensajeMapper mensajeMapper;

    private final ChatRepository chatRepository;
    private final UserRepository userRepository;
    private final SimpMessageSendingOperations messagingTemplate;

    public MensajeService(
        MensajeRepository mensajeRepository,
        MensajeMapper mensajeMapper,
        ChatRepository chatRepository,
        UserRepository userRepository,
        SimpMessageSendingOperations messagingTemplate
    ) {
        this.mensajeRepository = mensajeRepository;
        this.mensajeMapper = mensajeMapper;
        this.chatRepository = chatRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public void marcarComoLeidos(Long chatId, String currentUserLogin) {
        LOG.debug("Request to mark messages as read for chat : {}", chatId);
        mensajeRepository.marcarMensajesComoLeidos(chatId, currentUserLogin);
    }

    public MensajeDTO save(MensajeDTO mensajeDTO) {
        LOG.debug("Request to save Mensaje : {}", mensajeDTO);
        Mensaje mensaje = mensajeMapper.toEntity(mensajeDTO);

        if (mensajeDTO.getChat() != null && mensajeDTO.getChat().getId() != null) {
            chatRepository.findById(mensajeDTO.getChat().getId()).ifPresent(mensaje::setChat);
        }
        if (mensajeDTO.getCreador() != null && mensajeDTO.getCreador().getId() != null) {
            userRepository.findById(mensajeDTO.getCreador().getId()).ifPresent(mensaje::setCreador);
        }

        mensaje = mensajeRepository.save(mensaje);

        if (mensaje.getChat() != null) {
            String creadorLogin = mensaje.getCreador() != null ? mensaje.getCreador().getLogin() : "";

            // Avisamos a todos los usuarios invitados a la sala
            if (mensaje.getChat().getUsuarioses() != null) {
                mensaje
                    .getChat()
                    .getUsuarioses()
                    .forEach(u -> {
                        if (!u.getLogin().equals(creadorLogin)) {
                            messagingTemplate.convertAndSend("/topic/notifications/" + u.getLogin(), "NUEVO_MENSAJE");
                        }
                    });
            }
            // Avisamos también al administrador de la sala
            if (mensaje.getChat().getAdmin() != null) {
                String adminLogin = mensaje.getChat().getAdmin().getLogin();
                if (!adminLogin.equals(creadorLogin)) {
                    messagingTemplate.convertAndSend("/topic/notifications/" + adminLogin, "NUEVO_MENSAJE");
                }
            }
        }

        return mensajeMapper.toDto(mensaje);
    }

    public MensajeDTO update(MensajeDTO mensajeDTO) {
        LOG.debug("Request to update Mensaje : {}", mensajeDTO);
        Mensaje mensaje = mensajeMapper.toEntity(mensajeDTO);
        mensaje = mensajeRepository.save(mensaje);
        return mensajeMapper.toDto(mensaje);
    }

    public Optional<MensajeDTO> partialUpdate(MensajeDTO mensajeDTO) {
        LOG.debug("Request to partially update Mensaje : {}", mensajeDTO);

        return mensajeRepository
            .findById(mensajeDTO.getId())
            .map(existingMensaje -> {
                mensajeMapper.partialUpdate(existingMensaje, mensajeDTO);
                return existingMensaje;
            })
            .map(mensajeRepository::save)
            .map(mensajeMapper::toDto);
    }

    public Page<MensajeDTO> findAllWithEagerRelationships(Pageable pageable) {
        return mensajeRepository.findAllWithEagerRelationships(pageable).map(mensajeMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<MensajeDTO> findOne(Long id) {
        LOG.debug("Request to get Mensaje : {}", id);
        return mensajeRepository.findOneWithEagerRelationships(id).map(mensajeMapper::toDto);
    }

    public void delete(Long id) {
        LOG.debug("Request to delete Mensaje : {}", id);
        mensajeRepository.deleteById(id);
    }
}
