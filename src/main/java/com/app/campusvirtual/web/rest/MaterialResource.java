package com.app.campusvirtual.web.rest;

import com.app.campusvirtual.repository.CursoRepository;
import com.app.campusvirtual.repository.MaterialRepository;
import com.app.campusvirtual.security.SecurityUtils;
import com.app.campusvirtual.service.MaterialQueryService;
import com.app.campusvirtual.service.MaterialService;
import com.app.campusvirtual.service.criteria.MaterialCriteria;
import com.app.campusvirtual.service.dto.MaterialDTO;
import com.app.campusvirtual.service.dto.TemaDTO;
import com.app.campusvirtual.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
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
 * REST controller for managing {@link com.app.campusvirtual.domain.Material}.
 */
@RestController
@RequestMapping("/api/materials")
public class MaterialResource {

    private static final Logger LOG = LoggerFactory.getLogger(MaterialResource.class);

    private static final String ENTITY_NAME = "material";

    @Value("${jhipster.clientApp.name:campusvirtualmelit}")
    private String applicationName;

    private final MaterialService materialService;

    private final MaterialRepository materialRepository;

    private final MaterialQueryService materialQueryService;

    private final CursoRepository cursoRepository;

    public MaterialResource(
        MaterialService materialService,
        MaterialRepository materialRepository,
        MaterialQueryService materialQueryService,
        CursoRepository cursoRepository
    ) {
        this.materialService = materialService;
        this.materialRepository = materialRepository;
        this.materialQueryService = materialQueryService;
        this.cursoRepository = cursoRepository;
    }

    /**
     * {@code POST  /materials} : Create a new material.
     *
     * @param materialDTO the materialDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new materialDTO, or with status {@code 400 (Bad Request)} if the material has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<MaterialDTO> createMaterial(@Valid @RequestBody MaterialDTO materialDTO) throws URISyntaxException {
        LOG.debug("REST request to save Material : {}", materialDTO);
        if (materialDTO.getId() != null) {
            throw new BadRequestAlertException("A new material cannot already have an ID", ENTITY_NAME, "idexists");
        }
        materialDTO = materialService.save(materialDTO);
        return ResponseEntity.created(new URI("/api/materials/" + materialDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, materialDTO.getId().toString()))
            .body(materialDTO);
    }

    /**
     * {@code PUT  /materials/:id} : Updates an existing material.
     *
     * @param id the id of the materialDTO to save.
     * @param materialDTO the materialDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated materialDTO,
     * or with status {@code 400 (Bad Request)} if the materialDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the materialDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<MaterialDTO> updateMaterial(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody MaterialDTO materialDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Material : {}, {}", id, materialDTO);
        if (materialDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, materialDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!materialRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        materialDTO = materialService.update(materialDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, materialDTO.getId().toString()))
            .body(materialDTO);
    }

    /**
     * {@code PATCH  /materials/:id} : Partial updates given fields of an existing material, field will ignore if it is null
     *
     * @param id the id of the materialDTO to save.
     * @param materialDTO the materialDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated materialDTO,
     * or with status {@code 400 (Bad Request)} if the materialDTO is not valid,
     * or with status {@code 404 (Not Found)} if the materialDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the materialDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<MaterialDTO> partialUpdateMaterial(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody MaterialDTO materialDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Material partially : {}, {}", id, materialDTO);
        if (materialDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, materialDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!materialRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<MaterialDTO> result = materialService.partialUpdate(materialDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, materialDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /materials} : get all the Materials.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Materials in body.
     */
    @GetMapping("")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<MaterialDTO>> getAllMaterials(
        MaterialCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Materials by criteria: {}", criteria);

        Page<MaterialDTO> page = materialQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /materials/count} : count all the materials.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<Long> countMaterials(MaterialCriteria criteria) {
        LOG.debug("REST request to count Materials by criteria: {}", criteria);
        return ResponseEntity.ok().body(materialQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /materials/:id} : get the "id" material.
     *
     * @param id the id of the materialDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the materialDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<MaterialDTO> getMaterial(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Material : {}", id);
        Optional<MaterialDTO> materialDTO = materialService.findOne(id);
        return ResponseUtil.wrapOrNotFound(materialDTO);
    }

    /**
     * {@code DELETE  /materials/:id} : delete the "id" material.
     *
     * @param id the id of the materialDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<Void> deleteMaterial(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Material : {}", id);
        materialService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    private final Path fileStorageLocation = Paths.get("uploads/materiales").toAbsolutePath().normalize();

    /**
     * POST /materials/upload : Sube un archivo físico y crea la entidad Material.
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ROLE_PROFESOR')")
    public ResponseEntity<MaterialDTO> uploadMaterial(
        @RequestParam("file") MultipartFile file,
        @RequestParam("temaId") Long temaId,
        @RequestParam("titulo") String titulo
    ) throws URISyntaxException {
        LOG.debug("REST request to upload Material file for Tema : {}", temaId);

        try {
            Files.createDirectories(this.fileStorageLocation);
            // SEGURIDAD: Sanitizar el nombre del archivo
            String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "material";
            originalName = originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
            String fileName = System.currentTimeMillis() + "_" + originalName;
            Path targetLocation = this.fileStorageLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // Crear el DTO
            MaterialDTO materialDTO = new MaterialDTO();
            materialDTO.setTitulo(titulo);
            materialDTO.setRutaArchivo(fileName);

            TemaDTO temaDTO = new TemaDTO();
            temaDTO.setId(temaId);
            materialDTO.setTema(temaDTO);

            MaterialDTO result = materialService.save(materialDTO);
            return ResponseEntity.created(new URI("/api/materials/" + result.getId())).body(result);
        } catch (IOException ex) {
            throw new BadRequestAlertException("No se pudo guardar el archivo", ENTITY_NAME, "fileuploadfail");
        }
    }

    /**
     * GET /materials/download/:id -> Descarga el archivo físico.
     * SEGURIDAD: Verifica que el usuario esté matriculado en el curso del material.
     */
    @GetMapping("/download/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER')")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id, @RequestParam(value = "inline", required = false) Boolean inline) {
        Optional<MaterialDTO> materialOpt = materialService.findOne(id);
        if (materialOpt.isEmpty() || materialOpt.get().getRutaArchivo() == null) {
            return ResponseEntity.notFound().build();
        }

        // SEGURIDAD: Verificar acceso al curso del material
        MaterialDTO material = materialOpt.get();
        if (!SecurityUtils.hasCurrentUserThisAuthority("ROLE_ADMIN")) {
            String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
                new BadRequestAlertException("Usuario no autenticado", ENTITY_NAME, "nologin")
            );
            if (material.getTema() != null && material.getTema().getCurso() != null) {
                Long cursoId = material.getTema().getCurso().getId();
                if (cursoId != null && !cursoRepository.tieneAcceso(cursoId, login)) {
                    throw new BadRequestAlertException("No tienes acceso a este material", ENTITY_NAME, "accessdenied");
                }
            }
        }

        try {
            Path filePath = this.fileStorageLocation.resolve(materialOpt.get().getRutaArchivo()).normalize();

            // SEGURIDAD: Verificar que el path resuelto sigue dentro del directorio de materiales
            if (!filePath.startsWith(this.fileStorageLocation)) {
                LOG.warn("¡Intento de path traversal en material! Archivo: {}", materialOpt.get().getRutaArchivo());
                return ResponseEntity.badRequest().build();
            }

            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                String safeFilename =
                    resource.getFilename() != null ? resource.getFilename().replaceAll("[^a-zA-Z0-9._-]", "_") : "archivo";

                ContentDisposition disposition = Boolean.TRUE.equals(inline)
                    ? ContentDisposition.inline().filename(safeFilename).build()
                    : ContentDisposition.attachment().filename(safeFilename).build();

                return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString()).body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException ex) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
