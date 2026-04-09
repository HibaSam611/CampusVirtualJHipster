package com.app.campusvirtual.service;

import com.app.campusvirtual.domain.Chat;
import com.app.campusvirtual.domain.User;
import com.app.campusvirtual.repository.ChatRepository;
import com.app.campusvirtual.repository.UserRepository;
import com.app.campusvirtual.service.dto.ChatDTO;
import com.app.campusvirtual.service.dto.UserDTO;
import com.app.campusvirtual.service.mapper.ChatMapper;
import java.time.Instant;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.app.campusvirtual.domain.Chat}.
 */
@Service
@Transactional
public class ChatService {

    private static final Logger LOG = LoggerFactory.getLogger(ChatService.class);

    private final ChatRepository chatRepository;
    private final ChatMapper chatMapper;
    private final UserRepository userRepository; // Inyectamos UserRepository para buscar los objetos User reales

    public ChatService(ChatRepository chatRepository, ChatMapper chatMapper, UserRepository userRepository) {
        this.chatRepository = chatRepository;
        this.chatMapper = chatMapper;
        this.userRepository = userRepository;
    }

    /**
     * Get all the chats filtered by the current security context (Admin or Participant).
     */
    @Transactional(readOnly = true)
    public Page<ChatDTO> findAllFiltered(Pageable pageable) {
        LOG.debug("Request to get all filtered Chats");
        // Llamamos al método filtrado que creamos en el ChatRepository
        return chatRepository.findAllWithEagerRelationships(pageable).map(chatMapper::toDto);
    }

    /**
     * Save a chat.
     */
    public ChatDTO save(ChatDTO chatDTO) {
        LOG.debug("Request to save Chat : {}", chatDTO);
        Chat chat = chatMapper.toEntity(chatDTO);
        chat = chatRepository.save(chat);
        return chatMapper.toDto(chat);
    }

    /**
     * Update a chat.
     */
    public ChatDTO update(ChatDTO chatDTO) {
        LOG.debug("Request to update Chat : {}", chatDTO);
        Chat chat = chatMapper.toEntity(chatDTO);
        chat = chatRepository.save(chat);
        return chatMapper.toDto(chat);
    }

    /**
     * Partially update a chat.
     */
    public Optional<ChatDTO> partialUpdate(ChatDTO chatDTO) {
        LOG.debug("Request to partially update Chat : {}", chatDTO);

        return chatRepository
            .findById(chatDTO.getId())
            .map(existingChat -> {
                chatMapper.partialUpdate(existingChat, chatDTO);
                return existingChat;
            })
            .map(chatRepository::save)
            .map(chatMapper::toDto);
    }

    /**
     * Get all the chats with eager load of many-to-many relationships.
     */
    public Page<ChatDTO> findAllWithEagerRelationships(Pageable pageable) {
        return chatRepository.findAllWithEagerRelationships(pageable).map(chatMapper::toDto);
    }

    /**
     * Get one chat by id.
     */
    @Transactional(readOnly = true)
    public Optional<ChatDTO> findOne(Long id) {
        LOG.debug("Request to get Chat : {}", id);
        return chatRepository.findOneWithEagerRelationships(id).map(chatMapper::toDto);
    }

    /**
     * Delete the chat by id.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Chat : {}", id);
        chatRepository.deleteById(id);
    }

    @Transactional
    public ChatDTO getOrCreatePrivateChat(String currentLogin, String otherLogin) {
        LOG.debug("Request to get or create private chat between {} and {}", currentLogin, otherLogin);

        // 1. Buscamos en los chats existentes del repositorio
        return chatRepository
            .findAllWithEagerRelationships()
            .stream()
            .filter(chat -> chat.getCurso() == null) // Solo chats privados
            .filter(chat -> {
                Set<String> logins = new HashSet<>();
                if (chat.getAdmin() != null) logins.add(chat.getAdmin().getLogin());
                if (chat.getUsuarioses() != null) {
                    logins.addAll(chat.getUsuarioses().stream().map(User::getLogin).collect(Collectors.toSet()));
                }
                return logins.contains(currentLogin) && logins.contains(otherLogin) && logins.size() == 2;
            })
            .map(chatMapper::toDto)
            .findFirst()
            .orElseGet(() -> {
                // 2. Si no existe, preparamos un DTO nuevo
                ChatDTO newChat = new ChatDTO();
                newChat.setNombre(otherLogin); // Ponemos de nombre el login del otro para identificarlo
                newChat.setFechaCreacion(Instant.now());

                // Buscamos los usuarios reales para añadirlos al chat
                userRepository
                    .findOneByLogin(currentLogin)
                    .ifPresent(me -> {
                        newChat.setAdmin(new UserDTO(me));
                    });

                Set<UserDTO> participantes = new HashSet<>();
                userRepository.findOneByLogin(currentLogin).ifPresent(u -> participantes.add(new UserDTO(u)));
                userRepository.findOneByLogin(otherLogin).ifPresent(u -> participantes.add(new UserDTO(u)));

                newChat.setUsuarioses(participantes);
                return newChat;
            });
    }
}
