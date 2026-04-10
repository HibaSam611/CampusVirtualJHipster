package com.app.campusvirtual.service;

import com.app.campusvirtual.domain.Mensaje;
import com.app.campusvirtual.repository.MensajeRepository;
import com.app.campusvirtual.service.dto.MensajeDTO;
import com.app.campusvirtual.service.mapper.MensajeMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.app.campusvirtual.domain.Mensaje}.
 */
@Service
@Transactional
public class MensajeService {

    private static final Logger LOG = LoggerFactory.getLogger(MensajeService.class);

    private final MensajeRepository mensajeRepository;

    private final MensajeMapper mensajeMapper;

    public MensajeService(MensajeRepository mensajeRepository, MensajeMapper mensajeMapper) {
        this.mensajeRepository = mensajeRepository;
        this.mensajeMapper = mensajeMapper;
    }

    /**
     * Marcar como leídos los mensajes de un chat que no pertenecen al usuario actual.
     *
     * @param chatId el ID del chat.
     * @param currentUserLogin el login del usuario que está leyendo.
     */
    public void marcarComoLeidos(Long chatId, String currentUserLogin) {
        LOG.debug("Request to mark messages as read for chat : {}", chatId);
        mensajeRepository.marcarMensajesComoLeidos(chatId, currentUserLogin);
    }

    /**
     * Save a mensaje.
     *
     * @param mensajeDTO the entity to save.
     * @return the persisted entity.
     */
    public MensajeDTO save(MensajeDTO mensajeDTO) {
        LOG.debug("Request to save Mensaje : {}", mensajeDTO);
        Mensaje mensaje = mensajeMapper.toEntity(mensajeDTO);
        mensaje = mensajeRepository.save(mensaje);
        return mensajeMapper.toDto(mensaje);
    }

    /**
     * Update a mensaje.
     *
     * @param mensajeDTO the entity to save.
     * @return the persisted entity.
     */
    public MensajeDTO update(MensajeDTO mensajeDTO) {
        LOG.debug("Request to update Mensaje : {}", mensajeDTO);
        Mensaje mensaje = mensajeMapper.toEntity(mensajeDTO);
        mensaje = mensajeRepository.save(mensaje);
        return mensajeMapper.toDto(mensaje);
    }

    /**
     * Partially update a mensaje.
     *
     * @param mensajeDTO the entity to update partially.
     * @return the persisted entity.
     */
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

    /**
     * Get all the mensajes with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<MensajeDTO> findAllWithEagerRelationships(Pageable pageable) {
        return mensajeRepository.findAllWithEagerRelationships(pageable).map(mensajeMapper::toDto);
    }

    /**
     * Get one mensaje by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<MensajeDTO> findOne(Long id) {
        LOG.debug("Request to get Mensaje : {}", id);
        return mensajeRepository.findOneWithEagerRelationships(id).map(mensajeMapper::toDto);
    }

    /**
     * Delete the mensaje by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Mensaje : {}", id);
        mensajeRepository.deleteById(id);
    }
}
