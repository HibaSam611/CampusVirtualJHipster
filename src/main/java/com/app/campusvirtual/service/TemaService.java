package com.app.campusvirtual.service;

import com.app.campusvirtual.domain.Tema;
import com.app.campusvirtual.repository.TemaRepository;
import com.app.campusvirtual.service.dto.TemaDTO;
import com.app.campusvirtual.service.mapper.TemaMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.app.campusvirtual.domain.Tema}.
 */
@Service
@Transactional
public class TemaService {

    private static final Logger LOG = LoggerFactory.getLogger(TemaService.class);

    private final TemaRepository temaRepository;

    private final TemaMapper temaMapper;

    public TemaService(TemaRepository temaRepository, TemaMapper temaMapper) {
        this.temaRepository = temaRepository;
        this.temaMapper = temaMapper;
    }

    /**
     * Save a tema.
     *
     * @param temaDTO the entity to save.
     * @return the persisted entity.
     */
    public TemaDTO save(TemaDTO temaDTO) {
        LOG.debug("Request to save Tema : {}", temaDTO);
        Tema tema = temaMapper.toEntity(temaDTO);
        tema = temaRepository.save(tema);
        return temaMapper.toDto(tema);
    }

    /**
     * Update a tema.
     *
     * @param temaDTO the entity to save.
     * @return the persisted entity.
     */
    public TemaDTO update(TemaDTO temaDTO) {
        LOG.debug("Request to update Tema : {}", temaDTO);
        Tema tema = temaMapper.toEntity(temaDTO);
        tema = temaRepository.save(tema);
        return temaMapper.toDto(tema);
    }

    /**
     * Partially update a tema.
     *
     * @param temaDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<TemaDTO> partialUpdate(TemaDTO temaDTO) {
        LOG.debug("Request to partially update Tema : {}", temaDTO);

        return temaRepository
            .findById(temaDTO.getId())
            .map(existingTema -> {
                temaMapper.partialUpdate(existingTema, temaDTO);

                return existingTema;
            })
            .map(temaRepository::save)
            .map(temaMapper::toDto);
    }

    /**
     * Get all the temas with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<TemaDTO> findAllWithEagerRelationships(Pageable pageable) {
        return temaRepository.findAllWithEagerRelationships(pageable).map(temaMapper::toDto);
    }

    /**
     * Get one tema by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<TemaDTO> findOne(Long id) {
        LOG.debug("Request to get Tema : {}", id);
        return temaRepository.findOneWithEagerRelationships(id).map(temaMapper::toDto);
    }

    /**
     * Delete the tema by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Tema : {}", id);
        temaRepository.deleteById(id);
    }
}
