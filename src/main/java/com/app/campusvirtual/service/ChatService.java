package com.app.campusvirtual.service;

import com.app.campusvirtual.domain.Chat;
import com.app.campusvirtual.repository.ChatRepository;
import com.app.campusvirtual.service.dto.ChatDTO;
import com.app.campusvirtual.service.mapper.ChatMapper;
import java.util.Optional;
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

    public ChatService(ChatRepository chatRepository, ChatMapper chatMapper) {
        this.chatRepository = chatRepository;
        this.chatMapper = chatMapper;
    }

    /**
     * Save a chat.
     *
     * @param chatDTO the entity to save.
     * @return the persisted entity.
     */
    public ChatDTO save(ChatDTO chatDTO) {
        LOG.debug("Request to save Chat : {}", chatDTO);
        Chat chat = chatMapper.toEntity(chatDTO);
        chat = chatRepository.save(chat);
        return chatMapper.toDto(chat);
    }

    /**
     * Update a chat.
     *
     * @param chatDTO the entity to save.
     * @return the persisted entity.
     */
    public ChatDTO update(ChatDTO chatDTO) {
        LOG.debug("Request to update Chat : {}", chatDTO);
        Chat chat = chatMapper.toEntity(chatDTO);
        chat = chatRepository.save(chat);
        return chatMapper.toDto(chat);
    }

    /**
     * Partially update a chat.
     *
     * @param chatDTO the entity to update partially.
     * @return the persisted entity.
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
     *
     * @return the list of entities.
     */
    public Page<ChatDTO> findAllWithEagerRelationships(Pageable pageable) {
        return chatRepository.findAllWithEagerRelationships(pageable).map(chatMapper::toDto);
    }

    /**
     * Get one chat by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ChatDTO> findOne(Long id) {
        LOG.debug("Request to get Chat : {}", id);
        return chatRepository.findOneWithEagerRelationships(id).map(chatMapper::toDto);
    }

    /**
     * Delete the chat by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Chat : {}", id);
        chatRepository.deleteById(id);
    }
}
