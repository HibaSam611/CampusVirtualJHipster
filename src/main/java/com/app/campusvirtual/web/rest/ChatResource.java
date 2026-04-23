package com.app.campusvirtual.web.rest;

import com.app.campusvirtual.domain.User;
import com.app.campusvirtual.repository.ChatRepository;
import com.app.campusvirtual.repository.CursoRepository;
import com.app.campusvirtual.repository.UserRepository;
import com.app.campusvirtual.service.ChatQueryService;
import com.app.campusvirtual.service.ChatService;
import com.app.campusvirtual.service.UserService;
import com.app.campusvirtual.service.criteria.ChatCriteria;
import com.app.campusvirtual.service.dto.AdminUserDTO;
import com.app.campusvirtual.service.dto.ChatDTO;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.app.campusvirtual.domain.Chat}.
 */
@RestController
@RequestMapping("/api/chats")
public class ChatResource {

    private static final Logger LOG = LoggerFactory.getLogger(ChatResource.class);

    private static final String ENTITY_NAME = "chat";

    @Value("${jhipster.clientApp.name:campusvirtualmelit}")
    private String applicationName;

    private final ChatService chatService;

    private final ChatRepository chatRepository;

    private final ChatQueryService chatQueryService;

    private final UserService userService;

    private final UserRepository userRepository;

    private final CursoRepository cursoRepository;

    public ChatResource(
        ChatService chatService,
        ChatRepository chatRepository,
        ChatQueryService chatQueryService,
        UserService userService,
        UserRepository userRepository,
        CursoRepository cursoRepository
    ) {
        this.chatService = chatService;
        this.chatRepository = chatRepository;
        this.chatQueryService = chatQueryService;
        this.userService = userService;
        this.userRepository = userRepository;
        this.cursoRepository = cursoRepository;
    }

    /**
     * {@code POST  /chats} : Create a new chat.
     *
     * @param chatDTO the chatDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new chatDTO, or with status {@code 400 (Bad Request)} if the chat has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<ChatDTO> createChat(@Valid @RequestBody ChatDTO chatDTO) throws URISyntaxException {
        LOG.debug("REST request to save Chat : {}", chatDTO);
        if (chatDTO.getId() != null) {
            throw new BadRequestAlertException("A new chat cannot already have an ID", ENTITY_NAME, "idexists");
        }

        User user = userService
            .getUserWithAuthorities()
            .orElseThrow(() -> new BadRequestAlertException("Authenticated user not found", ENTITY_NAME, "usernotfound"));

        chatDTO.setAdmin(new UserDTO(user)); // Forzamos al creador real

        chatDTO = chatService.save(chatDTO);
        return ResponseEntity.created(new URI("/api/chats/" + chatDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, chatDTO.getId().toString()))
            .body(chatDTO);
    }

    /**
     * {@code PUT  /chats/:id} : Updates an existing chat.
     *
     * @param id the id of the chatDTO to save.
     * @param chatDTO the chatDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated chatDTO,
     * or with status {@code 400 (Bad Request)} if the chatDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the chatDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<ChatDTO> updateChat(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ChatDTO chatDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Chat : {}, {}", id, chatDTO);
        if (chatDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, chatDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!chatRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        // SEGURIDAD: Solo el admin del chat o un ROLE_ADMIN puede editarlo
        verificarAdminChat(id);

        chatDTO = chatService.update(chatDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, chatDTO.getId().toString()))
            .body(chatDTO);
    }

    /**
     * {@code PATCH  /chats/:id} : Partial updates given fields of an existing chat, field will ignore if it is null
     *
     * @param id the id of the chatDTO to save.
     * @param chatDTO the chatDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated chatDTO,
     * or with status {@code 400 (Bad Request)} if the chatDTO is not valid,
     * or with status {@code 404 (Not Found)} if the chatDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the chatDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<ChatDTO> partialUpdateChat(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ChatDTO chatDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Chat partially : {}, {}", id, chatDTO);
        if (chatDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, chatDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!chatRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        // SEGURIDAD: Solo el admin del chat o un ROLE_ADMIN puede editarlo
        verificarAdminChat(id);

        Optional<ChatDTO> result = chatService.partialUpdate(chatDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, chatDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /chats} : get all the Chats.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Chats in body.
     */
    @GetMapping("")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<ChatDTO>> getAllChats(
        ChatCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Chats by criteria: {}", criteria);

        // --- SOLUCIÓN: Filtrado de Seguridad ---
        // Obtenemos el login del usuario actual
        String currentUserLogin = userService
            .getUserWithAuthorities()
            .map(User::getLogin)
            .orElseThrow(() -> new BadRequestAlertException("User not found", ENTITY_NAME, "usernotfound"));

        // Modificamos el criteria para que solo busque chats donde:
        // El admin sea el usuario actual O el usuario esté en la lista de participantes
        // Nota: Esto asume que ChatCriteria tiene filtros para adminLogin y usuariosesLogin

        tech.jhipster.service.filter.StringFilter adminFilter = new tech.jhipster.service.filter.StringFilter();
        adminFilter.setEquals(currentUserLogin);

        // Dependiendo de cómo JHipster generó tus Criteria,
        // podrías necesitar aplicar un filtro OR complejo o usar el repositorio directamente.

        // Si quieres la solución más robusta y directa que use el Query que escribimos en el Repo:
        Page<ChatDTO> page = chatService.findAllFiltered(pageable);

        // NOTA: Para que 'chatService.findAllFiltered' funcione,
        // debemos añadirlo al ChatService (que es el siguiente archivo que me pasarás).

        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /chats/count} : count all the chats.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<Long> countChats(ChatCriteria criteria) {
        LOG.debug("REST request to count Chats by criteria: {}", criteria);
        return ResponseEntity.ok().body(chatQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /chats/:id} : get the "id" chat.
     *
     * @param id the id of the chatDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the chatDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<ChatDTO> getChat(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Chat : {}", id);

        // SEGURIDAD: Verificar que el usuario es participante del chat
        String currentUserLogin = userService
            .getUserWithAuthorities()
            .map(User::getLogin)
            .orElseThrow(() -> new BadRequestAlertException("User not found", ENTITY_NAME, "usernotfound"));

        Optional<ChatDTO> chatDTO = chatService.findOne(id);
        if (chatDTO.isPresent()) {
            ChatDTO chat = chatDTO.get();
            boolean isAdmin = chat.getAdmin() != null && currentUserLogin.equals(chat.getAdmin().getLogin());
            boolean isParticipant =
                chat.getUsuarioses() != null &&
                chat
                    .getUsuarioses()
                    .stream()
                    .anyMatch(u -> currentUserLogin.equals(u.getLogin()));
            boolean isSysAdmin = userService
                .getUserWithAuthorities()
                .map(u ->
                    u
                        .getAuthorities()
                        .stream()
                        .anyMatch(a -> a.getName().equals("ROLE_ADMIN"))
                )
                .orElse(false);

            // NUEVO: Si el chat pertenece a un curso (es un foro),
            // permitir acceso a cualquier miembro del curso (profesor o alumno matriculado)
            boolean isMiembroCurso = false;
            if (chat.getCurso() != null && chat.getCurso().getId() != null) {
                isMiembroCurso = cursoRepository.tieneAcceso(chat.getCurso().getId(), currentUserLogin);
            }

            if (!isAdmin && !isParticipant && !isSysAdmin && !isMiembroCurso) {
                throw new BadRequestAlertException("No tienes acceso a este chat", ENTITY_NAME, "accessdenied");
            }
        }

        return ResponseUtil.wrapOrNotFound(chatDTO);
    }

    /**
     * {@code DELETE  /chats/:id} : delete the "id" chat.
     *
     * @param id the id of the chatDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteChat(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Chat : {}", id);

        // SEGURIDAD: Solo el admin del chat o un ROLE_ADMIN puede borrarlo
        verificarAdminChat(id);

        chatService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code POST  /chats/get-or-create} : Get an existing 1-on-1 chat or create a new one.
     *
     * @param otherUserLogin the login of the user to chat with.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} or {@code 201 (Created)}.
     */
    @PostMapping("/get-or-create")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<ChatDTO> getOrCreateChat(@RequestBody String otherUserLogin) throws URISyntaxException {
        LOG.debug("REST request to get or create private Chat with : {}", otherUserLogin);

        // 1. Obtener usuario actual
        User currentUser = userService
            .getUserWithAuthorities()
            .orElseThrow(() -> new BadRequestAlertException("User not found", ENTITY_NAME, "usernotfound"));

        // 2. Delegar en el servicio la lógica de búsqueda/creación
        ChatDTO chatDTO = chatService.getOrCreatePrivateChat(currentUser.getLogin(), otherUserLogin);

        if (chatDTO.getId() == null) {
            // Es un chat nuevo
            chatDTO = chatService.save(chatDTO);
            return ResponseEntity.created(new URI("/api/chats/" + chatDTO.getId())).body(chatDTO);
        }

        return ResponseEntity.ok().body(chatDTO);
    }

    /**
     * {@code GET  /chats/available-users} : get users available for a new private chat.
     */
    @GetMapping("/available-users")
    @PreAuthorize("hasRole('ROLE_PROFESOR') or hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    @Transactional(readOnly = true)
    public ResponseEntity<List<AdminUserDTO>> getAvailableUsersForChat(
        @RequestParam(value = "query", defaultValue = "") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get available users for chat with query: {}", query);
        String currentUserLogin = userService
            .getUserWithAuthorities()
            .map(User::getLogin)
            .orElseThrow(() -> new BadRequestAlertException("User not found", ENTITY_NAME, "usernotfound"));

        Page<AdminUserDTO> page = userRepository.findUsersAvailableForPrivateChat(query, currentUserLogin, pageable).map(AdminUserDTO::new);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    // ======================================================================
    // MÉTODO AUXILIAR DE SEGURIDAD
    // ======================================================================

    /**
     * Verifica que el usuario actual sea el admin del chat o un ROLE_ADMIN del sistema.
     */
    private void verificarAdminChat(Long chatId) {
        User currentUser = userService
            .getUserWithAuthorities()
            .orElseThrow(() -> new BadRequestAlertException("User not found", ENTITY_NAME, "usernotfound"));

        boolean isSysAdmin = currentUser
            .getAuthorities()
            .stream()
            .anyMatch(a -> a.getName().equals("ROLE_ADMIN"));

        if (!isSysAdmin) {
            chatRepository
                .findById(chatId)
                .ifPresent(chat -> {
                    if (chat.getAdmin() == null || !currentUser.getLogin().equals(chat.getAdmin().getLogin())) {
                        throw new BadRequestAlertException(
                            "Solo el creador del chat puede realizar esta acción",
                            ENTITY_NAME,
                            "accessdenied"
                        );
                    }
                });
        }
    }
}
