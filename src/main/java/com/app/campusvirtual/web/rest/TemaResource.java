package com.app.campusvirtual.web.rest;

import com.app.campusvirtual.repository.TemaRepository;
import com.app.campusvirtual.service.TemaQueryService;
import com.app.campusvirtual.service.TemaService;
import com.app.campusvirtual.service.criteria.TemaCriteria;
import com.app.campusvirtual.service.dto.TemaDTO;
import com.app.campusvirtual.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.app.campusvirtual.domain.Tema}.
 */
@RestController
@RequestMapping("/api/temas")
public class TemaResource {

    private static final Logger LOG = LoggerFactory.getLogger(TemaResource.class);

    private static final String ENTITY_NAME = "tema";

    @Value("${jhipster.clientApp.name:campusvirtualmelit}")
    private String applicationName;

    private final TemaService temaService;

    private final TemaRepository temaRepository;

    private final TemaQueryService temaQueryService;

    public TemaResource(TemaService temaService, TemaRepository temaRepository, TemaQueryService temaQueryService) {
        this.temaService = temaService;
        this.temaRepository = temaRepository;
        this.temaQueryService = temaQueryService;
    }

    /**
     * {@code POST  /temas} : Create a new tema.
     *
     * @param temaDTO the temaDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new temaDTO, or with status {@code 400 (Bad Request)} if the tema has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<TemaDTO> createTema(@Valid @RequestBody TemaDTO temaDTO) throws URISyntaxException {
        LOG.debug("REST request to save Tema : {}", temaDTO);
        if (temaDTO.getId() != null) {
            throw new BadRequestAlertException("A new tema cannot already have an ID", ENTITY_NAME, "idexists");
        }
        temaDTO = temaService.save(temaDTO);
        return ResponseEntity.created(new URI("/api/temas/" + temaDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, temaDTO.getId().toString()))
            .body(temaDTO);
    }

    /**
     * {@code PUT  /temas/:id} : Updates an existing tema.
     *
     * @param id the id of the temaDTO to save.
     * @param temaDTO the temaDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated temaDTO,
     * or with status {@code 400 (Bad Request)} if the temaDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the temaDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<TemaDTO> updateTema(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TemaDTO temaDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Tema : {}, {}", id, temaDTO);
        if (temaDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, temaDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!temaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        temaDTO = temaService.update(temaDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, temaDTO.getId().toString()))
            .body(temaDTO);
    }

    /**
     * {@code PATCH  /temas/:id} : Partial updates given fields of an existing tema, field will ignore if it is null
     *
     * @param id the id of the temaDTO to save.
     * @param temaDTO the temaDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated temaDTO,
     * or with status {@code 400 (Bad Request)} if the temaDTO is not valid,
     * or with status {@code 404 (Not Found)} if the temaDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the temaDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<TemaDTO> partialUpdateTema(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TemaDTO temaDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Tema partially : {}, {}", id, temaDTO);
        if (temaDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, temaDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!temaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<TemaDTO> result = temaService.partialUpdate(temaDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, temaDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /temas} : get all the Temas.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Temas in body.
     */
    @GetMapping("")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<TemaDTO>> getAllTemas(
        TemaCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Temas by criteria: {}", criteria);

        Page<TemaDTO> page = temaQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /temas/count} : count all the temas.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<Long> countTemas(TemaCriteria criteria) {
        LOG.debug("REST request to count Temas by criteria: {}", criteria);
        return ResponseEntity.ok().body(temaQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /temas/:id} : get the "id" tema.
     *
     * @param id the id of the temaDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the temaDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<TemaDTO> getTema(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Tema : {}", id);
        Optional<TemaDTO> temaDTO = temaService.findOne(id);
        return ResponseUtil.wrapOrNotFound(temaDTO);
    }

    /**
     * {@code DELETE  /temas/:id} : delete the "id" tema.
     *
     * @param id the id of the temaDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<Void> deleteTema(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Tema : {}", id);
        temaService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
