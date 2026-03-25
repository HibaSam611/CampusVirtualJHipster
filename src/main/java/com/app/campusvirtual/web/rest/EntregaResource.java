package com.app.campusvirtual.web.rest;

import com.app.campusvirtual.repository.EntregaRepository;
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

    public EntregaResource(EntregaService entregaService, EntregaRepository entregaRepository, EntregaQueryService entregaQueryService) {
        this.entregaService = entregaService;
        this.entregaRepository = entregaRepository;
        this.entregaQueryService = entregaQueryService;
    }

    /**
     * {@code POST  /entregas} : Create a new entrega.
     *
     * @param entregaDTO the entregaDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new entregaDTO, or with status {@code 400 (Bad Request)} if the entrega has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER')")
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

    /**
     * {@code PUT  /entregas/:id} : Updates an existing entrega.
     *
     * @param id the id of the entregaDTO to save.
     * @param entregaDTO the entregaDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated entregaDTO,
     * or with status {@code 400 (Bad Request)} if the entregaDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the entregaDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_USER')")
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

        entregaDTO = entregaService.update(entregaDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, entregaDTO.getId().toString()))
            .body(entregaDTO);
    }

    /**
     * {@code PATCH  /entregas/:id} : Partial updates given fields of an existing entrega, field will ignore if it is null
     *
     * @param id the id of the entregaDTO to save.
     * @param entregaDTO the entregaDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated entregaDTO,
     * or with status {@code 400 (Bad Request)} if the entregaDTO is not valid,
     * or with status {@code 404 (Not Found)} if the entregaDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the entregaDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    @PreAuthorize("hasRole('ROLE_USER')")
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

        Optional<EntregaDTO> result = entregaService.partialUpdate(entregaDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, entregaDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /entregas} : get all the Entregas.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Entregas in body.
     */
    @GetMapping("")
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<List<EntregaDTO>> getAllEntregas(
        EntregaCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Entregas by criteria: {}", criteria);

        Page<EntregaDTO> page = entregaQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /entregas/count} : count all the entregas.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<Long> countEntregas(EntregaCriteria criteria) {
        LOG.debug("REST request to count Entregas by criteria: {}", criteria);
        return ResponseEntity.ok().body(entregaQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /entregas/:id} : get the "id" entrega.
     *
     * @param id the id of the entregaDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the entregaDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<EntregaDTO> getEntrega(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Entrega : {}", id);
        Optional<EntregaDTO> entregaDTO = entregaService.findOne(id);
        return ResponseUtil.wrapOrNotFound(entregaDTO);
    }

    //  ALUMNO ve solo SUS entregas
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

    /**
     * {@code DELETE  /entregas/:id} : delete the "id" entrega.
     *
     * @param id the id of the entregaDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<Void> deleteEntrega(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Entrega : {}", id);
        entregaService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    // ======================================================================
    // LÓGICA DE ARCHIVOS (SUBIDA Y DESCARGA)
    // ======================================================================

    private final String DIRECTORIO_ENTREGAS = "uploads/entregas/";

    /**
     * POST /entregas/upload : Sube un archivo al disco duro.
     */
    @PostMapping("/upload")
    @PreAuthorize("hasRole('ROLE_USER')") // Solo los alumnos suben sus tareas
    public ResponseEntity<Map<String, String>> uploadArchivo(@RequestParam("file") MultipartFile file) {
        LOG.debug("REST request para subir archivo de entrega");
        try {
            // 1. Creamos la carpeta si no existe en la raíz de tu proyecto
            Path directorio = Paths.get(DIRECTORIO_ENTREGAS);
            if (!Files.exists(directorio)) {
                Files.createDirectories(directorio);
            }

            // 2. Generamos un nombre único para que no se sobreescriban archivos con el mismo nombre
            String nombreOriginal = file.getOriginalFilename();
            String nombreUnico = UUID.randomUUID().toString() + "_" + nombreOriginal;

            // 3. Guardamos el archivo en el disco duro
            Path rutaFinal = directorio.resolve(nombreUnico);
            Files.copy(file.getInputStream(), rutaFinal, StandardCopyOption.REPLACE_EXISTING);

            // 4. Le devolvemos a Angular el nombre del archivo para que lo guarde en la BD
            return ResponseEntity.ok().body(Map.of("rutaArchivo", nombreUnico));
        } catch (IOException e) {
            LOG.error("Error al guardar el archivo", e);
            throw new BadRequestAlertException("No se pudo subir el archivo", ENTITY_NAME, "uploaderror");
        }
    }

    /**
     * GET /entregas/download/{nombreArchivo} : Descarga un archivo del disco duro.
     */
    @GetMapping("/download/{nombreArchivo:.+}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER')")
    public ResponseEntity<Resource> downloadArchivo(@PathVariable String nombreArchivo) {
        LOG.debug("REST request para descargar archivo: {}", nombreArchivo);
        try {
            Path rutaArchivo = Paths.get(DIRECTORIO_ENTREGAS).resolve(nombreArchivo).normalize();
            Resource resource = new UrlResource(rutaArchivo.toUri());

            if (resource.exists() || resource.isReadable()) {
                return ResponseEntity.ok()
                    // Esto fuerza al navegador a descargar el archivo en vez de abrirlo
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
            } else {
                throw new BadRequestAlertException("El archivo no existe", ENTITY_NAME, "filenotfound");
            }
        } catch (Exception e) {
            LOG.error("Error al descargar el archivo", e);
            throw new BadRequestAlertException("Error al descargar el archivo", ENTITY_NAME, "downloaderror");
        }
    }
}
