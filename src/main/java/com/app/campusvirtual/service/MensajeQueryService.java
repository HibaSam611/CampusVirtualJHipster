package com.app.campusvirtual.service;

import com.app.campusvirtual.domain.*; // for static metamodels
import com.app.campusvirtual.domain.Mensaje;
import com.app.campusvirtual.repository.MensajeRepository;
import com.app.campusvirtual.service.criteria.MensajeCriteria;
import com.app.campusvirtual.service.dto.MensajeDTO;
import com.app.campusvirtual.service.mapper.MensajeMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Mensaje} entities in the database.
 * The main input is a {@link MensajeCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link MensajeDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class MensajeQueryService extends QueryService<Mensaje> {

    private static final Logger LOG = LoggerFactory.getLogger(MensajeQueryService.class);

    private final MensajeRepository mensajeRepository;

    private final MensajeMapper mensajeMapper;

    public MensajeQueryService(MensajeRepository mensajeRepository, MensajeMapper mensajeMapper) {
        this.mensajeRepository = mensajeRepository;
        this.mensajeMapper = mensajeMapper;
    }

    /**
     * Return a {@link Page} of {@link MensajeDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<MensajeDTO> findByCriteria(MensajeCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Mensaje> specification = createSpecification(criteria);
        return mensajeRepository.findAll(specification, page).map(mensajeMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(MensajeCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Mensaje> specification = createSpecification(criteria);
        return mensajeRepository.count(specification);
    }

    /**
     * Function to convert {@link MensajeCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Mensaje> createSpecification(MensajeCriteria criteria) {
        Specification<Mensaje> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                buildRangeSpecification(criteria.getId(), Mensaje_.id),
                buildStringSpecification(criteria.getContenido(), Mensaje_.contenido),
                buildRangeSpecification(criteria.getFechaEnvio(), Mensaje_.fechaEnvio),
                buildSpecification(criteria.getLeido(), Mensaje_.leido),
                buildSpecification(criteria.getChatId(), root -> root.join(Mensaje_.chat, JoinType.LEFT).get(Chat_.id)),
                buildSpecification(criteria.getCreadorId(), root -> root.join(Mensaje_.creador, JoinType.LEFT).get(User_.id))
            );
        }
        return specification;
    }
}
