package com.app.campusvirtual.web.rest;

import com.app.campusvirtual.service.MensajeService;
import com.app.campusvirtual.service.dto.MensajeDTO;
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

    public ChatWebsocketController(MensajeService mensajeService, SimpMessageSendingOperations messagingTemplate) {
        this.mensajeService = mensajeService;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Recibe mensajes enviados a /topic/chat/{chatId}/send
     * Y los reenvía a todos los suscritos a /topic/chat/{chatId}
     */
    @MessageMapping("/chat/{chatId}")
    public void sendPrivateMessage(@DestinationVariable Long chatId, @Payload MensajeDTO mensajeDTO) {
        LOG.debug("Mensaje recibido por WebSocket para el chat {}: {}", chatId, mensajeDTO.getContenido());

        // 1. Aseguramos datos mínimos
        mensajeDTO.setFechaEnvio(Instant.now());
        mensajeDTO.setLeido(false);

        // 2. Guardamos en la base de datos (Persistencia)
        MensajeDTO result = mensajeService.save(mensajeDTO);

        // 3. Lo difundimos a través del broker
        // Los clientes en Angular estarán escuchando en "/topic/chat/" + chatId
        messagingTemplate.convertAndSend("/topic/chat/" + chatId, result);
    }
}
