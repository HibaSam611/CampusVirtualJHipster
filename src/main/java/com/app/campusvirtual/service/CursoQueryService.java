package com.app.campusvirtual.service;

import com.app.campusvirtual.domain.*;
import com.app.campusvirtual.domain.Curso;
import com.app.campusvirtual.repository.CursoRepository;
import com.app.campusvirtual.service.criteria.CursoCriteria;
import com.app.campusvirtual.service.dto.CursoDTO;
import com.app.campusvirtual.service.mapper.CursoMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

@Service
@Transactional(readOnly = true)
public class CursoQueryService extends QueryService<Curso> {

    private static final Logger LOG = LoggerFactory.getLogger(CursoQueryService.class);
    private final CursoRepository cursoRepository;
    private final CursoMapper cursoMapper;

    public CursoQueryService(CursoRepository cursoRepository, CursoMapper cursoMapper) {
        this.cursoRepository = cursoRepository;
        this.cursoMapper = cursoMapper;
    }

    @Transactional(readOnly = true)
    public Page<CursoDTO> findByCriteria(CursoCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Curso> specification = createSpecification(criteria);
        return cursoRepository.fetchBagRelationships(cursoRepository.findAll(specification, page)).map(cursoMapper::toDto);
    }

    // --- NUEVOS MÉTODOS PARA TU BUSCADOR ---

    @Transactional(readOnly = true)
    public Page<CursoDTO> findMisCursosByCriteria(String login, CursoCriteria criteria, Pageable page) {
        LOG.debug("find mis cursos by criteria for user: {}", login);
        Specification<Curso> specification = createSpecification(criteria);

        // Filtramos para que solo salgan los cursos donde YO soy el profesor
        specification = specification.and((root, query, cb) -> cb.equal(root.get(Curso_.profesor).get(User_.login), login));

        return cursoRepository.findAll(specification, page).map(cursoMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<CursoDTO> findMiMochilaByCriteria(String login, CursoCriteria criteria, Pageable page) {
        LOG.debug("find mi mochila by criteria for user: {}", login);
        Specification<Curso> specification = createSpecification(criteria);

        // Filtramos para que solo salgan los cursos donde YO estoy inscrito como alumno
        specification = specification.and((root, query, cb) ->
            cb.equal(root.join(Curso_.alumnoses, JoinType.LEFT).get(User_.login), login)
        );

        return cursoRepository.findAll(specification, page).map(cursoMapper::toDto);
    }

    @Transactional(readOnly = true)
    public long countByCriteria(CursoCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Curso> specification = createSpecification(criteria);
        return cursoRepository.count(specification);
    }

    protected Specification<Curso> createSpecification(CursoCriteria criteria) {
        Specification<Curso> specification = Specification.unrestricted();
        if (criteria != null) {
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                buildRangeSpecification(criteria.getId(), Curso_.id),
                buildStringSpecification(criteria.getNombre(), Curso_.nombre),
                buildStringSpecification(criteria.getDescripcion(), Curso_.descripcion),
                buildSpecification(criteria.getEsPublico(), Curso_.esPublico),
                buildStringSpecification(criteria.getContrasenaAcceso(), Curso_.contrasenaAcceso),
                buildRangeSpecification(criteria.getFechaCreacion(), Curso_.fechaCreacion),
                buildSpecification(criteria.getProfesorId(), root -> root.join(Curso_.profesor, JoinType.LEFT).get(User_.id)),
                buildSpecification(criteria.getAlumnosId(), root -> root.join(Curso_.alumnoses, JoinType.LEFT).get(User_.id))
            );
        }
        return specification;
    }
}
