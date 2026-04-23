package com.app.campusvirtual.web.rest;

import com.app.campusvirtual.domain.User;
import com.app.campusvirtual.repository.ChatRepository;
import com.app.campusvirtual.repository.CursoRepository;
import com.app.campusvirtual.repository.MensajeRepository;
import com.app.campusvirtual.security.SecurityUtils;
import com.app.campusvirtual.service.MensajeQueryService;
import com.app.campusvirtual.service.MensajeService;
import com.app.campusvirtual.service.UserService;
import com.app.campusvirtual.service.criteria.MensajeCriteria;
import com.app.campusvirtual.service.dto.MensajeDTO;
import com.app.campusvirtual.service.dto.UserDTO;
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
 * REST controller for managing {@link com.app.campusvirtual.domain.Mensaje}.
 */
@RestController
@RequestMapping("/api/mensajes")
public class MensajeResource {

    private static final Logger LOG = LoggerFactory.getLogger(MensajeResource.class);

    private static final String ENTITY_NAME = "mensaje";

    @Value("${jhipster.clientApp.name:campusvirtualmelit}")
    private String applicationName;

    private final MensajeService mensajeService;

    private final MensajeRepository mensajeRepository;

    private final MensajeQueryService mensajeQueryService;

    private final UserService userService;

    private final ChatRepository chatRepository;

    private final CursoRepository cursoRepository;

    public MensajeResource(
        MensajeService mensajeService,
        MensajeRepository mensajeRepository,
        MensajeQueryService mensajeQueryService,
        UserService userService,
        ChatRepository chatRepository,
        CursoRepository cursoRepository
    ) {
        this.mensajeService = mensajeService;
        this.mensajeRepository = mensajeRepository;
        this.mensajeQueryService = mensajeQueryService;
        this.userService = userService;
        this.chatRepository = chatRepository;
        this.cursoRepository = cursoRepository;
    }

    /**
     * {@code POST  /mensajes} : Create a new mensaje.
     *
     * @param mensajeDTO the mensajeDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new mensajeDTO, or with status {@code 400 (Bad Request)} if the mensaje has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<MensajeDTO> createMensaje(@Valid @RequestBody MensajeDTO mensajeDTO) throws URISyntaxException {
        LOG.debug("REST request to save Mensaje : {}", mensajeDTO);
        if (mensajeDTO.getId() != null) {
            throw new BadRequestAlertException("A new mensaje cannot already have an ID", ENTITY_NAME, "idexists");
        }
        User user = userService
            .getUserWithAuthorities()
            .orElseThrow(() -> new BadRequestAlertException("Authenticated user not found", ENTITY_NAME, "usernotfound"));

        // SEGURIDAD: Verificar que el usuario tiene acceso al chat donde quiere escribir
        if (mensajeDTO.getChat() != null && mensajeDTO.getChat().getId() != null) {
            verificarAccesoChat(mensajeDTO.getChat().getId(), user.getLogin());
        }

        mensajeDTO.setCreador(new UserDTO(user));
        mensajeDTO = mensajeService.save(mensajeDTO);
        return ResponseEntity.created(new URI("/api/mensajes/" + mensajeDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, mensajeDTO.getId().toString()))
            .body(mensajeDTO);
    }

    /**
     * {@code PUT  /mensajes/:id} : Updates an existing mensaje.
     *
     * @param id the id of the mensajeDTO to save.
     * @param mensajeDTO the mensajeDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated mensajeDTO,
     * or with status {@code 400 (Bad Request)} if the mensajeDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the mensajeDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<MensajeDTO> updateMensaje(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody MensajeDTO mensajeDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Mensaje : {}, {}", id, mensajeDTO);
        if (mensajeDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, mensajeDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!mensajeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        verificarPropiedadMensaje(id);

        mensajeDTO = mensajeService.update(mensajeDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, mensajeDTO.getId().toString()))
            .body(mensajeDTO);
    }

    /**
     * {@code PATCH  /mensajes/:id} : Partial updates given fields of an existing mensaje, field will ignore if it is null
     *
     * @param id the id of the mensajeDTO to save.
     * @param mensajeDTO the mensajeDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated mensajeDTO,
     * or with status {@code 400 (Bad Request)} if the mensajeDTO is not valid,
     * or with status {@code 404 (Not Found)} if the mensajeDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the mensajeDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<MensajeDTO> partialUpdateMensaje(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody MensajeDTO mensajeDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Mensaje partially : {}, {}", id, mensajeDTO);
        if (mensajeDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, mensajeDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!mensajeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        verificarPropiedadMensaje(id);

        Optional<MensajeDTO> result = mensajeService.partialUpdate(mensajeDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, mensajeDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /mensajes} : get all the Mensajes.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Mensajes in body.
     */
    @GetMapping("")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<MensajeDTO>> getAllMensajes(
        MensajeCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Mensajes by criteria: {}", criteria);

        Page<MensajeDTO> page = mensajeQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /mensajes/count} : count all the mensajes.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<Long> countMensajes(MensajeCriteria criteria) {
        LOG.debug("REST request to count Mensajes by criteria: {}", criteria);
        return ResponseEntity.ok().body(mensajeQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /mensajes/:id} : get the "id" mensaje.
     *
     * @param id the id of the mensajeDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the mensajeDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<MensajeDTO> getMensaje(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Mensaje : {}", id);
        Optional<MensajeDTO> mensajeDTO = mensajeService.findOne(id);
        return ResponseUtil.wrapOrNotFound(mensajeDTO);
    }

    /**
     * {@code DELETE  /mensajes/:id} : delete the "id" mensaje.
     *
     * @param id the id of the mensajeDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteMensaje(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Mensaje : {}", id);

        // SEGURIDAD: Solo el creador del mensaje o un admin puede borrarlo
        User currentUser = userService
            .getUserWithAuthorities()
            .orElseThrow(() -> new BadRequestAlertException("User not found", ENTITY_NAME, "usernotfound"));

        boolean isSysAdmin = currentUser
            .getAuthorities()
            .stream()
            .anyMatch(a -> a.getName().equals("ROLE_ADMIN"));

        if (!isSysAdmin) {
            mensajeRepository
                .findById(id)
                .ifPresent(mensaje -> {
                    if (mensaje.getCreador() == null || !currentUser.getLogin().equals(mensaje.getCreador().getLogin())) {
                        throw new BadRequestAlertException("Solo puedes borrar tus propios mensajes", ENTITY_NAME, "accessdenied");
                    }
                });
        }

        mensajeService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code PATCH  /mensajes/marcar-leidos/:chatId} : Marcar como leídos los mensajes de un chat.
     *
     * @param chatId el ID del chat cuyos mensajes queremos marcar.
     * @return el {@link ResponseEntity} con estado {@code 204 (NO_CONTENT)}.
     */
    @PatchMapping("/marcar-leidos/{chatId}")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_PROFESOR') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> marcarComoLeidos(@PathVariable("chatId") Long chatId) {
        LOG.debug("REST request to mark messages as read for chat : {}", chatId);

        // 1. Obtener el login del usuario actual (el que está leyendo)
        String currentUserLogin = userService
            .getUserWithAuthorities()
            .map(User::getLogin)
            .orElseThrow(() -> new BadRequestAlertException("User not found", ENTITY_NAME, "usernotfound"));

        // 2. Llamar al servicio para realizar la actualización masiva
        mensajeService.marcarComoLeidos(chatId, currentUserLogin);

        return ResponseEntity.noContent().build();
    }

    private void verificarPropiedadMensaje(Long mensajeId) {
        User currentUser = userService
            .getUserWithAuthorities()
            .orElseThrow(() -> new BadRequestAlertException("User not found", ENTITY_NAME, "usernotfound"));

        boolean isSysAdmin = currentUser
            .getAuthorities()
            .stream()
            .anyMatch(a -> a.getName().equals("ROLE_ADMIN"));

        if (!isSysAdmin) {
            mensajeRepository
                .findById(mensajeId)
                .ifPresent(mensaje -> {
                    if (mensaje.getCreador() == null || !currentUser.getLogin().equals(mensaje.getCreador().getLogin())) {
                        throw new BadRequestAlertException("Solo puedes editar tus propios mensajes", ENTITY_NAME, "accessdenied");
                    }
                });
        }
    }

    /**
     * Verifica que el usuario tiene acceso al chat.
     * - Si el chat pertenece a un curso: debe ser profesor o alumno del curso.
     * - Si es chat privado: debe ser admin del chat o estar en usuarioses.
     */
    private void verificarAccesoChat(Long chatId, String login) {
        if (SecurityUtils.hasCurrentUserThisAuthority("ROLE_ADMIN")) {
            return;
        }
        chatRepository
            .findById(chatId)
            .ifPresentOrElse(
                chat -> {
                    if (chat.getCurso() != null && chat.getCurso().getId() != null) {
                        // Chat de foro: verificar acceso al curso
                        if (!cursoRepository.tieneAcceso(chat.getCurso().getId(), login)) {
                            throw new BadRequestAlertException("No tienes acceso a este foro", ENTITY_NAME, "accessdenied");
                        }
                    } else {
                        // Chat privado: verificar que es admin o participante
                        boolean isAdmin = chat.getAdmin() != null && login.equals(chat.getAdmin().getLogin());
                        boolean isParticipant =
                            chat.getUsuarioses() != null &&
                            chat
                                .getUsuarioses()
                                .stream()
                                .anyMatch(u -> login.equals(u.getLogin()));
                        if (!isAdmin && !isParticipant) {
                            throw new BadRequestAlertException("No tienes acceso a este chat", ENTITY_NAME, "accessdenied");
                        }
                    }
                },
                () -> {
                    throw new BadRequestAlertException("Chat no encontrado", ENTITY_NAME, "chatnotfound");
                }
            );
    }
}
