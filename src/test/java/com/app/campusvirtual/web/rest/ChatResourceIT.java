package com.app.campusvirtual.web.rest;

import static com.app.campusvirtual.domain.ChatAsserts.*;
import static com.app.campusvirtual.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.app.campusvirtual.IntegrationTest;
import com.app.campusvirtual.domain.Chat;
import com.app.campusvirtual.domain.Curso;
import com.app.campusvirtual.domain.User;
import com.app.campusvirtual.repository.ChatRepository;
import com.app.campusvirtual.repository.UserRepository;
import com.app.campusvirtual.service.ChatService;
import com.app.campusvirtual.service.dto.ChatDTO;
import com.app.campusvirtual.service.mapper.ChatMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link ChatResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ChatResourceIT {

    private static final String DEFAULT_NOMBRE = "AAAAAAAAAA";
    private static final String UPDATED_NOMBRE = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_CREACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_CREACION = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/chats";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private ChatRepository chatRepositoryMock;

    @Autowired
    private ChatMapper chatMapper;

    @Mock
    private ChatService chatServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restChatMockMvc;

    private Chat chat;

    private Chat insertedChat;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Chat createEntity() {
        return new Chat().nombre(DEFAULT_NOMBRE).fechaCreacion(DEFAULT_FECHA_CREACION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Chat createUpdatedEntity() {
        return new Chat().nombre(UPDATED_NOMBRE).fechaCreacion(UPDATED_FECHA_CREACION);
    }

    @BeforeEach
    void initTest() {
        chat = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedChat != null) {
            chatRepository.delete(insertedChat);
            insertedChat = null;
        }
    }

    @Test
    @Transactional
    void createChat() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Chat
        ChatDTO chatDTO = chatMapper.toDto(chat);
        var returnedChatDTO = om.readValue(
            restChatMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chatDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ChatDTO.class
        );

        // Validate the Chat in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedChat = chatMapper.toEntity(returnedChatDTO);
        assertChatUpdatableFieldsEquals(returnedChat, getPersistedChat(returnedChat));

        insertedChat = returnedChat;
    }

    @Test
    @Transactional
    void createChatWithExistingId() throws Exception {
        // Create the Chat with an existing ID
        chat.setId(1L);
        ChatDTO chatDTO = chatMapper.toDto(chat);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restChatMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chatDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Chat in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkFechaCreacionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        chat.setFechaCreacion(null);

        // Create the Chat, which fails.
        ChatDTO chatDTO = chatMapper.toDto(chat);

        restChatMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chatDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllChats() throws Exception {
        // Initialize the database
        insertedChat = chatRepository.saveAndFlush(chat);

        // Get all the chatList
        restChatMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(chat.getId().intValue())))
            .andExpect(jsonPath("$.[*].nombre").value(hasItem(DEFAULT_NOMBRE)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllChatsWithEagerRelationshipsIsEnabled() throws Exception {
        when(chatServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restChatMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(chatServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllChatsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(chatServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restChatMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(chatRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getChat() throws Exception {
        // Initialize the database
        insertedChat = chatRepository.saveAndFlush(chat);

        // Get the chat
        restChatMockMvc
            .perform(get(ENTITY_API_URL_ID, chat.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(chat.getId().intValue()))
            .andExpect(jsonPath("$.nombre").value(DEFAULT_NOMBRE))
            .andExpect(jsonPath("$.fechaCreacion").value(DEFAULT_FECHA_CREACION.toString()));
    }

    @Test
    @Transactional
    void getChatsByIdFiltering() throws Exception {
        // Initialize the database
        insertedChat = chatRepository.saveAndFlush(chat);

        Long id = chat.getId();

        defaultChatFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultChatFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultChatFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllChatsByNombreIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedChat = chatRepository.saveAndFlush(chat);

        // Get all the chatList where nombre equals to
        defaultChatFiltering("nombre.equals=" + DEFAULT_NOMBRE, "nombre.equals=" + UPDATED_NOMBRE);
    }

    @Test
    @Transactional
    void getAllChatsByNombreIsInShouldWork() throws Exception {
        // Initialize the database
        insertedChat = chatRepository.saveAndFlush(chat);

        // Get all the chatList where nombre in
        defaultChatFiltering("nombre.in=" + DEFAULT_NOMBRE + "," + UPDATED_NOMBRE, "nombre.in=" + UPDATED_NOMBRE);
    }

    @Test
    @Transactional
    void getAllChatsByNombreIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedChat = chatRepository.saveAndFlush(chat);

        // Get all the chatList where nombre is not null
        defaultChatFiltering("nombre.specified=true", "nombre.specified=false");
    }

    @Test
    @Transactional
    void getAllChatsByNombreContainsSomething() throws Exception {
        // Initialize the database
        insertedChat = chatRepository.saveAndFlush(chat);

        // Get all the chatList where nombre contains
        defaultChatFiltering("nombre.contains=" + DEFAULT_NOMBRE, "nombre.contains=" + UPDATED_NOMBRE);
    }

    @Test
    @Transactional
    void getAllChatsByNombreNotContainsSomething() throws Exception {
        // Initialize the database
        insertedChat = chatRepository.saveAndFlush(chat);

        // Get all the chatList where nombre does not contain
        defaultChatFiltering("nombre.doesNotContain=" + UPDATED_NOMBRE, "nombre.doesNotContain=" + DEFAULT_NOMBRE);
    }

    @Test
    @Transactional
    void getAllChatsByFechaCreacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedChat = chatRepository.saveAndFlush(chat);

        // Get all the chatList where fechaCreacion equals to
        defaultChatFiltering("fechaCreacion.equals=" + DEFAULT_FECHA_CREACION, "fechaCreacion.equals=" + UPDATED_FECHA_CREACION);
    }

    @Test
    @Transactional
    void getAllChatsByFechaCreacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedChat = chatRepository.saveAndFlush(chat);

        // Get all the chatList where fechaCreacion in
        defaultChatFiltering(
            "fechaCreacion.in=" + DEFAULT_FECHA_CREACION + "," + UPDATED_FECHA_CREACION,
            "fechaCreacion.in=" + UPDATED_FECHA_CREACION
        );
    }

    @Test
    @Transactional
    void getAllChatsByFechaCreacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedChat = chatRepository.saveAndFlush(chat);

        // Get all the chatList where fechaCreacion is not null
        defaultChatFiltering("fechaCreacion.specified=true", "fechaCreacion.specified=false");
    }

    @Test
    @Transactional
    void getAllChatsByCursoIsEqualToSomething() throws Exception {
        Curso curso;
        if (TestUtil.findAll(em, Curso.class).isEmpty()) {
            chatRepository.saveAndFlush(chat);
            curso = CursoResourceIT.createEntity(em);
        } else {
            curso = TestUtil.findAll(em, Curso.class).get(0);
        }
        em.persist(curso);
        em.flush();
        chat.setCurso(curso);
        chatRepository.saveAndFlush(chat);
        Long cursoId = curso.getId();
        // Get all the chatList where curso equals to cursoId
        defaultChatShouldBeFound("cursoId.equals=" + cursoId);

        // Get all the chatList where curso equals to (cursoId + 1)
        defaultChatShouldNotBeFound("cursoId.equals=" + (cursoId + 1));
    }

    @Test
    @Transactional
    void getAllChatsByAdminIsEqualToSomething() throws Exception {
        User admin;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            chatRepository.saveAndFlush(chat);
            admin = UserResourceIT.createEntity();
        } else {
            admin = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(admin);
        em.flush();
        chat.setAdmin(admin);
        chatRepository.saveAndFlush(chat);
        Long adminId = admin.getId();
        // Get all the chatList where admin equals to adminId
        defaultChatShouldBeFound("adminId.equals=" + adminId);

        // Get all the chatList where admin equals to (adminId + 1)
        defaultChatShouldNotBeFound("adminId.equals=" + (adminId + 1));
    }

    @Test
    @Transactional
    void getAllChatsByUsuariosIsEqualToSomething() throws Exception {
        User usuarios;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            chatRepository.saveAndFlush(chat);
            usuarios = UserResourceIT.createEntity();
        } else {
            usuarios = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(usuarios);
        em.flush();
        chat.addUsuarios(usuarios);
        chatRepository.saveAndFlush(chat);
        Long usuariosId = usuarios.getId();
        // Get all the chatList where usuarios equals to usuariosId
        defaultChatShouldBeFound("usuariosId.equals=" + usuariosId);

        // Get all the chatList where usuarios equals to (usuariosId + 1)
        defaultChatShouldNotBeFound("usuariosId.equals=" + (usuariosId + 1));
    }

    private void defaultChatFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultChatShouldBeFound(shouldBeFound);
        defaultChatShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultChatShouldBeFound(String filter) throws Exception {
        restChatMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(chat.getId().intValue())))
            .andExpect(jsonPath("$.[*].nombre").value(hasItem(DEFAULT_NOMBRE)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())));

        // Check, that the count call also returns 1
        restChatMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultChatShouldNotBeFound(String filter) throws Exception {
        restChatMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restChatMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingChat() throws Exception {
        // Get the chat
        restChatMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingChat() throws Exception {
        // Initialize the database
        insertedChat = chatRepository.saveAndFlush(chat);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the chat
        Chat updatedChat = chatRepository.findById(chat.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedChat are not directly saved in db
        em.detach(updatedChat);
        updatedChat.nombre(UPDATED_NOMBRE).fechaCreacion(UPDATED_FECHA_CREACION);
        ChatDTO chatDTO = chatMapper.toDto(updatedChat);

        restChatMockMvc
            .perform(put(ENTITY_API_URL_ID, chatDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chatDTO)))
            .andExpect(status().isOk());

        // Validate the Chat in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedChatToMatchAllProperties(updatedChat);
    }

    @Test
    @Transactional
    void putNonExistingChat() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chat.setId(longCount.incrementAndGet());

        // Create the Chat
        ChatDTO chatDTO = chatMapper.toDto(chat);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restChatMockMvc
            .perform(put(ENTITY_API_URL_ID, chatDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chatDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Chat in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchChat() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chat.setId(longCount.incrementAndGet());

        // Create the Chat
        ChatDTO chatDTO = chatMapper.toDto(chat);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChatMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(chatDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Chat in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamChat() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chat.setId(longCount.incrementAndGet());

        // Create the Chat
        ChatDTO chatDTO = chatMapper.toDto(chat);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChatMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chatDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Chat in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateChatWithPatch() throws Exception {
        // Initialize the database
        insertedChat = chatRepository.saveAndFlush(chat);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the chat using partial update
        Chat partialUpdatedChat = new Chat();
        partialUpdatedChat.setId(chat.getId());

        partialUpdatedChat.fechaCreacion(UPDATED_FECHA_CREACION);

        restChatMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedChat.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedChat))
            )
            .andExpect(status().isOk());

        // Validate the Chat in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertChatUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedChat, chat), getPersistedChat(chat));
    }

    @Test
    @Transactional
    void fullUpdateChatWithPatch() throws Exception {
        // Initialize the database
        insertedChat = chatRepository.saveAndFlush(chat);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the chat using partial update
        Chat partialUpdatedChat = new Chat();
        partialUpdatedChat.setId(chat.getId());

        partialUpdatedChat.nombre(UPDATED_NOMBRE).fechaCreacion(UPDATED_FECHA_CREACION);

        restChatMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedChat.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedChat))
            )
            .andExpect(status().isOk());

        // Validate the Chat in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertChatUpdatableFieldsEquals(partialUpdatedChat, getPersistedChat(partialUpdatedChat));
    }

    @Test
    @Transactional
    void patchNonExistingChat() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chat.setId(longCount.incrementAndGet());

        // Create the Chat
        ChatDTO chatDTO = chatMapper.toDto(chat);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restChatMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, chatDTO.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(chatDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Chat in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchChat() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chat.setId(longCount.incrementAndGet());

        // Create the Chat
        ChatDTO chatDTO = chatMapper.toDto(chat);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChatMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(chatDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Chat in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamChat() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chat.setId(longCount.incrementAndGet());

        // Create the Chat
        ChatDTO chatDTO = chatMapper.toDto(chat);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChatMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(chatDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Chat in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteChat() throws Exception {
        // Initialize the database
        insertedChat = chatRepository.saveAndFlush(chat);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the chat
        restChatMockMvc
            .perform(delete(ENTITY_API_URL_ID, chat.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return chatRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Chat getPersistedChat(Chat chat) {
        return chatRepository.findById(chat.getId()).orElseThrow();
    }

    protected void assertPersistedChatToMatchAllProperties(Chat expectedChat) {
        assertChatAllPropertiesEquals(expectedChat, getPersistedChat(expectedChat));
    }

    protected void assertPersistedChatToMatchUpdatableProperties(Chat expectedChat) {
        assertChatAllUpdatablePropertiesEquals(expectedChat, getPersistedChat(expectedChat));
    }
}
