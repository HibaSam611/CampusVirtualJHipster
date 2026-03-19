package com.app.campusvirtual.service;

import com.app.campusvirtual.domain.*; // for static metamodels
import com.app.campusvirtual.domain.Tema;
import com.app.campusvirtual.repository.TemaRepository;
import com.app.campusvirtual.service.criteria.TemaCriteria;
import com.app.campusvirtual.service.dto.TemaDTO;
import com.app.campusvirtual.service.mapper.TemaMapper;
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
 * Service for executing complex queries for {@link Tema} entities in the database.
 * The main input is a {@link TemaCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link TemaDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class TemaQueryService extends QueryService<Tema> {

    private static final Logger LOG = LoggerFactory.getLogger(TemaQueryService.class);

    private final TemaRepository temaRepository;

    private final TemaMapper temaMapper;

    public TemaQueryService(TemaRepository temaRepository, TemaMapper temaMapper) {
        this.temaRepository = temaRepository;
        this.temaMapper = temaMapper;
    }

    /**
     * Return a {@link Page} of {@link TemaDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<TemaDTO> findByCriteria(TemaCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Tema> specification = createSpecification(criteria);
        return temaRepository.findAll(specification, page).map(temaMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(TemaCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Tema> specification = createSpecification(criteria);
        return temaRepository.count(specification);
    }

    /**
     * Function to convert {@link TemaCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Tema> createSpecification(TemaCriteria criteria) {
        Specification<Tema> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                buildRangeSpecification(criteria.getId(), Tema_.id),
                buildStringSpecification(criteria.getTitulo(), Tema_.titulo),
                buildRangeSpecification(criteria.getOrden(), Tema_.orden),
                buildSpecification(criteria.getCursoId(), root -> root.join(Tema_.curso, JoinType.LEFT).get(Curso_.id))
            );
        }
        return specification;
    }
}
