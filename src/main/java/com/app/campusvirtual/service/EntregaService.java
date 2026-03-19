package com.app.campusvirtual.service;

import com.app.campusvirtual.domain.Entrega;
import com.app.campusvirtual.repository.EntregaRepository;
import com.app.campusvirtual.service.dto.EntregaDTO;
import com.app.campusvirtual.service.mapper.EntregaMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.app.campusvirtual.domain.Entrega}.
 */
@Service
@Transactional
public class EntregaService {

    private static final Logger LOG = LoggerFactory.getLogger(EntregaService.class);

    private final EntregaRepository entregaRepository;

    private final EntregaMapper entregaMapper;

    public EntregaService(EntregaRepository entregaRepository, EntregaMapper entregaMapper) {
        this.entregaRepository = entregaRepository;
        this.entregaMapper = entregaMapper;
    }

    /**
     * Save a entrega.
     *
     * @param entregaDTO the entity to save.
     * @return the persisted entity.
     */
    public EntregaDTO save(EntregaDTO entregaDTO) {
        LOG.debug("Request to save Entrega : {}", entregaDTO);
        Entrega entrega = entregaMapper.toEntity(entregaDTO);
        entrega = entregaRepository.save(entrega);
        return entregaMapper.toDto(entrega);
    }

    /**
     * Update a entrega.
     *
     * @param entregaDTO the entity to save.
     * @return the persisted entity.
     */
    public EntregaDTO update(EntregaDTO entregaDTO) {
        LOG.debug("Request to update Entrega : {}", entregaDTO);
        Entrega entrega = entregaMapper.toEntity(entregaDTO);
        entrega = entregaRepository.save(entrega);
        return entregaMapper.toDto(entrega);
    }

    /**
     * Partially update a entrega.
     *
     * @param entregaDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<EntregaDTO> partialUpdate(EntregaDTO entregaDTO) {
        LOG.debug("Request to partially update Entrega : {}", entregaDTO);

        return entregaRepository
            .findById(entregaDTO.getId())
            .map(existingEntrega -> {
                entregaMapper.partialUpdate(existingEntrega, entregaDTO);

                return existingEntrega;
            })
            .map(entregaRepository::save)
            .map(entregaMapper::toDto);
    }

    /**
     * Get all the entregas with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<EntregaDTO> findAllWithEagerRelationships(Pageable pageable) {
        return entregaRepository.findAllWithEagerRelationships(pageable).map(entregaMapper::toDto);
    }

    /**
     * Get one entrega by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<EntregaDTO> findOne(Long id) {
        LOG.debug("Request to get Entrega : {}", id);
        return entregaRepository.findOneWithEagerRelationships(id).map(entregaMapper::toDto);
    }

    /**
     * Get all entregas for the current authenticated alumno.
     */
    @Transactional(readOnly = true)
    public Page<EntregaDTO> findByAlumnoLogin(String login, Pageable pageable) {
        LOG.debug("Request to get Entregas for alumno : {}", login);
        return entregaRepository.findByAlumnoLogin(login, pageable).map(entregaMapper::toDto);
    }

    /**
     * Delete the entrega by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Entrega : {}", id);
        entregaRepository.deleteById(id);
    }
}
