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
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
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
    private final PasswordEncoder passwordEncoder;

    private final com.app.campusvirtual.repository.UserRepository userRepository;

    public CursoResource(
        CursoService cursoService,
        CursoRepository cursoRepository,
        CursoQueryService cursoQueryService,
        CursoMapper cursoMapper,
        com.app.campusvirtual.repository.UserRepository userRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.cursoService = cursoService;
        this.cursoRepository = cursoRepository;
        this.cursoQueryService = cursoQueryService;
        this.cursoMapper = cursoMapper;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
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
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_ADMIN')")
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

        verificarProfesorDelCurso(id);
        normalizarCursoPublicoPrivado(cursoDTO);

        return cursoRepository
            .findById(id)
            .map(existingCurso -> {
                existingCurso.setNombre(cursoDTO.getNombre());
                existingCurso.setDescripcion(cursoDTO.getDescripcion());
                existingCurso.setEsPublico(cursoDTO.getEsPublico());

                // Contraseña de acceso: si viene nueva, la hasheamos.
                // Si viene null/vacía y es privado, mantenemos la que ya había.
                // Si es público, queda null (ya limpiada por normalizarCursoPublicoPrivado).
                if (cursoDTO.getContrasenaAcceso() != null && !cursoDTO.getContrasenaAcceso().isBlank()) {
                    existingCurso.setContrasenaAcceso(passwordEncoder.encode(cursoDTO.getContrasenaAcceso()));
                } else if (Boolean.TRUE.equals(cursoDTO.getEsPublico())) {
                    existingCurso.setContrasenaAcceso(null);
                }
                // Si es privado y no mandan contraseña nueva, se mantiene la existente.

                // 🔥 FIX: persistimos también la ruta de la imagen de portada,
                // que antes se perdía al hacer PUT desde el modal de edición.
                existingCurso.setRutaImagen(cursoDTO.getRutaImagen());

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
        verificarProfesorDelCurso(id);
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
        //verificarAccesoCurso(id);
        Optional<CursoDTO> cursoDTO = cursoService.findOne(id);
        return ResponseUtil.wrapOrNotFound(cursoDTO);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteCurso(@PathVariable("id") Long id) {
        verificarProfesorDelCurso(id);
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
        verificarProfesorDelCurso(cursoId);

        cursoRepository
            .findById(cursoId)
            .ifPresent(curso -> {
                // Ahora sí podrá leer la lista porque la transacción sigue abierta
                curso.getAlumnoses().removeIf(user -> user.getId().equals(alumnoId));
                cursoRepository.save(curso);
            });

        return ResponseEntity.noContent().build();
    }

    // SUBIDA DE IMAGEN DE PORTADA DEL CURSO
    // El archivo se sirve vía WebConfigurer en /api/content/cursos/{nombre}
    private final String DIRECTORIO_IMAGENES_CURSO = "uploads/cursos/";

    @PostMapping("/upload-imagen")
    @PreAuthorize("hasAnyRole('ROLE_PROFESOR', 'ROLE_ADMIN')")
    public ResponseEntity<Map<String, String>> uploadImagenCurso(@RequestParam("file") MultipartFile file) {
        LOG.debug("REST request para subir imagen de curso");

        if (file.isEmpty()) {
            throw new BadRequestAlertException("Archivo vacío", ENTITY_NAME, "emptyfile");
        }

        // Solo imágenes
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BadRequestAlertException("El archivo debe ser una imagen", ENTITY_NAME, "notanimage");
        }

        // Límite defensivo en servidor (5 MB). El frontend también valida.
        if (file.getSize() > 5L * 1024L * 1024L) {
            throw new BadRequestAlertException("La imagen no puede pesar más de 5 MB", ENTITY_NAME, "filetoobig");
        }

        try {
            Path directorio = Paths.get(DIRECTORIO_IMAGENES_CURSO);
            if (!Files.exists(directorio)) {
                Files.createDirectories(directorio);
            }

            String nombreOriginal = file.getOriginalFilename() != null ? file.getOriginalFilename() : "curso.jpg";
            // Sanitizamos el nombre para que no meta slashes ni rarezas
            nombreOriginal = nombreOriginal.replaceAll("[^a-zA-Z0-9._-]", "_");
            String nombreUnico = UUID.randomUUID().toString() + "_" + nombreOriginal;

            Path rutaFinal = directorio.resolve(nombreUnico);
            Files.copy(file.getInputStream(), rutaFinal, StandardCopyOption.REPLACE_EXISTING);

            return ResponseEntity.ok().body(Map.of("rutaImagen", nombreUnico));
        } catch (IOException e) {
            LOG.error("Error al guardar la imagen del curso", e);
            throw new BadRequestAlertException("No se pudo subir la imagen", ENTITY_NAME, "uploaderror");
        }
    }

    // ======================================================================
    // MÉTODO AUXILIAR DE SEGURIDAD
    // ======================================================================

    /**
     * Verifica que el usuario actual tenga acceso a un curso.
     * Los ADMIN pasan siempre. Los demás deben ser profesor o alumno del curso.
     */
    private void verificarAccesoCurso(Long cursoId) {
        if (SecurityUtils.hasCurrentUserThisAuthority("ROLE_ADMIN")) {
            return;
        }
        // Los profesores pueden VER cualquier curso (modo lectura en el frontend)
        if (SecurityUtils.hasCurrentUserThisAuthority("ROLE_PROFESOR")) {
            return;
        }
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
            new BadRequestAlertException("Usuario no autenticado", ENTITY_NAME, "nologin")
        );
        if (!cursoRepository.tieneAcceso(cursoId, login)) {
            throw new BadRequestAlertException("No tienes acceso a este curso", ENTITY_NAME, "accessdenied");
        }
    }

    /**
     * Verifica que el usuario actual sea el profesor dueño del curso.
     * Los ADMIN pasan siempre. Los profesores solo si son dueños.
     */
    private void verificarProfesorDelCurso(Long cursoId) {
        if (SecurityUtils.hasCurrentUserThisAuthority("ROLE_ADMIN")) {
            return;
        }
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
            new BadRequestAlertException("Usuario no autenticado", ENTITY_NAME, "nologin")
        );
        cursoRepository
            .findById(cursoId)
            .ifPresent(curso -> {
                if (curso.getProfesor() == null || !login.equals(curso.getProfesor().getLogin())) {
                    throw new BadRequestAlertException("Solo el profesor dueño puede modificar este curso", ENTITY_NAME, "accessdenied");
                }
            });
    }
}
