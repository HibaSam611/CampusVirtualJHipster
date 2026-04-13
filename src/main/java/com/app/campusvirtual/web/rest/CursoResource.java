package com.app.campusvirtual.web.rest;

import com.app.campusvirtual.domain.Curso;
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

    private final com.app.campusvirtual.repository.UserRepository userRepository;

    public CursoResource(
        CursoService cursoService,
        CursoRepository cursoRepository,
        CursoQueryService cursoQueryService,
        CursoMapper cursoMapper,
        com.app.campusvirtual.repository.UserRepository userRepository
    ) {
        this.cursoService = cursoService;
        this.cursoRepository = cursoRepository;
        this.cursoQueryService = cursoQueryService;
        this.cursoMapper = cursoMapper;
        this.userRepository = userRepository;
    }

    @GetMapping("/mi-mochila")
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<CursoDTO>> getMiMochila(
        CursoCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Mi Mochila with filters: {}", criteria);
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
            new BadRequestAlertException("Usuario no autenticado", ENTITY_NAME, "nologin")
        );
        Page<CursoDTO> page = cursoQueryService.findMiMochilaByCriteria(login, criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/disponibles")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN') or hasRole('ROLE_PROFESOR')")
    public ResponseEntity<List<CursoDTO>> getCursosDisponibles(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(value = "searchTerm", required = false) String searchTerm
    ) {
        Page<CursoDTO> page;

        if (SecurityUtils.hasCurrentUserThisAuthority("ROLE_ADMIN")) {
            CursoCriteria criteria = new CursoCriteria();

            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                tech.jhipster.service.filter.StringFilter nombreFilter = new tech.jhipster.service.filter.StringFilter();
                nombreFilter.setContains(searchTerm);
                criteria.setNombre(nombreFilter);
            }
            page = cursoQueryService.findByCriteria(criteria, pageable);
        } else {
            page = cursoService.findCursosDisponibles(pageable, searchTerm);
        }

        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/profesor/mis-cursos")
    public ResponseEntity<List<CursoDTO>> getMisCursos(
        CursoCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Mis Cursos with filters: {}", criteria);
        String userLogin = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
            new BadRequestAlertException("Usuario no autenticado", ENTITY_NAME, "notauthenticated")
        );
        Page<CursoDTO> page = cursoQueryService.findMisCursosByCriteria(userLogin, criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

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

    @GetMapping("/profesores-disponibles")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN') or hasRole('ROLE_PROFESOR')")
    public ResponseEntity<List<com.app.campusvirtual.service.dto.UserDTO>> getProfesoresDisponibles() {
        LOG.debug("REST request to get Profesores disponibles");
        // Convertimos la entidad pura a DTO simple para el frontend
        List<com.app.campusvirtual.service.dto.UserDTO> profes = userRepository
            .findAllProfesores()
            .stream()
            .map(com.app.campusvirtual.service.dto.UserDTO::new)
            .toList();
        return ResponseEntity.ok().body(profes);
    }

    @GetMapping("/alumnos-disponibles")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN') or hasRole('ROLE_PROFESOR')")
    public ResponseEntity<List<com.app.campusvirtual.service.dto.UserDTO>> getAlumnosDisponibles(
        @RequestParam(value = "login.contains", required = false) String login
    ) {
        LOG.debug("REST request to get Alumnos disponibles filtrando por: {}", login);

        List<com.app.campusvirtual.service.dto.UserDTO> alumnos = userRepository
            .findAllAlumnosDisponibles()
            .stream()
            .map(com.app.campusvirtual.service.dto.UserDTO::new)
            .filter(userDTO -> {
                if (login == null || login.isBlank()) {
                    return true;
                }
                return userDTO.getLogin().toLowerCase().contains(login.toLowerCase());
            })
            .toList();

        return ResponseEntity.ok().body(alumnos);
    }

    @PostMapping("")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<CursoDTO> createCurso(@Valid @RequestBody CursoDTO cursoDTO) throws URISyntaxException {
        if (cursoDTO.getId() != null) throw new BadRequestAlertException("A new curso cannot already have an ID", ENTITY_NAME, "idexists");
        normalizarCursoPublicoPrivado(cursoDTO);
        cursoDTO = cursoService.save(cursoDTO);
        return ResponseEntity.created(new URI("/api/cursos/" + cursoDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, cursoDTO.getId().toString()))
            .body(cursoDTO);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_ADMIN')")
    @Transactional
    public ResponseEntity<CursoDTO> updateCurso(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody CursoDTO cursoDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Curso de forma SEGURA : {}, {}", id, cursoDTO);

        if (cursoDTO.getId() == null) throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        if (!Objects.equals(id, cursoDTO.getId())) throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        if (!cursoRepository.existsById(id)) throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");

        normalizarCursoPublicoPrivado(cursoDTO);

        return cursoRepository
            .findById(id)
            .map(existingCurso -> {
                existingCurso.setNombre(cursoDTO.getNombre());
                existingCurso.setDescripcion(cursoDTO.getDescripcion());
                existingCurso.setEsPublico(cursoDTO.getEsPublico());
                existingCurso.setContrasenaAcceso(cursoDTO.getContrasenaAcceso());

                if (cursoDTO.getProfesor() != null) {
                    existingCurso.setProfesor(cursoMapper.toEntity(cursoDTO).getProfesor());
                }
                existingCurso.getAlumnoses().clear();
                if (cursoDTO.getAlumnoses() != null) {
                    // Convertimos los alumnos del DTO a Entidades y los añadimos
                    existingCurso.getAlumnoses().addAll(cursoMapper.toEntity(cursoDTO).getAlumnoses());
                }
                Curso result = cursoRepository.save(existingCurso);
                return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, cursoDTO.getId().toString()))
                    .body(cursoMapper.toDto(result));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<CursoDTO> partialUpdateCurso(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody CursoDTO cursoDTO
    ) throws URISyntaxException {
        if (cursoDTO.getId() == null) throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        if (!Objects.equals(id, cursoDTO.getId())) throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        if (!cursoRepository.existsById(id)) throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        normalizarCursoPublicoPrivado(cursoDTO);
        Optional<CursoDTO> result = cursoService.partialUpdate(cursoDTO);
        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, cursoDTO.getId().toString())
        );
    }

    @PostMapping("/{id}/matricular")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<CursoDTO> matricularCurso(
        @PathVariable("id") Long id,
        @RequestBody(required = false) MatriculacionRequest request
    ) {
        String contrasena = request != null ? request.getContrasena() : null;
        CursoDTO cursoDTO = cursoService.matricular(id, contrasena);
        return ResponseEntity.ok(cursoDTO);
    }

    @GetMapping("/count")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<Long> countCursos(CursoCriteria criteria) {
        return ResponseEntity.ok().body(cursoQueryService.countByCriteria(criteria));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<CursoDTO> getCurso(@PathVariable("id") Long id) {
        Optional<CursoDTO> cursoDTO = cursoService.findOne(id);
        return ResponseUtil.wrapOrNotFound(cursoDTO);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteCurso(@PathVariable("id") Long id) {
        cursoService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    private void normalizarCursoPublicoPrivado(CursoDTO cursoDTO) {
        if (Boolean.TRUE.equals(cursoDTO.getEsPublico())) cursoDTO.setContrasenaAcceso(null);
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

    @DeleteMapping("/{cursoId}/alumnos/{alumnoId}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_ADMIN')")
    @Transactional
    public ResponseEntity<Void> expulsarAlumno(@PathVariable Long cursoId, @PathVariable Long alumnoId) {
        LOG.debug("REST request para expulsar al alumno {} del curso {}", alumnoId, cursoId);

        cursoRepository
            .findById(cursoId)
            .ifPresent(curso -> {
                // Ahora sí podrá leer la lista porque la transacción sigue abierta
                curso.getAlumnoses().removeIf(user -> user.getId().equals(alumnoId));
                cursoRepository.save(curso);
            });

        return ResponseEntity.noContent().build();
    }
}
