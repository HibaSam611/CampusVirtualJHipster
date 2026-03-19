package com.app.campusvirtual.service;

import com.app.campusvirtual.domain.*; // for static metamodels
import com.app.campusvirtual.domain.Chat;
import com.app.campusvirtual.repository.ChatRepository;
import com.app.campusvirtual.service.criteria.ChatCriteria;
import com.app.campusvirtual.service.dto.ChatDTO;
import com.app.campusvirtual.service.mapper.ChatMapper;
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
 * Service for executing complex queries for {@link Chat} entities in the database.
 * The main input is a {@link ChatCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link ChatDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ChatQueryService extends QueryService<Chat> {

    private static final Logger LOG = LoggerFactory.getLogger(ChatQueryService.class);

    private final ChatRepository chatRepository;

    private final ChatMapper chatMapper;

    public ChatQueryService(ChatRepository chatRepository, ChatMapper chatMapper) {
        this.chatRepository = chatRepository;
        this.chatMapper = chatMapper;
    }

    /**
     * Return a {@link Page} of {@link ChatDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ChatDTO> findByCriteria(ChatCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Chat> specification = createSpecification(criteria);
        return chatRepository.fetchBagRelationships(chatRepository.findAll(specification, page)).map(chatMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ChatCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Chat> specification = createSpecification(criteria);
        return chatRepository.count(specification);
    }

    /**
     * Function to convert {@link ChatCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Chat> createSpecification(ChatCriteria criteria) {
        Specification<Chat> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                buildRangeSpecification(criteria.getId(), Chat_.id),
                buildStringSpecification(criteria.getNombre(), Chat_.nombre),
                buildRangeSpecification(criteria.getFechaCreacion(), Chat_.fechaCreacion),
                buildSpecification(criteria.getCursoId(), root -> root.join(Chat_.curso, JoinType.LEFT).get(Curso_.id)),
                buildSpecification(criteria.getAdminId(), root -> root.join(Chat_.admin, JoinType.LEFT).get(User_.id)),
                buildSpecification(criteria.getUsuariosId(), root -> root.join(Chat_.usuarioses, JoinType.LEFT).get(User_.id))
            );
        }
        return specification;
    }
}
