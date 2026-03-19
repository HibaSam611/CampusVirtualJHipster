package com.app.campusvirtual.web.rest;

import static com.app.campusvirtual.domain.CursoAsserts.*;
import static com.app.campusvirtual.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.app.campusvirtual.IntegrationTest;
import com.app.campusvirtual.domain.Curso;
import com.app.campusvirtual.domain.User;
import com.app.campusvirtual.repository.CursoRepository;
import com.app.campusvirtual.repository.UserRepository;
import com.app.campusvirtual.service.CursoService;
import com.app.campusvirtual.service.dto.CursoDTO;
import com.app.campusvirtual.service.mapper.CursoMapper;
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
 * Integration tests for the {@link CursoResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class CursoResourceIT {

    private static final String DEFAULT_NOMBRE = "AAAAAAAAAA";
    private static final String UPDATED_NOMBRE = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPCION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPCION = "BBBBBBBBBB";

    private static final Boolean DEFAULT_ES_PUBLICO = false;
    private static final Boolean UPDATED_ES_PUBLICO = true;

    private static final String DEFAULT_CONTRASENA_ACCESO = "AAAAAAAAAA";
    private static final String UPDATED_CONTRASENA_ACCESO = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_CREACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_CREACION = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/cursos";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private CursoRepository cursoRepositoryMock;

    @Autowired
    private CursoMapper cursoMapper;

    @Mock
    private CursoService cursoServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCursoMockMvc;

    private Curso curso;

    private Curso insertedCurso;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Curso createEntity(EntityManager em) {
        Curso curso = new Curso()
            .nombre(DEFAULT_NOMBRE)
            .descripcion(DEFAULT_DESCRIPCION)
            .esPublico(DEFAULT_ES_PUBLICO)
            .contrasenaAcceso(DEFAULT_CONTRASENA_ACCESO)
            .fechaCreacion(DEFAULT_FECHA_CREACION);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        curso.setProfesor(user);
        return curso;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Curso createUpdatedEntity(EntityManager em) {
        Curso updatedCurso = new Curso()
            .nombre(UPDATED_NOMBRE)
            .descripcion(UPDATED_DESCRIPCION)
            .esPublico(UPDATED_ES_PUBLICO)
            .contrasenaAcceso(UPDATED_CONTRASENA_ACCESO)
            .fechaCreacion(UPDATED_FECHA_CREACION);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        updatedCurso.setProfesor(user);
        return updatedCurso;
    }

    @BeforeEach
    void initTest() {
        curso = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedCurso != null) {
            cursoRepository.delete(insertedCurso);
            insertedCurso = null;
        }
    }

    @Test
    @Transactional
    void createCurso() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Curso
        CursoDTO cursoDTO = cursoMapper.toDto(curso);
        var returnedCursoDTO = om.readValue(
            restCursoMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cursoDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            CursoDTO.class
        );

        // Validate the Curso in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedCurso = cursoMapper.toEntity(returnedCursoDTO);
        assertCursoUpdatableFieldsEquals(returnedCurso, getPersistedCurso(returnedCurso));

        insertedCurso = returnedCurso;
    }

    @Test
    @Transactional
    void createCursoWithExistingId() throws Exception {
        // Create the Curso with an existing ID
        curso.setId(1L);
        CursoDTO cursoDTO = cursoMapper.toDto(curso);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restCursoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cursoDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Curso in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNombreIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        curso.setNombre(null);

        // Create the Curso, which fails.
        CursoDTO cursoDTO = cursoMapper.toDto(curso);

        restCursoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cursoDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEsPublicoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        curso.setEsPublico(null);

        // Create the Curso, which fails.
        CursoDTO cursoDTO = cursoMapper.toDto(curso);

        restCursoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cursoDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkFechaCreacionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        curso.setFechaCreacion(null);

        // Create the Curso, which fails.
        CursoDTO cursoDTO = cursoMapper.toDto(curso);

        restCursoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cursoDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllCursos() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList
        restCursoMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(curso.getId().intValue())))
            .andExpect(jsonPath("$.[*].nombre").value(hasItem(DEFAULT_NOMBRE)))
            .andExpect(jsonPath("$.[*].descripcion").value(hasItem(DEFAULT_DESCRIPCION)))
            .andExpect(jsonPath("$.[*].esPublico").value(hasItem(DEFAULT_ES_PUBLICO)))
            .andExpect(jsonPath("$.[*].contrasenaAcceso").value(hasItem(DEFAULT_CONTRASENA_ACCESO)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCursosWithEagerRelationshipsIsEnabled() throws Exception {
        when(cursoServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCursoMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(cursoServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCursosWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(cursoServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCursoMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(cursoRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getCurso() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get the curso
        restCursoMockMvc
            .perform(get(ENTITY_API_URL_ID, curso.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(curso.getId().intValue()))
            .andExpect(jsonPath("$.nombre").value(DEFAULT_NOMBRE))
            .andExpect(jsonPath("$.descripcion").value(DEFAULT_DESCRIPCION))
            .andExpect(jsonPath("$.esPublico").value(DEFAULT_ES_PUBLICO))
            .andExpect(jsonPath("$.contrasenaAcceso").value(DEFAULT_CONTRASENA_ACCESO))
            .andExpect(jsonPath("$.fechaCreacion").value(DEFAULT_FECHA_CREACION.toString()));
    }

    @Test
    @Transactional
    void getCursosByIdFiltering() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        Long id = curso.getId();

        defaultCursoFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultCursoFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultCursoFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllCursosByNombreIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where nombre equals to
        defaultCursoFiltering("nombre.equals=" + DEFAULT_NOMBRE, "nombre.equals=" + UPDATED_NOMBRE);
    }

    @Test
    @Transactional
    void getAllCursosByNombreIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where nombre in
        defaultCursoFiltering("nombre.in=" + DEFAULT_NOMBRE + "," + UPDATED_NOMBRE, "nombre.in=" + UPDATED_NOMBRE);
    }

    @Test
    @Transactional
    void getAllCursosByNombreIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where nombre is not null
        defaultCursoFiltering("nombre.specified=true", "nombre.specified=false");
    }

    @Test
    @Transactional
    void getAllCursosByNombreContainsSomething() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where nombre contains
        defaultCursoFiltering("nombre.contains=" + DEFAULT_NOMBRE, "nombre.contains=" + UPDATED_NOMBRE);
    }

    @Test
    @Transactional
    void getAllCursosByNombreNotContainsSomething() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where nombre does not contain
        defaultCursoFiltering("nombre.doesNotContain=" + UPDATED_NOMBRE, "nombre.doesNotContain=" + DEFAULT_NOMBRE);
    }

    @Test
    @Transactional
    void getAllCursosByDescripcionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where descripcion equals to
        defaultCursoFiltering("descripcion.equals=" + DEFAULT_DESCRIPCION, "descripcion.equals=" + UPDATED_DESCRIPCION);
    }

    @Test
    @Transactional
    void getAllCursosByDescripcionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where descripcion in
        defaultCursoFiltering("descripcion.in=" + DEFAULT_DESCRIPCION + "," + UPDATED_DESCRIPCION, "descripcion.in=" + UPDATED_DESCRIPCION);
    }

    @Test
    @Transactional
    void getAllCursosByDescripcionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where descripcion is not null
        defaultCursoFiltering("descripcion.specified=true", "descripcion.specified=false");
    }

    @Test
    @Transactional
    void getAllCursosByDescripcionContainsSomething() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where descripcion contains
        defaultCursoFiltering("descripcion.contains=" + DEFAULT_DESCRIPCION, "descripcion.contains=" + UPDATED_DESCRIPCION);
    }

    @Test
    @Transactional
    void getAllCursosByDescripcionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where descripcion does not contain
        defaultCursoFiltering("descripcion.doesNotContain=" + UPDATED_DESCRIPCION, "descripcion.doesNotContain=" + DEFAULT_DESCRIPCION);
    }

    @Test
    @Transactional
    void getAllCursosByEsPublicoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where esPublico equals to
        defaultCursoFiltering("esPublico.equals=" + DEFAULT_ES_PUBLICO, "esPublico.equals=" + UPDATED_ES_PUBLICO);
    }

    @Test
    @Transactional
    void getAllCursosByEsPublicoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where esPublico in
        defaultCursoFiltering("esPublico.in=" + DEFAULT_ES_PUBLICO + "," + UPDATED_ES_PUBLICO, "esPublico.in=" + UPDATED_ES_PUBLICO);
    }

    @Test
    @Transactional
    void getAllCursosByEsPublicoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where esPublico is not null
        defaultCursoFiltering("esPublico.specified=true", "esPublico.specified=false");
    }

    @Test
    @Transactional
    void getAllCursosByContrasenaAccesoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where contrasenaAcceso equals to
        defaultCursoFiltering(
            "contrasenaAcceso.equals=" + DEFAULT_CONTRASENA_ACCESO,
            "contrasenaAcceso.equals=" + UPDATED_CONTRASENA_ACCESO
        );
    }

    @Test
    @Transactional
    void getAllCursosByContrasenaAccesoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where contrasenaAcceso in
        defaultCursoFiltering(
            "contrasenaAcceso.in=" + DEFAULT_CONTRASENA_ACCESO + "," + UPDATED_CONTRASENA_ACCESO,
            "contrasenaAcceso.in=" + UPDATED_CONTRASENA_ACCESO
        );
    }

    @Test
    @Transactional
    void getAllCursosByContrasenaAccesoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where contrasenaAcceso is not null
        defaultCursoFiltering("contrasenaAcceso.specified=true", "contrasenaAcceso.specified=false");
    }

    @Test
    @Transactional
    void getAllCursosByContrasenaAccesoContainsSomething() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where contrasenaAcceso contains
        defaultCursoFiltering(
            "contrasenaAcceso.contains=" + DEFAULT_CONTRASENA_ACCESO,
            "contrasenaAcceso.contains=" + UPDATED_CONTRASENA_ACCESO
        );
    }

    @Test
    @Transactional
    void getAllCursosByContrasenaAccesoNotContainsSomething() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where contrasenaAcceso does not contain
        defaultCursoFiltering(
            "contrasenaAcceso.doesNotContain=" + UPDATED_CONTRASENA_ACCESO,
            "contrasenaAcceso.doesNotContain=" + DEFAULT_CONTRASENA_ACCESO
        );
    }

    @Test
    @Transactional
    void getAllCursosByFechaCreacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where fechaCreacion equals to
        defaultCursoFiltering("fechaCreacion.equals=" + DEFAULT_FECHA_CREACION, "fechaCreacion.equals=" + UPDATED_FECHA_CREACION);
    }

    @Test
    @Transactional
    void getAllCursosByFechaCreacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where fechaCreacion in
        defaultCursoFiltering(
            "fechaCreacion.in=" + DEFAULT_FECHA_CREACION + "," + UPDATED_FECHA_CREACION,
            "fechaCreacion.in=" + UPDATED_FECHA_CREACION
        );
    }

    @Test
    @Transactional
    void getAllCursosByFechaCreacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        // Get all the cursoList where fechaCreacion is not null
        defaultCursoFiltering("fechaCreacion.specified=true", "fechaCreacion.specified=false");
    }

    @Test
    @Transactional
    void getAllCursosByProfesorIsEqualToSomething() throws Exception {
        User profesor;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            cursoRepository.saveAndFlush(curso);
            profesor = UserResourceIT.createEntity();
        } else {
            profesor = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(profesor);
        em.flush();
        curso.setProfesor(profesor);
        cursoRepository.saveAndFlush(curso);
        Long profesorId = profesor.getId();
        // Get all the cursoList where profesor equals to profesorId
        defaultCursoShouldBeFound("profesorId.equals=" + profesorId);

        // Get all the cursoList where profesor equals to (profesorId + 1)
        defaultCursoShouldNotBeFound("profesorId.equals=" + (profesorId + 1));
    }

    @Test
    @Transactional
    void getAllCursosByAlumnosIsEqualToSomething() throws Exception {
        User alumnos;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            cursoRepository.saveAndFlush(curso);
            alumnos = UserResourceIT.createEntity();
        } else {
            alumnos = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(alumnos);
        em.flush();
        curso.addAlumnos(alumnos);
        cursoRepository.saveAndFlush(curso);
        Long alumnosId = alumnos.getId();
        // Get all the cursoList where alumnos equals to alumnosId
        defaultCursoShouldBeFound("alumnosId.equals=" + alumnosId);

        // Get all the cursoList where alumnos equals to (alumnosId + 1)
        defaultCursoShouldNotBeFound("alumnosId.equals=" + (alumnosId + 1));
    }

    private void defaultCursoFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultCursoShouldBeFound(shouldBeFound);
        defaultCursoShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultCursoShouldBeFound(String filter) throws Exception {
        restCursoMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(curso.getId().intValue())))
            .andExpect(jsonPath("$.[*].nombre").value(hasItem(DEFAULT_NOMBRE)))
            .andExpect(jsonPath("$.[*].descripcion").value(hasItem(DEFAULT_DESCRIPCION)))
            .andExpect(jsonPath("$.[*].esPublico").value(hasItem(DEFAULT_ES_PUBLICO)))
            .andExpect(jsonPath("$.[*].contrasenaAcceso").value(hasItem(DEFAULT_CONTRASENA_ACCESO)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())));

        // Check, that the count call also returns 1
        restCursoMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultCursoShouldNotBeFound(String filter) throws Exception {
        restCursoMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restCursoMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingCurso() throws Exception {
        // Get the curso
        restCursoMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCurso() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the curso
        Curso updatedCurso = cursoRepository.findById(curso.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedCurso are not directly saved in db
        em.detach(updatedCurso);
        updatedCurso
            .nombre(UPDATED_NOMBRE)
            .descripcion(UPDATED_DESCRIPCION)
            .esPublico(UPDATED_ES_PUBLICO)
            .contrasenaAcceso(UPDATED_CONTRASENA_ACCESO)
            .fechaCreacion(UPDATED_FECHA_CREACION);
        CursoDTO cursoDTO = cursoMapper.toDto(updatedCurso);

        restCursoMockMvc
            .perform(
                put(ENTITY_API_URL_ID, cursoDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cursoDTO))
            )
            .andExpect(status().isOk());

        // Validate the Curso in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCursoToMatchAllProperties(updatedCurso);
    }

    @Test
    @Transactional
    void putNonExistingCurso() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        curso.setId(longCount.incrementAndGet());

        // Create the Curso
        CursoDTO cursoDTO = cursoMapper.toDto(curso);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCursoMockMvc
            .perform(
                put(ENTITY_API_URL_ID, cursoDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cursoDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Curso in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchCurso() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        curso.setId(longCount.incrementAndGet());

        // Create the Curso
        CursoDTO cursoDTO = cursoMapper.toDto(curso);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCursoMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(cursoDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Curso in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCurso() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        curso.setId(longCount.incrementAndGet());

        // Create the Curso
        CursoDTO cursoDTO = cursoMapper.toDto(curso);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCursoMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cursoDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Curso in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateCursoWithPatch() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the curso using partial update
        Curso partialUpdatedCurso = new Curso();
        partialUpdatedCurso.setId(curso.getId());

        partialUpdatedCurso.descripcion(UPDATED_DESCRIPCION).esPublico(UPDATED_ES_PUBLICO).contrasenaAcceso(UPDATED_CONTRASENA_ACCESO);

        restCursoMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCurso.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCurso))
            )
            .andExpect(status().isOk());

        // Validate the Curso in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCursoUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedCurso, curso), getPersistedCurso(curso));
    }

    @Test
    @Transactional
    void fullUpdateCursoWithPatch() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the curso using partial update
        Curso partialUpdatedCurso = new Curso();
        partialUpdatedCurso.setId(curso.getId());

        partialUpdatedCurso
            .nombre(UPDATED_NOMBRE)
            .descripcion(UPDATED_DESCRIPCION)
            .esPublico(UPDATED_ES_PUBLICO)
            .contrasenaAcceso(UPDATED_CONTRASENA_ACCESO)
            .fechaCreacion(UPDATED_FECHA_CREACION);

        restCursoMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCurso.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCurso))
            )
            .andExpect(status().isOk());

        // Validate the Curso in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCursoUpdatableFieldsEquals(partialUpdatedCurso, getPersistedCurso(partialUpdatedCurso));
    }

    @Test
    @Transactional
    void patchNonExistingCurso() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        curso.setId(longCount.incrementAndGet());

        // Create the Curso
        CursoDTO cursoDTO = cursoMapper.toDto(curso);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCursoMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, cursoDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(cursoDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Curso in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCurso() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        curso.setId(longCount.incrementAndGet());

        // Create the Curso
        CursoDTO cursoDTO = cursoMapper.toDto(curso);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCursoMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(cursoDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Curso in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCurso() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        curso.setId(longCount.incrementAndGet());

        // Create the Curso
        CursoDTO cursoDTO = cursoMapper.toDto(curso);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCursoMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(cursoDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Curso in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteCurso() throws Exception {
        // Initialize the database
        insertedCurso = cursoRepository.saveAndFlush(curso);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the curso
        restCursoMockMvc
            .perform(delete(ENTITY_API_URL_ID, curso.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return cursoRepository.count();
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

    protected Curso getPersistedCurso(Curso curso) {
        return cursoRepository.findById(curso.getId()).orElseThrow();
    }

    protected void assertPersistedCursoToMatchAllProperties(Curso expectedCurso) {
        assertCursoAllPropertiesEquals(expectedCurso, getPersistedCurso(expectedCurso));
    }

    protected void assertPersistedCursoToMatchUpdatableProperties(Curso expectedCurso) {
        assertCursoAllUpdatablePropertiesEquals(expectedCurso, getPersistedCurso(expectedCurso));
    }
}
