package com.app.campusvirtual.web.rest;

import static com.app.campusvirtual.domain.TemaAsserts.*;
import static com.app.campusvirtual.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.app.campusvirtual.IntegrationTest;
import com.app.campusvirtual.domain.Curso;
import com.app.campusvirtual.domain.Tema;
import com.app.campusvirtual.repository.TemaRepository;
import com.app.campusvirtual.service.TemaService;
import com.app.campusvirtual.service.dto.TemaDTO;
import com.app.campusvirtual.service.mapper.TemaMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link TemaResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class TemaResourceIT {

    private static final String DEFAULT_TITULO = "AAAAAAAAAA";
    private static final String UPDATED_TITULO = "BBBBBBBBBB";

    private static final Integer DEFAULT_ORDEN = 1;
    private static final Integer UPDATED_ORDEN = 2;
    private static final Integer SMALLER_ORDEN = 1 - 1;

    private static final String ENTITY_API_URL = "/api/temas";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TemaRepository temaRepository;

    @Mock
    private TemaRepository temaRepositoryMock;

    @Autowired
    private TemaMapper temaMapper;

    @Mock
    private TemaService temaServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTemaMockMvc;

    private Tema tema;

    private Tema insertedTema;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Tema createEntity(EntityManager em) {
        Tema tema = new Tema().titulo(DEFAULT_TITULO).orden(DEFAULT_ORDEN);
        // Add required entity
        Curso curso;
        if (TestUtil.findAll(em, Curso.class).isEmpty()) {
            curso = CursoResourceIT.createEntity(em);
            em.persist(curso);
            em.flush();
        } else {
            curso = TestUtil.findAll(em, Curso.class).get(0);
        }
        tema.setCurso(curso);
        return tema;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Tema createUpdatedEntity(EntityManager em) {
        Tema updatedTema = new Tema().titulo(UPDATED_TITULO).orden(UPDATED_ORDEN);
        // Add required entity
        Curso curso;
        if (TestUtil.findAll(em, Curso.class).isEmpty()) {
            curso = CursoResourceIT.createUpdatedEntity(em);
            em.persist(curso);
            em.flush();
        } else {
            curso = TestUtil.findAll(em, Curso.class).get(0);
        }
        updatedTema.setCurso(curso);
        return updatedTema;
    }

    @BeforeEach
    void initTest() {
        tema = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedTema != null) {
            temaRepository.delete(insertedTema);
            insertedTema = null;
        }
    }

    @Test
    @Transactional
    void createTema() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Tema
        TemaDTO temaDTO = temaMapper.toDto(tema);
        var returnedTemaDTO = om.readValue(
            restTemaMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(temaDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TemaDTO.class
        );

        // Validate the Tema in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTema = temaMapper.toEntity(returnedTemaDTO);
        assertTemaUpdatableFieldsEquals(returnedTema, getPersistedTema(returnedTema));

        insertedTema = returnedTema;
    }

    @Test
    @Transactional
    void createTemaWithExistingId() throws Exception {
        // Create the Tema with an existing ID
        tema.setId(1L);
        TemaDTO temaDTO = temaMapper.toDto(tema);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restTemaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(temaDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Tema in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTituloIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tema.setTitulo(null);

        // Create the Tema, which fails.
        TemaDTO temaDTO = temaMapper.toDto(tema);

        restTemaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(temaDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkOrdenIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tema.setOrden(null);

        // Create the Tema, which fails.
        TemaDTO temaDTO = temaMapper.toDto(tema);

        restTemaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(temaDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllTemas() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        // Get all the temaList
        restTemaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(tema.getId().intValue())))
            .andExpect(jsonPath("$.[*].titulo").value(hasItem(DEFAULT_TITULO)))
            .andExpect(jsonPath("$.[*].orden").value(hasItem(DEFAULT_ORDEN)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTemasWithEagerRelationshipsIsEnabled() throws Exception {
        when(temaServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTemaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(temaServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTemasWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(temaServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTemaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(temaRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getTema() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        // Get the tema
        restTemaMockMvc
            .perform(get(ENTITY_API_URL_ID, tema.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(tema.getId().intValue()))
            .andExpect(jsonPath("$.titulo").value(DEFAULT_TITULO))
            .andExpect(jsonPath("$.orden").value(DEFAULT_ORDEN));
    }

    @Test
    @Transactional
    void getTemasByIdFiltering() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        Long id = tema.getId();

        defaultTemaFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultTemaFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultTemaFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllTemasByTituloIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        // Get all the temaList where titulo equals to
        defaultTemaFiltering("titulo.equals=" + DEFAULT_TITULO, "titulo.equals=" + UPDATED_TITULO);
    }

    @Test
    @Transactional
    void getAllTemasByTituloIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        // Get all the temaList where titulo in
        defaultTemaFiltering("titulo.in=" + DEFAULT_TITULO + "," + UPDATED_TITULO, "titulo.in=" + UPDATED_TITULO);
    }

    @Test
    @Transactional
    void getAllTemasByTituloIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        // Get all the temaList where titulo is not null
        defaultTemaFiltering("titulo.specified=true", "titulo.specified=false");
    }

    @Test
    @Transactional
    void getAllTemasByTituloContainsSomething() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        // Get all the temaList where titulo contains
        defaultTemaFiltering("titulo.contains=" + DEFAULT_TITULO, "titulo.contains=" + UPDATED_TITULO);
    }

    @Test
    @Transactional
    void getAllTemasByTituloNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        // Get all the temaList where titulo does not contain
        defaultTemaFiltering("titulo.doesNotContain=" + UPDATED_TITULO, "titulo.doesNotContain=" + DEFAULT_TITULO);
    }

    @Test
    @Transactional
    void getAllTemasByOrdenIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        // Get all the temaList where orden equals to
        defaultTemaFiltering("orden.equals=" + DEFAULT_ORDEN, "orden.equals=" + UPDATED_ORDEN);
    }

    @Test
    @Transactional
    void getAllTemasByOrdenIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        // Get all the temaList where orden in
        defaultTemaFiltering("orden.in=" + DEFAULT_ORDEN + "," + UPDATED_ORDEN, "orden.in=" + UPDATED_ORDEN);
    }

    @Test
    @Transactional
    void getAllTemasByOrdenIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        // Get all the temaList where orden is not null
        defaultTemaFiltering("orden.specified=true", "orden.specified=false");
    }

    @Test
    @Transactional
    void getAllTemasByOrdenIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        // Get all the temaList where orden is greater than or equal to
        defaultTemaFiltering("orden.greaterThanOrEqual=" + DEFAULT_ORDEN, "orden.greaterThanOrEqual=" + UPDATED_ORDEN);
    }

    @Test
    @Transactional
    void getAllTemasByOrdenIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        // Get all the temaList where orden is less than or equal to
        defaultTemaFiltering("orden.lessThanOrEqual=" + DEFAULT_ORDEN, "orden.lessThanOrEqual=" + SMALLER_ORDEN);
    }

    @Test
    @Transactional
    void getAllTemasByOrdenIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        // Get all the temaList where orden is less than
        defaultTemaFiltering("orden.lessThan=" + UPDATED_ORDEN, "orden.lessThan=" + DEFAULT_ORDEN);
    }

    @Test
    @Transactional
    void getAllTemasByOrdenIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        // Get all the temaList where orden is greater than
        defaultTemaFiltering("orden.greaterThan=" + SMALLER_ORDEN, "orden.greaterThan=" + DEFAULT_ORDEN);
    }

    @Test
    @Transactional
    void getAllTemasByCursoIsEqualToSomething() throws Exception {
        Curso curso;
        if (TestUtil.findAll(em, Curso.class).isEmpty()) {
            temaRepository.saveAndFlush(tema);
            curso = CursoResourceIT.createEntity(em);
        } else {
            curso = TestUtil.findAll(em, Curso.class).get(0);
        }
        em.persist(curso);
        em.flush();
        tema.setCurso(curso);
        temaRepository.saveAndFlush(tema);
        Long cursoId = curso.getId();
        // Get all the temaList where curso equals to cursoId
        defaultTemaShouldBeFound("cursoId.equals=" + cursoId);

        // Get all the temaList where curso equals to (cursoId + 1)
        defaultTemaShouldNotBeFound("cursoId.equals=" + (cursoId + 1));
    }

    private void defaultTemaFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultTemaShouldBeFound(shouldBeFound);
        defaultTemaShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultTemaShouldBeFound(String filter) throws Exception {
        restTemaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(tema.getId().intValue())))
            .andExpect(jsonPath("$.[*].titulo").value(hasItem(DEFAULT_TITULO)))
            .andExpect(jsonPath("$.[*].orden").value(hasItem(DEFAULT_ORDEN)));

        // Check, that the count call also returns 1
        restTemaMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultTemaShouldNotBeFound(String filter) throws Exception {
        restTemaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restTemaMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingTema() throws Exception {
        // Get the tema
        restTemaMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTema() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tema
        Tema updatedTema = temaRepository.findById(tema.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTema are not directly saved in db
        em.detach(updatedTema);
        updatedTema.titulo(UPDATED_TITULO).orden(UPDATED_ORDEN);
        TemaDTO temaDTO = temaMapper.toDto(updatedTema);

        restTemaMockMvc
            .perform(put(ENTITY_API_URL_ID, temaDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(temaDTO)))
            .andExpect(status().isOk());

        // Validate the Tema in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTemaToMatchAllProperties(updatedTema);
    }

    @Test
    @Transactional
    void putNonExistingTema() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tema.setId(longCount.incrementAndGet());

        // Create the Tema
        TemaDTO temaDTO = temaMapper.toDto(tema);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTemaMockMvc
            .perform(put(ENTITY_API_URL_ID, temaDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(temaDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Tema in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchTema() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tema.setId(longCount.incrementAndGet());

        // Create the Tema
        TemaDTO temaDTO = temaMapper.toDto(tema);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTemaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(temaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tema in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTema() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tema.setId(longCount.incrementAndGet());

        // Create the Tema
        TemaDTO temaDTO = temaMapper.toDto(tema);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTemaMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(temaDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Tema in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateTemaWithPatch() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tema using partial update
        Tema partialUpdatedTema = new Tema();
        partialUpdatedTema.setId(tema.getId());

        partialUpdatedTema.titulo(UPDATED_TITULO).orden(UPDATED_ORDEN);

        restTemaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTema.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTema))
            )
            .andExpect(status().isOk());

        // Validate the Tema in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTemaUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedTema, tema), getPersistedTema(tema));
    }

    @Test
    @Transactional
    void fullUpdateTemaWithPatch() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tema using partial update
        Tema partialUpdatedTema = new Tema();
        partialUpdatedTema.setId(tema.getId());

        partialUpdatedTema.titulo(UPDATED_TITULO).orden(UPDATED_ORDEN);

        restTemaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTema.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTema))
            )
            .andExpect(status().isOk());

        // Validate the Tema in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTemaUpdatableFieldsEquals(partialUpdatedTema, getPersistedTema(partialUpdatedTema));
    }

    @Test
    @Transactional
    void patchNonExistingTema() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tema.setId(longCount.incrementAndGet());

        // Create the Tema
        TemaDTO temaDTO = temaMapper.toDto(tema);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTemaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, temaDTO.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(temaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tema in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTema() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tema.setId(longCount.incrementAndGet());

        // Create the Tema
        TemaDTO temaDTO = temaMapper.toDto(tema);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTemaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(temaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tema in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTema() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tema.setId(longCount.incrementAndGet());

        // Create the Tema
        TemaDTO temaDTO = temaMapper.toDto(tema);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTemaMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(temaDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Tema in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteTema() throws Exception {
        // Initialize the database
        insertedTema = temaRepository.saveAndFlush(tema);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the tema
        restTemaMockMvc
            .perform(delete(ENTITY_API_URL_ID, tema.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return temaRepository.count();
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

    protected Tema getPersistedTema(Tema tema) {
        return temaRepository.findById(tema.getId()).orElseThrow();
    }

    protected void assertPersistedTemaToMatchAllProperties(Tema expectedTema) {
        assertTemaAllPropertiesEquals(expectedTema, getPersistedTema(expectedTema));
    }

    protected void assertPersistedTemaToMatchUpdatableProperties(Tema expectedTema) {
        assertTemaAllUpdatablePropertiesEquals(expectedTema, getPersistedTema(expectedTema));
    }
}
