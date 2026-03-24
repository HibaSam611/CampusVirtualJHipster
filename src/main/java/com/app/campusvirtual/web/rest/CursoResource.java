package com.app.campusvirtual.web.rest;

import com.app.campusvirtual.repository.CursoRepository;
import com.app.campusvirtual.security.SecurityUtils;
import com.app.campusvirtual.service.CursoQueryService;
import com.app.campusvirtual.service.CursoService;
import com.app.campusvirtual.service.criteria.CursoCriteria;
import com.app.campusvirtual.service.dto.CursoDTO;
import com.app.campusvirtual.service.mapper.CursoMapper;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.app.campusvirtual.domain.Curso}.
 */
@RestController
@RequestMapping("/api/cursos")
public class CursoResource {

    private static final Logger LOG = LoggerFactory.getLogger(CursoResource.class);

    private static final String ENTITY_NAME = "curso";

    @Value("${jhipster.clientApp.name:campusvirtualmelit}")
    private String applicationName;

    private final CursoService cursoService;
    private final CursoRepository cursoRepository;
    private final CursoQueryService cursoQueryService;
    private final CursoMapper cursoMapper;

    public CursoResource(
        CursoService cursoService,
        CursoRepository cursoRepository,
        CursoQueryService cursoQueryService,
        CursoMapper cursoMapper
    ) {
        this.cursoService = cursoService;
        this.cursoRepository = cursoRepository;
        this.cursoQueryService = cursoQueryService;
        this.cursoMapper = cursoMapper;
    }

    /**
     * {@code POST  /cursos} : Create a new curso.
     */
    @PostMapping("")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<CursoDTO> createCurso(@Valid @RequestBody CursoDTO cursoDTO) throws URISyntaxException {
        LOG.debug("REST request to save Curso : {}", cursoDTO);
        if (cursoDTO.getId() != null) {
            throw new BadRequestAlertException("A new curso cannot already have an ID", ENTITY_NAME, "idexists");
        }
        normalizarCursoPublicoPrivado(cursoDTO);
        cursoDTO = cursoService.save(cursoDTO);
        return ResponseEntity.created(new URI("/api/cursos/" + cursoDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, cursoDTO.getId().toString()))
            .body(cursoDTO);
    }

    /**
     * {@code PUT  /cursos/:id} : Updates an existing curso.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<CursoDTO> updateCurso(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody CursoDTO cursoDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Curso : {}, {}", id, cursoDTO);
        if (cursoDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, cursoDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!cursoRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        normalizarCursoPublicoPrivado(cursoDTO);
        cursoDTO = cursoService.update(cursoDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, cursoDTO.getId().toString()))
            .body(cursoDTO);
    }

    /**
     * {@code PATCH  /cursos/:id} : Partial updates given fields of an existing curso.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<CursoDTO> partialUpdateCurso(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody CursoDTO cursoDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Curso partially : {}, {}", id, cursoDTO);
        if (cursoDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, cursoDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!cursoRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        normalizarCursoPublicoPrivado(cursoDTO);
        Optional<CursoDTO> result = cursoService.partialUpdate(cursoDTO);
        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, cursoDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /cursos/mis-cursos} : get all the courses for the current user.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of cursos in body.
     */
   @GetMapping("/mi-mochila")
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<CursoDTO>> getMiMochila(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        LOG.debug("REST request to get Mi Mochila");
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
            new BadRequestAlertException("Usuario no autenticado", ENTITY_NAME, "nologin")
        );
        Page<CursoDTO> page = cursoService.findMiMochila(login, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/profesor/mis-cursos")
    public ResponseEntity<List<CursoDTO>> getMisCursos(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        // 1. Sacamos el usuario autenticado del token de seguridad
        String userLogin = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
            new BadRequestAlertException("Usuario no autenticado", ENTITY_NAME, "notauthenticated")
        );

        // 2. Buscamos sus cursos usando el servicio que acabamos de crear
        Page<CursoDTO> page = cursoService.findMisCursos(userLogin, pageable);

        // 3. Montamos la respuesta con las cabeceras de paginación
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code POST /cursos/:id/matricular} : matricular al usuario autenticado en un curso.
     */
    @PostMapping("/{id}/matricular")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<CursoDTO> matricularCurso(
        @PathVariable("id") Long id,
        @RequestBody(required = false) MatriculacionRequest request
    ) {
        LOG.debug("REST request to matricular current user in Curso : {}", id);
        String contrasena = request != null ? request.getContrasena() : null;
        CursoDTO cursoDTO = cursoService.matricular(id, contrasena);
        return ResponseEntity.ok(cursoDTO);
    }

    /**
     * {@code GET  /cursos} : get all the Cursos.
     */
    @GetMapping("")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<CursoDTO>> getAllCursos(
        CursoCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Cursos by criteria: {}", criteria);
        Page<CursoDTO> page = cursoQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /cursos/count} : count all the cursos.
     */
    @GetMapping("/count")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<Long> countCursos(CursoCriteria criteria) {
        LOG.debug("REST request to count Cursos by criteria: {}", criteria);
        return ResponseEntity.ok().body(cursoQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /cursos/:id} : get the "id" curso.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<CursoDTO> getCurso(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Curso : {}", id);
        Optional<CursoDTO> cursoDTO = cursoService.findOne(id);
        return ResponseUtil.wrapOrNotFound(cursoDTO);
    }

    /**
     * {@code DELETE  /cursos/:id} : delete the "id" curso.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteCurso(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Curso : {}", id);
        cursoService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    private void normalizarCursoPublicoPrivado(CursoDTO cursoDTO) {
        if (Boolean.TRUE.equals(cursoDTO.getEsPublico())) {
            cursoDTO.setContrasenaAcceso(null);
        }
    }

    public static class MatriculacionRequest {

        private String contrasena;

        public String getContrasena() {
            return contrasena;
        }

        public void setContrasena(String contrasena) {
            this.contrasena = contrasena;
        }
    }
}
