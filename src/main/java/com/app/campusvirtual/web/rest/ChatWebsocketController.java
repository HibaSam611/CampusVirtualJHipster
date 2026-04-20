package com.app.campusvirtual.web.rest;

import com.app.campusvirtual.repository.UserRepository;
import com.app.campusvirtual.service.MensajeService;
import com.app.campusvirtual.service.dto.MensajeDTO;
import com.app.campusvirtual.service.dto.UserDTO;
import java.security.Principal;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Controller;

@Controller
public class ChatWebsocketController {

    private static final Logger LOG = LoggerFactory.getLogger(ChatWebsocketController.class);

    private final MensajeService mensajeService;
    private final SimpMessageSendingOperations messagingTemplate;
    private final UserRepository userRepository;

    public ChatWebsocketController(
        MensajeService mensajeService,
        SimpMessageSendingOperations messagingTemplate,
        UserRepository userRepository
    ) {
        this.mensajeService = mensajeService;
        this.messagingTemplate = messagingTemplate;
        this.userRepository = userRepository;
    }

    /**
     * Recibe mensajes enviados a /topic/chat/{chatId}/send
     * Y los reenvía a todos los suscritos a /topic/chat/{chatId}
     */
    @MessageMapping("/chat/{chatId}")
    public void sendPrivateMessage(@DestinationVariable Long chatId, @Payload MensajeDTO mensajeDTO, Principal principal) {
        LOG.debug("Mensaje recibido por WebSocket para el chat {}", chatId);

        // Verificar que el usuario está autenticado
        if (principal == null || principal.getName() == null) {
            LOG.warn("Intento de enviar mensaje WebSocket sin autenticación");
            return;
        }

        // Forzar el creador al usuario autenticado (ignorar lo que envíe el cliente)
        String login = principal.getName();
        com.app.campusvirtual.domain.User user = userRepository.findOneByLogin(login).orElse(null);
        if (user == null) {
            LOG.warn("Usuario WebSocket no encontrado: {}", login);
            return;
        }

        mensajeDTO.setCreador(new UserDTO(user));
        mensajeDTO.setFechaEnvio(Instant.now());
        mensajeDTO.setLeido(false);

        // Guardamos en la base de datos
        MensajeDTO result = mensajeService.save(mensajeDTO);

        // Lo difundimos a través del broker
        messagingTemplate.convertAndSend("/topic/chat/" + chatId, result);
    }
}
