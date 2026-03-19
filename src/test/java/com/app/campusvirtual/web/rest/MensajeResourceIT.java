package com.app.campusvirtual.web.rest;

import static com.app.campusvirtual.domain.MensajeAsserts.*;
import static com.app.campusvirtual.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.app.campusvirtual.IntegrationTest;
import com.app.campusvirtual.domain.Chat;
import com.app.campusvirtual.domain.Mensaje;
import com.app.campusvirtual.domain.User;
import com.app.campusvirtual.repository.MensajeRepository;
import com.app.campusvirtual.repository.UserRepository;
import com.app.campusvirtual.service.MensajeService;
import com.app.campusvirtual.service.dto.MensajeDTO;
import com.app.campusvirtual.service.mapper.MensajeMapper;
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
 * Integration tests for the {@link MensajeResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class MensajeResourceIT {

    private static final String DEFAULT_CONTENIDO = "AAAAAAAAAA";
    private static final String UPDATED_CONTENIDO = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_ENVIO = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_ENVIO = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_LEIDO = false;
    private static final Boolean UPDATED_LEIDO = true;

    private static final String ENTITY_API_URL = "/api/mensajes";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private MensajeRepository mensajeRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private MensajeRepository mensajeRepositoryMock;

    @Autowired
    private MensajeMapper mensajeMapper;

    @Mock
    private MensajeService mensajeServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restMensajeMockMvc;

    private Mensaje mensaje;

    private Mensaje insertedMensaje;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Mensaje createEntity(EntityManager em) {
        Mensaje mensaje = new Mensaje().contenido(DEFAULT_CONTENIDO).fechaEnvio(DEFAULT_FECHA_ENVIO).leido(DEFAULT_LEIDO);
        // Add required entity
        Chat chat;
        if (TestUtil.findAll(em, Chat.class).isEmpty()) {
            chat = ChatResourceIT.createEntity();
            em.persist(chat);
            em.flush();
        } else {
            chat = TestUtil.findAll(em, Chat.class).get(0);
        }
        mensaje.setChat(chat);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        mensaje.setCreador(user);
        return mensaje;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Mensaje createUpdatedEntity(EntityManager em) {
        Mensaje updatedMensaje = new Mensaje().contenido(UPDATED_CONTENIDO).fechaEnvio(UPDATED_FECHA_ENVIO).leido(UPDATED_LEIDO);
        // Add required entity
        Chat chat;
        if (TestUtil.findAll(em, Chat.class).isEmpty()) {
            chat = ChatResourceIT.createUpdatedEntity();
            em.persist(chat);
            em.flush();
        } else {
            chat = TestUtil.findAll(em, Chat.class).get(0);
        }
        updatedMensaje.setChat(chat);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        updatedMensaje.setCreador(user);
        return updatedMensaje;
    }

    @BeforeEach
    void initTest() {
        mensaje = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedMensaje != null) {
            mensajeRepository.delete(insertedMensaje);
            insertedMensaje = null;
        }
    }

    @Test
    @Transactional
    void createMensaje() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Mensaje
        MensajeDTO mensajeDTO = mensajeMapper.toDto(mensaje);
        var returnedMensajeDTO = om.readValue(
            restMensajeMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(mensajeDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            MensajeDTO.class
        );

        // Validate the Mensaje in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedMensaje = mensajeMapper.toEntity(returnedMensajeDTO);
        assertMensajeUpdatableFieldsEquals(returnedMensaje, getPersistedMensaje(returnedMensaje));

        insertedMensaje = returnedMensaje;
    }

    @Test
    @Transactional
    void createMensajeWithExistingId() throws Exception {
        // Create the Mensaje with an existing ID
        mensaje.setId(1L);
        MensajeDTO mensajeDTO = mensajeMapper.toDto(mensaje);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restMensajeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(mensajeDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Mensaje in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkContenidoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        mensaje.setContenido(null);

        // Create the Mensaje, which fails.
        MensajeDTO mensajeDTO = mensajeMapper.toDto(mensaje);

        restMensajeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(mensajeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkFechaEnvioIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        mensaje.setFechaEnvio(null);

        // Create the Mensaje, which fails.
        MensajeDTO mensajeDTO = mensajeMapper.toDto(mensaje);

        restMensajeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(mensajeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkLeidoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        mensaje.setLeido(null);

        // Create the Mensaje, which fails.
        MensajeDTO mensajeDTO = mensajeMapper.toDto(mensaje);

        restMensajeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(mensajeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllMensajes() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        // Get all the mensajeList
        restMensajeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(mensaje.getId().intValue())))
            .andExpect(jsonPath("$.[*].contenido").value(hasItem(DEFAULT_CONTENIDO)))
            .andExpect(jsonPath("$.[*].fechaEnvio").value(hasItem(DEFAULT_FECHA_ENVIO.toString())))
            .andExpect(jsonPath("$.[*].leido").value(hasItem(DEFAULT_LEIDO)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllMensajesWithEagerRelationshipsIsEnabled() throws Exception {
        when(mensajeServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restMensajeMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(mensajeServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllMensajesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(mensajeServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restMensajeMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(mensajeRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getMensaje() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        // Get the mensaje
        restMensajeMockMvc
            .perform(get(ENTITY_API_URL_ID, mensaje.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(mensaje.getId().intValue()))
            .andExpect(jsonPath("$.contenido").value(DEFAULT_CONTENIDO))
            .andExpect(jsonPath("$.fechaEnvio").value(DEFAULT_FECHA_ENVIO.toString()))
            .andExpect(jsonPath("$.leido").value(DEFAULT_LEIDO));
    }

    @Test
    @Transactional
    void getMensajesByIdFiltering() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        Long id = mensaje.getId();

        defaultMensajeFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultMensajeFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultMensajeFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllMensajesByContenidoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        // Get all the mensajeList where contenido equals to
        defaultMensajeFiltering("contenido.equals=" + DEFAULT_CONTENIDO, "contenido.equals=" + UPDATED_CONTENIDO);
    }

    @Test
    @Transactional
    void getAllMensajesByContenidoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        // Get all the mensajeList where contenido in
        defaultMensajeFiltering("contenido.in=" + DEFAULT_CONTENIDO + "," + UPDATED_CONTENIDO, "contenido.in=" + UPDATED_CONTENIDO);
    }

    @Test
    @Transactional
    void getAllMensajesByContenidoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        // Get all the mensajeList where contenido is not null
        defaultMensajeFiltering("contenido.specified=true", "contenido.specified=false");
    }

    @Test
    @Transactional
    void getAllMensajesByContenidoContainsSomething() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        // Get all the mensajeList where contenido contains
        defaultMensajeFiltering("contenido.contains=" + DEFAULT_CONTENIDO, "contenido.contains=" + UPDATED_CONTENIDO);
    }

    @Test
    @Transactional
    void getAllMensajesByContenidoNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        // Get all the mensajeList where contenido does not contain
        defaultMensajeFiltering("contenido.doesNotContain=" + UPDATED_CONTENIDO, "contenido.doesNotContain=" + DEFAULT_CONTENIDO);
    }

    @Test
    @Transactional
    void getAllMensajesByFechaEnvioIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        // Get all the mensajeList where fechaEnvio equals to
        defaultMensajeFiltering("fechaEnvio.equals=" + DEFAULT_FECHA_ENVIO, "fechaEnvio.equals=" + UPDATED_FECHA_ENVIO);
    }

    @Test
    @Transactional
    void getAllMensajesByFechaEnvioIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        // Get all the mensajeList where fechaEnvio in
        defaultMensajeFiltering("fechaEnvio.in=" + DEFAULT_FECHA_ENVIO + "," + UPDATED_FECHA_ENVIO, "fechaEnvio.in=" + UPDATED_FECHA_ENVIO);
    }

    @Test
    @Transactional
    void getAllMensajesByFechaEnvioIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        // Get all the mensajeList where fechaEnvio is not null
        defaultMensajeFiltering("fechaEnvio.specified=true", "fechaEnvio.specified=false");
    }

    @Test
    @Transactional
    void getAllMensajesByLeidoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        // Get all the mensajeList where leido equals to
        defaultMensajeFiltering("leido.equals=" + DEFAULT_LEIDO, "leido.equals=" + UPDATED_LEIDO);
    }

    @Test
    @Transactional
    void getAllMensajesByLeidoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        // Get all the mensajeList where leido in
        defaultMensajeFiltering("leido.in=" + DEFAULT_LEIDO + "," + UPDATED_LEIDO, "leido.in=" + UPDATED_LEIDO);
    }

    @Test
    @Transactional
    void getAllMensajesByLeidoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        // Get all the mensajeList where leido is not null
        defaultMensajeFiltering("leido.specified=true", "leido.specified=false");
    }

    @Test
    @Transactional
    void getAllMensajesByChatIsEqualToSomething() throws Exception {
        Chat chat;
        if (TestUtil.findAll(em, Chat.class).isEmpty()) {
            mensajeRepository.saveAndFlush(mensaje);
            chat = ChatResourceIT.createEntity();
        } else {
            chat = TestUtil.findAll(em, Chat.class).get(0);
        }
        em.persist(chat);
        em.flush();
        mensaje.setChat(chat);
        mensajeRepository.saveAndFlush(mensaje);
        Long chatId = chat.getId();
        // Get all the mensajeList where chat equals to chatId
        defaultMensajeShouldBeFound("chatId.equals=" + chatId);

        // Get all the mensajeList where chat equals to (chatId + 1)
        defaultMensajeShouldNotBeFound("chatId.equals=" + (chatId + 1));
    }

    @Test
    @Transactional
    void getAllMensajesByCreadorIsEqualToSomething() throws Exception {
        User creador;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            mensajeRepository.saveAndFlush(mensaje);
            creador = UserResourceIT.createEntity();
        } else {
            creador = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(creador);
        em.flush();
        mensaje.setCreador(creador);
        mensajeRepository.saveAndFlush(mensaje);
        Long creadorId = creador.getId();
        // Get all the mensajeList where creador equals to creadorId
        defaultMensajeShouldBeFound("creadorId.equals=" + creadorId);

        // Get all the mensajeList where creador equals to (creadorId + 1)
        defaultMensajeShouldNotBeFound("creadorId.equals=" + (creadorId + 1));
    }

    private void defaultMensajeFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultMensajeShouldBeFound(shouldBeFound);
        defaultMensajeShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultMensajeShouldBeFound(String filter) throws Exception {
        restMensajeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(mensaje.getId().intValue())))
            .andExpect(jsonPath("$.[*].contenido").value(hasItem(DEFAULT_CONTENIDO)))
            .andExpect(jsonPath("$.[*].fechaEnvio").value(hasItem(DEFAULT_FECHA_ENVIO.toString())))
            .andExpect(jsonPath("$.[*].leido").value(hasItem(DEFAULT_LEIDO)));

        // Check, that the count call also returns 1
        restMensajeMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultMensajeShouldNotBeFound(String filter) throws Exception {
        restMensajeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restMensajeMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingMensaje() throws Exception {
        // Get the mensaje
        restMensajeMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingMensaje() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the mensaje
        Mensaje updatedMensaje = mensajeRepository.findById(mensaje.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedMensaje are not directly saved in db
        em.detach(updatedMensaje);
        updatedMensaje.contenido(UPDATED_CONTENIDO).fechaEnvio(UPDATED_FECHA_ENVIO).leido(UPDATED_LEIDO);
        MensajeDTO mensajeDTO = mensajeMapper.toDto(updatedMensaje);

        restMensajeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, mensajeDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(mensajeDTO))
            )
            .andExpect(status().isOk());

        // Validate the Mensaje in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedMensajeToMatchAllProperties(updatedMensaje);
    }

    @Test
    @Transactional
    void putNonExistingMensaje() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mensaje.setId(longCount.incrementAndGet());

        // Create the Mensaje
        MensajeDTO mensajeDTO = mensajeMapper.toDto(mensaje);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMensajeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, mensajeDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(mensajeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Mensaje in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchMensaje() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mensaje.setId(longCount.incrementAndGet());

        // Create the Mensaje
        MensajeDTO mensajeDTO = mensajeMapper.toDto(mensaje);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMensajeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(mensajeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Mensaje in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamMensaje() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mensaje.setId(longCount.incrementAndGet());

        // Create the Mensaje
        MensajeDTO mensajeDTO = mensajeMapper.toDto(mensaje);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMensajeMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(mensajeDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Mensaje in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateMensajeWithPatch() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the mensaje using partial update
        Mensaje partialUpdatedMensaje = new Mensaje();
        partialUpdatedMensaje.setId(mensaje.getId());

        restMensajeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMensaje.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedMensaje))
            )
            .andExpect(status().isOk());

        // Validate the Mensaje in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMensajeUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedMensaje, mensaje), getPersistedMensaje(mensaje));
    }

    @Test
    @Transactional
    void fullUpdateMensajeWithPatch() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the mensaje using partial update
        Mensaje partialUpdatedMensaje = new Mensaje();
        partialUpdatedMensaje.setId(mensaje.getId());

        partialUpdatedMensaje.contenido(UPDATED_CONTENIDO).fechaEnvio(UPDATED_FECHA_ENVIO).leido(UPDATED_LEIDO);

        restMensajeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMensaje.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedMensaje))
            )
            .andExpect(status().isOk());

        // Validate the Mensaje in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMensajeUpdatableFieldsEquals(partialUpdatedMensaje, getPersistedMensaje(partialUpdatedMensaje));
    }

    @Test
    @Transactional
    void patchNonExistingMensaje() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mensaje.setId(longCount.incrementAndGet());

        // Create the Mensaje
        MensajeDTO mensajeDTO = mensajeMapper.toDto(mensaje);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMensajeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, mensajeDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(mensajeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Mensaje in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchMensaje() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mensaje.setId(longCount.incrementAndGet());

        // Create the Mensaje
        MensajeDTO mensajeDTO = mensajeMapper.toDto(mensaje);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMensajeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(mensajeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Mensaje in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamMensaje() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mensaje.setId(longCount.incrementAndGet());

        // Create the Mensaje
        MensajeDTO mensajeDTO = mensajeMapper.toDto(mensaje);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMensajeMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(mensajeDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Mensaje in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteMensaje() throws Exception {
        // Initialize the database
        insertedMensaje = mensajeRepository.saveAndFlush(mensaje);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the mensaje
        restMensajeMockMvc
            .perform(delete(ENTITY_API_URL_ID, mensaje.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return mensajeRepository.count();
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

    protected Mensaje getPersistedMensaje(Mensaje mensaje) {
        return mensajeRepository.findById(mensaje.getId()).orElseThrow();
    }

    protected void assertPersistedMensajeToMatchAllProperties(Mensaje expectedMensaje) {
        assertMensajeAllPropertiesEquals(expectedMensaje, getPersistedMensaje(expectedMensaje));
    }

    protected void assertPersistedMensajeToMatchUpdatableProperties(Mensaje expectedMensaje) {
        assertMensajeAllUpdatablePropertiesEquals(expectedMensaje, getPersistedMensaje(expectedMensaje));
    }
}
