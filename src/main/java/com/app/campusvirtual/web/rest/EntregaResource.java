package com.app.campusvirtual.web.rest;

import com.app.campusvirtual.repository.CursoRepository;
import com.app.campusvirtual.repository.EntregaRepository;
import com.app.campusvirtual.repository.UserRepository;
import com.app.campusvirtual.security.SecurityUtils;
import com.app.campusvirtual.service.EntregaQueryService;
import com.app.campusvirtual.service.EntregaService;
import com.app.campusvirtual.service.criteria.EntregaCriteria;
import com.app.campusvirtual.service.dto.EntregaDTO;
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
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.app.campusvirtual.domain.Entrega}.
 */
@RestController
@RequestMapping("/api/entregas")
public class EntregaResource {

    private static final Logger LOG = LoggerFactory.getLogger(EntregaResource.class);

    private static final String ENTITY_NAME = "entrega";

    @Value("${jhipster.clientApp.name:campusvirtualmelit}")
    private String applicationName;

    private final EntregaService entregaService;

    private final EntregaRepository entregaRepository;

    private final EntregaQueryService entregaQueryService;

    private final CursoRepository cursoRepository;

    private final UserRepository userRepository;

    public EntregaResource(
        EntregaService entregaService,
        EntregaRepository entregaRepository,
        EntregaQueryService entregaQueryService,
        CursoRepository cursoRepository,
        UserRepository userRepository
    ) {
        this.entregaService = entregaService;
        this.entregaRepository = entregaRepository;
        this.entregaQueryService = entregaQueryService;
        this.cursoRepository = cursoRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("")
    @PreAuthorize("hasAnyRole('ROLE_PROFESOR', 'ROLE_USER')")
    public ResponseEntity<EntregaDTO> createEntrega(@Valid @RequestBody EntregaDTO entregaDTO) throws URISyntaxException {
        LOG.debug("REST request to save Entrega : {}", entregaDTO);
        if (entregaDTO.getId() != null) {
            throw new BadRequestAlertException("A new entrega cannot already have an ID", ENTITY_NAME, "idexists");
        }
        entregaDTO = entregaService.save(entregaDTO);
        return ResponseEntity.created(new URI("/api/entregas/" + entregaDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, entregaDTO.getId().toString()))
            .body(entregaDTO);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_PROFESOR', 'ROLE_USER')")
    public ResponseEntity<EntregaDTO> updateEntrega(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody EntregaDTO entregaDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Entrega : {}, {}", id, entregaDTO);
        if (entregaDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, entregaDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!entregaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        // SEGURIDAD: Si es alumno, solo puede editar su propia entrega
        verificarPropiedadSiAlumno(id);

        entregaDTO = entregaService.update(entregaDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, entregaDTO.getId().toString()))
            .body(entregaDTO);
    }

    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    @PreAuthorize("hasAnyRole('ROLE_PROFESOR', 'ROLE_USER')")
    public ResponseEntity<EntregaDTO> partialUpdateEntrega(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody EntregaDTO entregaDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Entrega partially : {}, {}", id, entregaDTO);
        if (entregaDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, entregaDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!entregaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        // SEGURIDAD: Si es alumno, solo puede editar su propia entrega
        verificarPropiedadSiAlumno(id);

        Optional<EntregaDTO> result = entregaService.partialUpdate(entregaDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, entregaDTO.getId().toString())
        );
    }

    @GetMapping("")
    @PreAuthorize("hasAnyRole('ROLE_PROFESOR', 'ROLE_USER', 'ROLE_ADMIN')")
    public ResponseEntity<List<EntregaDTO>> getAllEntregas(
        EntregaCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Entregas by criteria: {}", criteria);

        // SEGURIDAD: Si es alumno, forzar filtro por su propio ID de usuario
        if (!SecurityUtils.hasCurrentUserThisAuthority("ROLE_PROFESOR") && !SecurityUtils.hasCurrentUserThisAuthority("ROLE_ADMIN")) {
            String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
                new BadRequestAlertException("Usuario no autenticado", ENTITY_NAME, "nologin")
            );
            // Buscar el ID del alumno y forzarlo en el criteria (sin perder el filtro de tareaId)
            Long alumnoId = userRepository
                .findOneByLogin(login)
                .orElseThrow(() -> new BadRequestAlertException("Usuario no encontrado", ENTITY_NAME, "usernotfound"))
                .getId();
            tech.jhipster.service.filter.LongFilter alumnoFilter = new tech.jhipster.service.filter.LongFilter();
            alumnoFilter.setEquals(alumnoId);
            criteria.setAlumnoId(alumnoFilter);
        }

        Page<EntregaDTO> page = entregaQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/count")
    @PreAuthorize("hasAnyRole('ROLE_PROFESOR', 'ROLE_USER')")
    public ResponseEntity<Long> countEntregas(EntregaCriteria criteria) {
        LOG.debug("REST request to count Entregas by criteria: {}", criteria);
        return ResponseEntity.ok().body(entregaQueryService.countByCriteria(criteria));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_PROFESOR', 'ROLE_USER', 'ROLE_ADMIN')")
    public ResponseEntity<EntregaDTO> getEntrega(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Entrega : {}", id);

        // SEGURIDAD: Si es alumno, verificar que la entrega le pertenece
        if (!SecurityUtils.hasCurrentUserThisAuthority("ROLE_PROFESOR") && !SecurityUtils.hasCurrentUserThisAuthority("ROLE_ADMIN")) {
            verificarPropiedadSiAlumno(id);
        }

        Optional<EntregaDTO> entregaDTO = entregaService.findOne(id);
        return ResponseUtil.wrapOrNotFound(entregaDTO);
    }

    @GetMapping("/mis-entregas")
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResponseEntity<List<EntregaDTO>> getMisEntregas(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
            new BadRequestAlertException("User not found", ENTITY_NAME, "usernotfound")
        );
        Page<EntregaDTO> page = entregaService.findByAlumnoLogin(login, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_PROFESOR', 'ROLE_USER')")
    public ResponseEntity<Void> deleteEntrega(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Entrega : {}", id);

        // SEGURIDAD: Si es alumno, solo puede borrar su propia entrega
        verificarPropiedadSiAlumno(id);

        entregaService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    // ======================================================================
    // LÓGICA DE ARCHIVOS (SUBIDA Y DESCARGA)
    // ======================================================================

    private final String DIRECTORIO_ENTREGAS = "uploads/entregas/";

    @PostMapping("/upload")
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResponseEntity<Map<String, String>> uploadArchivo(@RequestParam("file") MultipartFile file) {
        LOG.debug("REST request para subir archivo de entrega");

        if (file.isEmpty()) {
            throw new BadRequestAlertException("Archivo vacío", ENTITY_NAME, "emptyfile");
        }

        // SEGURIDAD: Límite de tamaño (10 MB)
        if (file.getSize() > 10L * 1024L * 1024L) {
            throw new BadRequestAlertException("El archivo no puede pesar más de 10 MB", ENTITY_NAME, "filetoobig");
        }

        try {
            Path directorio = Paths.get(DIRECTORIO_ENTREGAS);
            if (!Files.exists(directorio)) {
                Files.createDirectories(directorio);
            }

            String nombreOriginal = file.getOriginalFilename() != null ? file.getOriginalFilename() : "entrega";
            // SEGURIDAD: Sanitizar el nombre del archivo para evitar path traversal
            nombreOriginal = nombreOriginal.replaceAll("[^a-zA-Z0-9._-]", "_");
            String nombreUnico = UUID.randomUUID().toString() + "_" + nombreOriginal;

            Path rutaFinal = directorio.resolve(nombreUnico);
            Files.copy(file.getInputStream(), rutaFinal, StandardCopyOption.REPLACE_EXISTING);

            return ResponseEntity.ok().body(Map.of("rutaArchivo", nombreUnico));
        } catch (IOException e) {
            LOG.error("Error al guardar el archivo", e);
            throw new BadRequestAlertException("No se pudo subir el archivo", ENTITY_NAME, "uploaderror");
        }
    }

    @GetMapping("/download/{nombreArchivo:.+}")
    @PreAuthorize("hasAnyRole('ROLE_PROFESOR', 'ROLE_USER')")
    public ResponseEntity<Resource> downloadArchivo(@PathVariable String nombreArchivo) {
        LOG.debug("REST request para descargar archivo: {}", nombreArchivo);
        try {
            org.springframework.security.core.Authentication auth =
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            boolean isProfesorOrAdmin =
                auth != null &&
                auth
                    .getAuthorities()
                    .stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_PROFESOR") || a.getAuthority().equals("ROLE_ADMIN"));

            if (!isProfesorOrAdmin) {
                String currentUser = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
                    new BadRequestAlertException("Usuario no encontrado", ENTITY_NAME, "usernotfound")
                );

                if (!entregaRepository.existsByRutaArchivoAndAlumno_Login(nombreArchivo, currentUser)) {
                    LOG.warn("¡Intento de acceso no autorizado! El usuario {} intentó descargar el archivo {}", currentUser, nombreArchivo);
                    throw new BadRequestAlertException("Acceso denegado: este archivo no te pertenece", ENTITY_NAME, "accessdenied");
                }
            }

            Path baseDir = Paths.get(DIRECTORIO_ENTREGAS).toAbsolutePath().normalize();
            Path rutaArchivo = baseDir.resolve(nombreArchivo).normalize();

            // SEGURIDAD: Verificar que el path resuelto sigue dentro del directorio de entregas
            if (!rutaArchivo.startsWith(baseDir)) {
                LOG.warn("¡Intento de path traversal detectado! Archivo solicitado: {}", nombreArchivo);
                throw new BadRequestAlertException("Acceso denegado: ruta inválida", ENTITY_NAME, "pathtraversal");
            }

            Resource resource = new UrlResource(rutaArchivo.toUri());

            if (resource.exists() || resource.isReadable()) {
                String safeFilename =
                    resource.getFilename() != null ? resource.getFilename().replaceAll("[^a-zA-Z0-9._-]", "_") : "archivo";

                return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(safeFilename).build().toString())
                    .body(resource);
            } else {
                throw new BadRequestAlertException("El archivo no existe", ENTITY_NAME, "filenotfound");
            }
        } catch (BadRequestAlertException e) {
            throw e;
        } catch (Exception e) {
            LOG.error("Error al descargar el archivo", e);
            throw new BadRequestAlertException("Error al descargar el archivo", ENTITY_NAME, "downloaderror");
        }
    }

    // ======================================================================
    // MÉTODO AUXILIAR DE SEGURIDAD
    // ======================================================================

    /**
     * Verifica que si el usuario actual es un alumno (ROLE_USER),
     * la entrega con el ID dado le pertenece. Profesores y admins pasan siempre.
     */
    private void verificarPropiedadSiAlumno(Long entregaId) {
        org.springframework.security.core.Authentication auth =
            org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        boolean isProfesorOrAdmin =
            auth != null &&
            auth
                .getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PROFESOR") || a.getAuthority().equals("ROLE_ADMIN"));

        if (!isProfesorOrAdmin) {
            String currentUser = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
                new BadRequestAlertException("Usuario no encontrado", ENTITY_NAME, "usernotfound")
            );
            entregaRepository
                .findById(entregaId)
                .ifPresent(entrega -> {
                    if (entrega.getAlumno() == null || !currentUser.equals(entrega.getAlumno().getLogin())) {
                        LOG.warn(
                            "¡Intento de acceso no autorizado! El usuario {} intentó operar sobre la entrega {}",
                            currentUser,
                            entregaId
                        );
                        throw new BadRequestAlertException("No puedes modificar una entrega que no es tuya", ENTITY_NAME, "accessdenied");
                    }
                });
        }
    }

    /**
     * Verifica que el usuario actual tiene acceso al curso de esta entrega.
     * Cadena: Entrega → Tarea → Tema → Curso → profesor/alumnos
     */
    private void verificarAccesoEntrega(Long entregaId) {
        if (SecurityUtils.hasCurrentUserThisAuthority("ROLE_ADMIN")) return;
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
            new BadRequestAlertException("Usuario no autenticado", ENTITY_NAME, "nologin")
        );
        Long cursoId = entregaRepository.findCursoIdByEntregaId(entregaId).orElse(null);
        if (cursoId != null && !cursoRepository.tieneAcceso(cursoId, login)) {
            throw new BadRequestAlertException("No tienes acceso a esta entrega", ENTITY_NAME, "accessdenied");
        }
    }
}
