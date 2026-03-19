package com.app.campusvirtual.web.rest;

import static com.app.campusvirtual.domain.TareaAsserts.*;
import static com.app.campusvirtual.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.app.campusvirtual.IntegrationTest;
import com.app.campusvirtual.domain.Tarea;
import com.app.campusvirtual.domain.Tema;
import com.app.campusvirtual.repository.TareaRepository;
import com.app.campusvirtual.service.TareaService;
import com.app.campusvirtual.service.dto.TareaDTO;
import com.app.campusvirtual.service.mapper.TareaMapper;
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
 * Integration tests for the {@link TareaResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class TareaResourceIT {

    private static final String DEFAULT_TITULO = "AAAAAAAAAA";
    private static final String UPDATED_TITULO = "BBBBBBBBBB";

    private static final String DEFAULT_ENUNCIADO = "AAAAAAAAAA";
    private static final String UPDATED_ENUNCIADO = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_LIMITE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_LIMITE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/tareas";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TareaRepository tareaRepository;

    @Mock
    private TareaRepository tareaRepositoryMock;

    @Autowired
    private TareaMapper tareaMapper;

    @Mock
    private TareaService tareaServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTareaMockMvc;

    private Tarea tarea;

    private Tarea insertedTarea;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Tarea createEntity(EntityManager em) {
        Tarea tarea = new Tarea().titulo(DEFAULT_TITULO).enunciado(DEFAULT_ENUNCIADO).fechaLimite(DEFAULT_FECHA_LIMITE);
        // Add required entity
        Tema tema;
        if (TestUtil.findAll(em, Tema.class).isEmpty()) {
            tema = TemaResourceIT.createEntity(em);
            em.persist(tema);
            em.flush();
        } else {
            tema = TestUtil.findAll(em, Tema.class).get(0);
        }
        tarea.setTema(tema);
        return tarea;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Tarea createUpdatedEntity(EntityManager em) {
        Tarea updatedTarea = new Tarea().titulo(UPDATED_TITULO).enunciado(UPDATED_ENUNCIADO).fechaLimite(UPDATED_FECHA_LIMITE);
        // Add required entity
        Tema tema;
        if (TestUtil.findAll(em, Tema.class).isEmpty()) {
            tema = TemaResourceIT.createUpdatedEntity(em);
            em.persist(tema);
            em.flush();
        } else {
            tema = TestUtil.findAll(em, Tema.class).get(0);
        }
        updatedTarea.setTema(tema);
        return updatedTarea;
    }

    @BeforeEach
    void initTest() {
        tarea = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedTarea != null) {
            tareaRepository.delete(insertedTarea);
            insertedTarea = null;
        }
    }

    @Test
    @Transactional
    void createTarea() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Tarea
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);
        var returnedTareaDTO = om.readValue(
            restTareaMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tareaDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TareaDTO.class
        );

        // Validate the Tarea in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTarea = tareaMapper.toEntity(returnedTareaDTO);
        assertTareaUpdatableFieldsEquals(returnedTarea, getPersistedTarea(returnedTarea));

        insertedTarea = returnedTarea;
    }

    @Test
    @Transactional
    void createTareaWithExistingId() throws Exception {
        // Create the Tarea with an existing ID
        tarea.setId(1L);
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restTareaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tareaDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTituloIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tarea.setTitulo(null);

        // Create the Tarea, which fails.
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        restTareaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tareaDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkFechaLimiteIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tarea.setFechaLimite(null);

        // Create the Tarea, which fails.
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        restTareaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tareaDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllTareas() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        // Get all the tareaList
        restTareaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(tarea.getId().intValue())))
            .andExpect(jsonPath("$.[*].titulo").value(hasItem(DEFAULT_TITULO)))
            .andExpect(jsonPath("$.[*].enunciado").value(hasItem(DEFAULT_ENUNCIADO)))
            .andExpect(jsonPath("$.[*].fechaLimite").value(hasItem(DEFAULT_FECHA_LIMITE.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTareasWithEagerRelationshipsIsEnabled() throws Exception {
        when(tareaServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTareaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(tareaServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTareasWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(tareaServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTareaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(tareaRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getTarea() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        // Get the tarea
        restTareaMockMvc
            .perform(get(ENTITY_API_URL_ID, tarea.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(tarea.getId().intValue()))
            .andExpect(jsonPath("$.titulo").value(DEFAULT_TITULO))
            .andExpect(jsonPath("$.enunciado").value(DEFAULT_ENUNCIADO))
            .andExpect(jsonPath("$.fechaLimite").value(DEFAULT_FECHA_LIMITE.toString()));
    }

    @Test
    @Transactional
    void getTareasByIdFiltering() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        Long id = tarea.getId();

        defaultTareaFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultTareaFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultTareaFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllTareasByTituloIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        // Get all the tareaList where titulo equals to
        defaultTareaFiltering("titulo.equals=" + DEFAULT_TITULO, "titulo.equals=" + UPDATED_TITULO);
    }

    @Test
    @Transactional
    void getAllTareasByTituloIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        // Get all the tareaList where titulo in
        defaultTareaFiltering("titulo.in=" + DEFAULT_TITULO + "," + UPDATED_TITULO, "titulo.in=" + UPDATED_TITULO);
    }

    @Test
    @Transactional
    void getAllTareasByTituloIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        // Get all the tareaList where titulo is not null
        defaultTareaFiltering("titulo.specified=true", "titulo.specified=false");
    }

    @Test
    @Transactional
    void getAllTareasByTituloContainsSomething() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        // Get all the tareaList where titulo contains
        defaultTareaFiltering("titulo.contains=" + DEFAULT_TITULO, "titulo.contains=" + UPDATED_TITULO);
    }

    @Test
    @Transactional
    void getAllTareasByTituloNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        // Get all the tareaList where titulo does not contain
        defaultTareaFiltering("titulo.doesNotContain=" + UPDATED_TITULO, "titulo.doesNotContain=" + DEFAULT_TITULO);
    }

    @Test
    @Transactional
    void getAllTareasByFechaLimiteIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        // Get all the tareaList where fechaLimite equals to
        defaultTareaFiltering("fechaLimite.equals=" + DEFAULT_FECHA_LIMITE, "fechaLimite.equals=" + UPDATED_FECHA_LIMITE);
    }

    @Test
    @Transactional
    void getAllTareasByFechaLimiteIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        // Get all the tareaList where fechaLimite in
        defaultTareaFiltering(
            "fechaLimite.in=" + DEFAULT_FECHA_LIMITE + "," + UPDATED_FECHA_LIMITE,
            "fechaLimite.in=" + UPDATED_FECHA_LIMITE
        );
    }

    @Test
    @Transactional
    void getAllTareasByFechaLimiteIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        // Get all the tareaList where fechaLimite is not null
        defaultTareaFiltering("fechaLimite.specified=true", "fechaLimite.specified=false");
    }

    @Test
    @Transactional
    void getAllTareasByTemaIsEqualToSomething() throws Exception {
        Tema tema;
        if (TestUtil.findAll(em, Tema.class).isEmpty()) {
            tareaRepository.saveAndFlush(tarea);
            tema = TemaResourceIT.createEntity(em);
        } else {
            tema = TestUtil.findAll(em, Tema.class).get(0);
        }
        em.persist(tema);
        em.flush();
        tarea.setTema(tema);
        tareaRepository.saveAndFlush(tarea);
        Long temaId = tema.getId();
        // Get all the tareaList where tema equals to temaId
        defaultTareaShouldBeFound("temaId.equals=" + temaId);

        // Get all the tareaList where tema equals to (temaId + 1)
        defaultTareaShouldNotBeFound("temaId.equals=" + (temaId + 1));
    }

    private void defaultTareaFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultTareaShouldBeFound(shouldBeFound);
        defaultTareaShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultTareaShouldBeFound(String filter) throws Exception {
        restTareaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(tarea.getId().intValue())))
            .andExpect(jsonPath("$.[*].titulo").value(hasItem(DEFAULT_TITULO)))
            .andExpect(jsonPath("$.[*].enunciado").value(hasItem(DEFAULT_ENUNCIADO)))
            .andExpect(jsonPath("$.[*].fechaLimite").value(hasItem(DEFAULT_FECHA_LIMITE.toString())));

        // Check, that the count call also returns 1
        restTareaMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultTareaShouldNotBeFound(String filter) throws Exception {
        restTareaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restTareaMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingTarea() throws Exception {
        // Get the tarea
        restTareaMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTarea() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tarea
        Tarea updatedTarea = tareaRepository.findById(tarea.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTarea are not directly saved in db
        em.detach(updatedTarea);
        updatedTarea.titulo(UPDATED_TITULO).enunciado(UPDATED_ENUNCIADO).fechaLimite(UPDATED_FECHA_LIMITE);
        TareaDTO tareaDTO = tareaMapper.toDto(updatedTarea);

        restTareaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tareaDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tareaDTO))
            )
            .andExpect(status().isOk());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTareaToMatchAllProperties(updatedTarea);
    }

    @Test
    @Transactional
    void putNonExistingTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tarea.setId(longCount.incrementAndGet());

        // Create the Tarea
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTareaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tareaDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tareaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tarea.setId(longCount.incrementAndGet());

        // Create the Tarea
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTareaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(tareaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tarea.setId(longCount.incrementAndGet());

        // Create the Tarea
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTareaMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tareaDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateTareaWithPatch() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tarea using partial update
        Tarea partialUpdatedTarea = new Tarea();
        partialUpdatedTarea.setId(tarea.getId());

        partialUpdatedTarea.enunciado(UPDATED_ENUNCIADO);

        restTareaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTarea.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTarea))
            )
            .andExpect(status().isOk());

        // Validate the Tarea in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTareaUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedTarea, tarea), getPersistedTarea(tarea));
    }

    @Test
    @Transactional
    void fullUpdateTareaWithPatch() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tarea using partial update
        Tarea partialUpdatedTarea = new Tarea();
        partialUpdatedTarea.setId(tarea.getId());

        partialUpdatedTarea.titulo(UPDATED_TITULO).enunciado(UPDATED_ENUNCIADO).fechaLimite(UPDATED_FECHA_LIMITE);

        restTareaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTarea.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTarea))
            )
            .andExpect(status().isOk());

        // Validate the Tarea in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTareaUpdatableFieldsEquals(partialUpdatedTarea, getPersistedTarea(partialUpdatedTarea));
    }

    @Test
    @Transactional
    void patchNonExistingTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tarea.setId(longCount.incrementAndGet());

        // Create the Tarea
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTareaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, tareaDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tareaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tarea.setId(longCount.incrementAndGet());

        // Create the Tarea
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTareaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tareaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tarea.setId(longCount.incrementAndGet());

        // Create the Tarea
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTareaMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(tareaDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteTarea() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the tarea
        restTareaMockMvc
            .perform(delete(ENTITY_API_URL_ID, tarea.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return tareaRepository.count();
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

    protected Tarea getPersistedTarea(Tarea tarea) {
        return tareaRepository.findById(tarea.getId()).orElseThrow();
    }

    protected void assertPersistedTareaToMatchAllProperties(Tarea expectedTarea) {
        assertTareaAllPropertiesEquals(expectedTarea, getPersistedTarea(expectedTarea));
    }

    protected void assertPersistedTareaToMatchUpdatableProperties(Tarea expectedTarea) {
        assertTareaAllUpdatablePropertiesEquals(expectedTarea, getPersistedTarea(expectedTarea));
    }
}
