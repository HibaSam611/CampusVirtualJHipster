package com.app.campusvirtual.web.rest;

import com.app.campusvirtual.domain.Tarea;
import com.app.campusvirtual.repository.CursoRepository;
import com.app.campusvirtual.repository.TareaRepository;
import com.app.campusvirtual.security.SecurityUtils;
import com.app.campusvirtual.service.TareaQueryService;
import com.app.campusvirtual.service.TareaService;
import com.app.campusvirtual.service.criteria.TareaCriteria;
import com.app.campusvirtual.service.dto.TareaDTO;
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
 * REST controller for managing {@link com.app.campusvirtual.domain.Tarea}.
 */
@RestController
@RequestMapping("/api/tareas")
public class TareaResource {

    private static final Logger LOG = LoggerFactory.getLogger(TareaResource.class);

    private static final String ENTITY_NAME = "tarea";

    @Value("${jhipster.clientApp.name:campusvirtualmelit}")
    private String applicationName;

    private final TareaService tareaService;

    private final TareaRepository tareaRepository;

    private final TareaQueryService tareaQueryService;

    private final CursoRepository cursoRepository;

    public TareaResource(
        TareaService tareaService,
        TareaRepository tareaRepository,
        TareaQueryService tareaQueryService,
        CursoRepository cursoRepository
    ) {
        this.tareaService = tareaService;
        this.tareaRepository = tareaRepository;
        this.tareaQueryService = tareaQueryService;
        this.cursoRepository = cursoRepository;
    }

    /**
     * {@code POST  /tareas} : Create a new tarea.
     *
     * @param tareaDTO the tareaDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new tareaDTO, or with status {@code 400 (Bad Request)} if the tarea has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<TareaDTO> createTarea(@Valid @RequestBody TareaDTO tareaDTO) throws URISyntaxException {
        LOG.debug("REST request to save Tarea : {}", tareaDTO);
        if (tareaDTO.getId() != null) {
            throw new BadRequestAlertException("A new tarea cannot already have an ID", ENTITY_NAME, "idexists");
        }
        tareaDTO = tareaService.save(tareaDTO);
        return ResponseEntity.created(new URI("/api/tareas/" + tareaDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, tareaDTO.getId().toString()))
            .body(tareaDTO);
    }

    /**
     * {@code PUT  /tareas/:id} : Updates an existing tarea.
     *
     * @param id the id of the tareaDTO to save.
     * @param tareaDTO the tareaDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated tareaDTO,
     * or with status {@code 400 (Bad Request)} if the tareaDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the tareaDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<TareaDTO> updateTarea(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TareaDTO tareaDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Tarea : {}, {}", id, tareaDTO);
        if (tareaDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tareaDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!tareaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        tareaDTO = tareaService.update(tareaDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tareaDTO.getId().toString()))
            .body(tareaDTO);
    }

    /**
     * {@code PATCH  /tareas/:id} : Partial updates given fields of an existing tarea, field will ignore if it is null
     *
     * @param id the id of the tareaDTO to save.
     * @param tareaDTO the tareaDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated tareaDTO,
     * or with status {@code 400 (Bad Request)} if the tareaDTO is not valid,
     * or with status {@code 404 (Not Found)} if the tareaDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the tareaDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<TareaDTO> partialUpdateTarea(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TareaDTO tareaDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Tarea partially : {}, {}", id, tareaDTO);
        if (tareaDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tareaDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!tareaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<TareaDTO> result = tareaService.partialUpdate(tareaDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tareaDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /tareas} : get all the Tareas.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Tareas in body.
     */
    @GetMapping("")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<TareaDTO>> getAllTareas(
        TareaCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Tareas by criteria: {}", criteria);

        Page<TareaDTO> page = tareaQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /tareas/count} : count all the tareas.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<Long> countTareas(TareaCriteria criteria) {
        LOG.debug("REST request to count Tareas by criteria: {}", criteria);
        return ResponseEntity.ok().body(tareaQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /tareas/:id} : get the "id" tarea.
     *
     * @param id the id of the tareaDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the tareaDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<TareaDTO> getTarea(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Tarea : {}", id);
        verificarAccesoTarea(id);
        Optional<TareaDTO> tareaDTO = tareaService.findOne(id);
        return ResponseUtil.wrapOrNotFound(tareaDTO);
    }

    /**
     * {@code DELETE  /tareas/:id} : delete the "id" tarea.
     *
     * @param id the id of the tareaDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<Void> deleteTarea(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Tarea : {}", id);
        tareaService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * GET  /mis-tareas-calendario : get all the tareas for the current logged in user.
     */
    @GetMapping("/mis-tareas-calendario")
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_PROFESOR')")
    public ResponseEntity<List<TareaDTO>> getAllMisTareas() {
        List<Tarea> tareas = tareaRepository.findTareasForCurrentUser();
        List<TareaDTO> dtos = tareas.stream().map(tareaService::mapToDto).toList();
        return ResponseEntity.ok().body(dtos);
    }

    // ======================================================================
    // MÉTODO AUXILIAR DE SEGURIDAD
    // ======================================================================

    /**
     * Verifica que el usuario actual tiene acceso al curso al que pertenece la tarea.
     * Cadena: Tarea → Tema → Curso → profesor/alumnos
     */
    private void verificarAccesoTarea(Long tareaId) {
        if (SecurityUtils.hasCurrentUserThisAuthority("ROLE_ADMIN")) return;
        if (SecurityUtils.hasCurrentUserThisAuthority("ROLE_PROFESOR")) return;
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
            new BadRequestAlertException("Usuario no autenticado", ENTITY_NAME, "nologin")
        );
        Long cursoId = tareaRepository.findCursoIdByTareaId(tareaId).orElse(null);
        if (cursoId != null && !cursoRepository.tieneAcceso(cursoId, login)) {
            throw new BadRequestAlertException("No tienes acceso a esta tarea", ENTITY_NAME, "accessdenied");
        }
    }
}
