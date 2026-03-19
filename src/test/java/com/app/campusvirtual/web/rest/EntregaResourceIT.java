package com.app.campusvirtual.web.rest;

import static com.app.campusvirtual.domain.EntregaAsserts.*;
import static com.app.campusvirtual.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.app.campusvirtual.IntegrationTest;
import com.app.campusvirtual.domain.Entrega;
import com.app.campusvirtual.domain.Tarea;
import com.app.campusvirtual.domain.User;
import com.app.campusvirtual.domain.enumeration.EstadoEntrega;
import com.app.campusvirtual.repository.EntregaRepository;
import com.app.campusvirtual.repository.UserRepository;
import com.app.campusvirtual.service.EntregaService;
import com.app.campusvirtual.service.dto.EntregaDTO;
import com.app.campusvirtual.service.mapper.EntregaMapper;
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
 * Integration tests for the {@link EntregaResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class EntregaResourceIT {

    private static final Instant DEFAULT_FECHA_INICIO = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_INICIO = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_FECHA_ENTREGA = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_ENTREGA = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_RUTA_ARCHIVO = "AAAAAAAAAA";
    private static final String UPDATED_RUTA_ARCHIVO = "BBBBBBBBBB";

    private static final Double DEFAULT_NOTA = 0D;
    private static final Double UPDATED_NOTA = 1D;
    private static final Double SMALLER_NOTA = 0D - 1D;

    private static final String DEFAULT_FEEDBACK_PROFESOR = "AAAAAAAAAA";
    private static final String UPDATED_FEEDBACK_PROFESOR = "BBBBBBBBBB";

    private static final EstadoEntrega DEFAULT_ESTADO = EstadoEntrega.PENDIENTE;
    private static final EstadoEntrega UPDATED_ESTADO = EstadoEntrega.ENTREGADO;

    private static final String ENTITY_API_URL = "/api/entregas";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private EntregaRepository entregaRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private EntregaRepository entregaRepositoryMock;

    @Autowired
    private EntregaMapper entregaMapper;

    @Mock
    private EntregaService entregaServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restEntregaMockMvc;

    private Entrega entrega;

    private Entrega insertedEntrega;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Entrega createEntity(EntityManager em) {
        Entrega entrega = new Entrega()
            .fechaInicio(DEFAULT_FECHA_INICIO)
            .fechaEntrega(DEFAULT_FECHA_ENTREGA)
            .rutaArchivo(DEFAULT_RUTA_ARCHIVO)
            .nota(DEFAULT_NOTA)
            .feedbackProfesor(DEFAULT_FEEDBACK_PROFESOR)
            .estado(DEFAULT_ESTADO);
        // Add required entity
        Tarea tarea;
        if (TestUtil.findAll(em, Tarea.class).isEmpty()) {
            tarea = TareaResourceIT.createEntity(em);
            em.persist(tarea);
            em.flush();
        } else {
            tarea = TestUtil.findAll(em, Tarea.class).get(0);
        }
        entrega.setTarea(tarea);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        entrega.setAlumno(user);
        return entrega;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Entrega createUpdatedEntity(EntityManager em) {
        Entrega updatedEntrega = new Entrega()
            .fechaInicio(UPDATED_FECHA_INICIO)
            .fechaEntrega(UPDATED_FECHA_ENTREGA)
            .rutaArchivo(UPDATED_RUTA_ARCHIVO)
            .nota(UPDATED_NOTA)
            .feedbackProfesor(UPDATED_FEEDBACK_PROFESOR)
            .estado(UPDATED_ESTADO);
        // Add required entity
        Tarea tarea;
        if (TestUtil.findAll(em, Tarea.class).isEmpty()) {
            tarea = TareaResourceIT.createUpdatedEntity(em);
            em.persist(tarea);
            em.flush();
        } else {
            tarea = TestUtil.findAll(em, Tarea.class).get(0);
        }
        updatedEntrega.setTarea(tarea);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        updatedEntrega.setAlumno(user);
        return updatedEntrega;
    }

    @BeforeEach
    void initTest() {
        entrega = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedEntrega != null) {
            entregaRepository.delete(insertedEntrega);
            insertedEntrega = null;
        }
    }

    @Test
    @Transactional
    void createEntrega() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Entrega
        EntregaDTO entregaDTO = entregaMapper.toDto(entrega);
        var returnedEntregaDTO = om.readValue(
            restEntregaMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(entregaDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            EntregaDTO.class
        );

        // Validate the Entrega in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedEntrega = entregaMapper.toEntity(returnedEntregaDTO);
        assertEntregaUpdatableFieldsEquals(returnedEntrega, getPersistedEntrega(returnedEntrega));

        insertedEntrega = returnedEntrega;
    }

    @Test
    @Transactional
    void createEntregaWithExistingId() throws Exception {
        // Create the Entrega with an existing ID
        entrega.setId(1L);
        EntregaDTO entregaDTO = entregaMapper.toDto(entrega);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restEntregaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(entregaDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Entrega in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkFechaEntregaIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        entrega.setFechaEntrega(null);

        // Create the Entrega, which fails.
        EntregaDTO entregaDTO = entregaMapper.toDto(entrega);

        restEntregaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(entregaDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkRutaArchivoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        entrega.setRutaArchivo(null);

        // Create the Entrega, which fails.
        EntregaDTO entregaDTO = entregaMapper.toDto(entrega);

        restEntregaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(entregaDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEstadoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        entrega.setEstado(null);

        // Create the Entrega, which fails.
        EntregaDTO entregaDTO = entregaMapper.toDto(entrega);

        restEntregaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(entregaDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllEntregas() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList
        restEntregaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(entrega.getId().intValue())))
            .andExpect(jsonPath("$.[*].fechaInicio").value(hasItem(DEFAULT_FECHA_INICIO.toString())))
            .andExpect(jsonPath("$.[*].fechaEntrega").value(hasItem(DEFAULT_FECHA_ENTREGA.toString())))
            .andExpect(jsonPath("$.[*].rutaArchivo").value(hasItem(DEFAULT_RUTA_ARCHIVO)))
            .andExpect(jsonPath("$.[*].nota").value(hasItem(DEFAULT_NOTA)))
            .andExpect(jsonPath("$.[*].feedbackProfesor").value(hasItem(DEFAULT_FEEDBACK_PROFESOR)))
            .andExpect(jsonPath("$.[*].estado").value(hasItem(DEFAULT_ESTADO.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllEntregasWithEagerRelationshipsIsEnabled() throws Exception {
        when(entregaServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restEntregaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(entregaServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllEntregasWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(entregaServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restEntregaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(entregaRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getEntrega() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get the entrega
        restEntregaMockMvc
            .perform(get(ENTITY_API_URL_ID, entrega.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(entrega.getId().intValue()))
            .andExpect(jsonPath("$.fechaInicio").value(DEFAULT_FECHA_INICIO.toString()))
            .andExpect(jsonPath("$.fechaEntrega").value(DEFAULT_FECHA_ENTREGA.toString()))
            .andExpect(jsonPath("$.rutaArchivo").value(DEFAULT_RUTA_ARCHIVO))
            .andExpect(jsonPath("$.nota").value(DEFAULT_NOTA))
            .andExpect(jsonPath("$.feedbackProfesor").value(DEFAULT_FEEDBACK_PROFESOR))
            .andExpect(jsonPath("$.estado").value(DEFAULT_ESTADO.toString()));
    }

    @Test
    @Transactional
    void getEntregasByIdFiltering() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        Long id = entrega.getId();

        defaultEntregaFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultEntregaFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultEntregaFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllEntregasByFechaInicioIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where fechaInicio equals to
        defaultEntregaFiltering("fechaInicio.equals=" + DEFAULT_FECHA_INICIO, "fechaInicio.equals=" + UPDATED_FECHA_INICIO);
    }

    @Test
    @Transactional
    void getAllEntregasByFechaInicioIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where fechaInicio in
        defaultEntregaFiltering(
            "fechaInicio.in=" + DEFAULT_FECHA_INICIO + "," + UPDATED_FECHA_INICIO,
            "fechaInicio.in=" + UPDATED_FECHA_INICIO
        );
    }

    @Test
    @Transactional
    void getAllEntregasByFechaInicioIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where fechaInicio is not null
        defaultEntregaFiltering("fechaInicio.specified=true", "fechaInicio.specified=false");
    }

    @Test
    @Transactional
    void getAllEntregasByFechaEntregaIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where fechaEntrega equals to
        defaultEntregaFiltering("fechaEntrega.equals=" + DEFAULT_FECHA_ENTREGA, "fechaEntrega.equals=" + UPDATED_FECHA_ENTREGA);
    }

    @Test
    @Transactional
    void getAllEntregasByFechaEntregaIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where fechaEntrega in
        defaultEntregaFiltering(
            "fechaEntrega.in=" + DEFAULT_FECHA_ENTREGA + "," + UPDATED_FECHA_ENTREGA,
            "fechaEntrega.in=" + UPDATED_FECHA_ENTREGA
        );
    }

    @Test
    @Transactional
    void getAllEntregasByFechaEntregaIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where fechaEntrega is not null
        defaultEntregaFiltering("fechaEntrega.specified=true", "fechaEntrega.specified=false");
    }

    @Test
    @Transactional
    void getAllEntregasByRutaArchivoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where rutaArchivo equals to
        defaultEntregaFiltering("rutaArchivo.equals=" + DEFAULT_RUTA_ARCHIVO, "rutaArchivo.equals=" + UPDATED_RUTA_ARCHIVO);
    }

    @Test
    @Transactional
    void getAllEntregasByRutaArchivoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where rutaArchivo in
        defaultEntregaFiltering(
            "rutaArchivo.in=" + DEFAULT_RUTA_ARCHIVO + "," + UPDATED_RUTA_ARCHIVO,
            "rutaArchivo.in=" + UPDATED_RUTA_ARCHIVO
        );
    }

    @Test
    @Transactional
    void getAllEntregasByRutaArchivoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where rutaArchivo is not null
        defaultEntregaFiltering("rutaArchivo.specified=true", "rutaArchivo.specified=false");
    }

    @Test
    @Transactional
    void getAllEntregasByRutaArchivoContainsSomething() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where rutaArchivo contains
        defaultEntregaFiltering("rutaArchivo.contains=" + DEFAULT_RUTA_ARCHIVO, "rutaArchivo.contains=" + UPDATED_RUTA_ARCHIVO);
    }

    @Test
    @Transactional
    void getAllEntregasByRutaArchivoNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where rutaArchivo does not contain
        defaultEntregaFiltering("rutaArchivo.doesNotContain=" + UPDATED_RUTA_ARCHIVO, "rutaArchivo.doesNotContain=" + DEFAULT_RUTA_ARCHIVO);
    }

    @Test
    @Transactional
    void getAllEntregasByNotaIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where nota equals to
        defaultEntregaFiltering("nota.equals=" + DEFAULT_NOTA, "nota.equals=" + UPDATED_NOTA);
    }

    @Test
    @Transactional
    void getAllEntregasByNotaIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where nota in
        defaultEntregaFiltering("nota.in=" + DEFAULT_NOTA + "," + UPDATED_NOTA, "nota.in=" + UPDATED_NOTA);
    }

    @Test
    @Transactional
    void getAllEntregasByNotaIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where nota is not null
        defaultEntregaFiltering("nota.specified=true", "nota.specified=false");
    }

    @Test
    @Transactional
    void getAllEntregasByNotaIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where nota is greater than or equal to
        defaultEntregaFiltering("nota.greaterThanOrEqual=" + DEFAULT_NOTA, "nota.greaterThanOrEqual=" + (DEFAULT_NOTA + 1));
    }

    @Test
    @Transactional
    void getAllEntregasByNotaIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where nota is less than or equal to
        defaultEntregaFiltering("nota.lessThanOrEqual=" + DEFAULT_NOTA, "nota.lessThanOrEqual=" + SMALLER_NOTA);
    }

    @Test
    @Transactional
    void getAllEntregasByNotaIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where nota is less than
        defaultEntregaFiltering("nota.lessThan=" + (DEFAULT_NOTA + 1), "nota.lessThan=" + DEFAULT_NOTA);
    }

    @Test
    @Transactional
    void getAllEntregasByNotaIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where nota is greater than
        defaultEntregaFiltering("nota.greaterThan=" + SMALLER_NOTA, "nota.greaterThan=" + DEFAULT_NOTA);
    }

    @Test
    @Transactional
    void getAllEntregasByEstadoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where estado equals to
        defaultEntregaFiltering("estado.equals=" + DEFAULT_ESTADO, "estado.equals=" + UPDATED_ESTADO);
    }

    @Test
    @Transactional
    void getAllEntregasByEstadoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where estado in
        defaultEntregaFiltering("estado.in=" + DEFAULT_ESTADO + "," + UPDATED_ESTADO, "estado.in=" + UPDATED_ESTADO);
    }

    @Test
    @Transactional
    void getAllEntregasByEstadoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        // Get all the entregaList where estado is not null
        defaultEntregaFiltering("estado.specified=true", "estado.specified=false");
    }

    @Test
    @Transactional
    void getAllEntregasByTareaIsEqualToSomething() throws Exception {
        Tarea tarea;
        if (TestUtil.findAll(em, Tarea.class).isEmpty()) {
            entregaRepository.saveAndFlush(entrega);
            tarea = TareaResourceIT.createEntity(em);
        } else {
            tarea = TestUtil.findAll(em, Tarea.class).get(0);
        }
        em.persist(tarea);
        em.flush();
        entrega.setTarea(tarea);
        entregaRepository.saveAndFlush(entrega);
        Long tareaId = tarea.getId();
        // Get all the entregaList where tarea equals to tareaId
        defaultEntregaShouldBeFound("tareaId.equals=" + tareaId);

        // Get all the entregaList where tarea equals to (tareaId + 1)
        defaultEntregaShouldNotBeFound("tareaId.equals=" + (tareaId + 1));
    }

    @Test
    @Transactional
    void getAllEntregasByAlumnoIsEqualToSomething() throws Exception {
        User alumno;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            entregaRepository.saveAndFlush(entrega);
            alumno = UserResourceIT.createEntity();
        } else {
            alumno = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(alumno);
        em.flush();
        entrega.setAlumno(alumno);
        entregaRepository.saveAndFlush(entrega);
        Long alumnoId = alumno.getId();
        // Get all the entregaList where alumno equals to alumnoId
        defaultEntregaShouldBeFound("alumnoId.equals=" + alumnoId);

        // Get all the entregaList where alumno equals to (alumnoId + 1)
        defaultEntregaShouldNotBeFound("alumnoId.equals=" + (alumnoId + 1));
    }

    private void defaultEntregaFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultEntregaShouldBeFound(shouldBeFound);
        defaultEntregaShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultEntregaShouldBeFound(String filter) throws Exception {
        restEntregaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(entrega.getId().intValue())))
            .andExpect(jsonPath("$.[*].fechaInicio").value(hasItem(DEFAULT_FECHA_INICIO.toString())))
            .andExpect(jsonPath("$.[*].fechaEntrega").value(hasItem(DEFAULT_FECHA_ENTREGA.toString())))
            .andExpect(jsonPath("$.[*].rutaArchivo").value(hasItem(DEFAULT_RUTA_ARCHIVO)))
            .andExpect(jsonPath("$.[*].nota").value(hasItem(DEFAULT_NOTA)))
            .andExpect(jsonPath("$.[*].feedbackProfesor").value(hasItem(DEFAULT_FEEDBACK_PROFESOR)))
            .andExpect(jsonPath("$.[*].estado").value(hasItem(DEFAULT_ESTADO.toString())));

        // Check, that the count call also returns 1
        restEntregaMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultEntregaShouldNotBeFound(String filter) throws Exception {
        restEntregaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restEntregaMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingEntrega() throws Exception {
        // Get the entrega
        restEntregaMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingEntrega() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the entrega
        Entrega updatedEntrega = entregaRepository.findById(entrega.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedEntrega are not directly saved in db
        em.detach(updatedEntrega);
        updatedEntrega
            .fechaInicio(UPDATED_FECHA_INICIO)
            .fechaEntrega(UPDATED_FECHA_ENTREGA)
            .rutaArchivo(UPDATED_RUTA_ARCHIVO)
            .nota(UPDATED_NOTA)
            .feedbackProfesor(UPDATED_FEEDBACK_PROFESOR)
            .estado(UPDATED_ESTADO);
        EntregaDTO entregaDTO = entregaMapper.toDto(updatedEntrega);

        restEntregaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, entregaDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(entregaDTO))
            )
            .andExpect(status().isOk());

        // Validate the Entrega in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedEntregaToMatchAllProperties(updatedEntrega);
    }

    @Test
    @Transactional
    void putNonExistingEntrega() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        entrega.setId(longCount.incrementAndGet());

        // Create the Entrega
        EntregaDTO entregaDTO = entregaMapper.toDto(entrega);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEntregaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, entregaDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(entregaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Entrega in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchEntrega() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        entrega.setId(longCount.incrementAndGet());

        // Create the Entrega
        EntregaDTO entregaDTO = entregaMapper.toDto(entrega);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEntregaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(entregaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Entrega in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamEntrega() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        entrega.setId(longCount.incrementAndGet());

        // Create the Entrega
        EntregaDTO entregaDTO = entregaMapper.toDto(entrega);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEntregaMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(entregaDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Entrega in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateEntregaWithPatch() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the entrega using partial update
        Entrega partialUpdatedEntrega = new Entrega();
        partialUpdatedEntrega.setId(entrega.getId());

        partialUpdatedEntrega
            .fechaInicio(UPDATED_FECHA_INICIO)
            .fechaEntrega(UPDATED_FECHA_ENTREGA)
            .nota(UPDATED_NOTA)
            .feedbackProfesor(UPDATED_FEEDBACK_PROFESOR)
            .estado(UPDATED_ESTADO);

        restEntregaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEntrega.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEntrega))
            )
            .andExpect(status().isOk());

        // Validate the Entrega in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEntregaUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedEntrega, entrega), getPersistedEntrega(entrega));
    }

    @Test
    @Transactional
    void fullUpdateEntregaWithPatch() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the entrega using partial update
        Entrega partialUpdatedEntrega = new Entrega();
        partialUpdatedEntrega.setId(entrega.getId());

        partialUpdatedEntrega
            .fechaInicio(UPDATED_FECHA_INICIO)
            .fechaEntrega(UPDATED_FECHA_ENTREGA)
            .rutaArchivo(UPDATED_RUTA_ARCHIVO)
            .nota(UPDATED_NOTA)
            .feedbackProfesor(UPDATED_FEEDBACK_PROFESOR)
            .estado(UPDATED_ESTADO);

        restEntregaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEntrega.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEntrega))
            )
            .andExpect(status().isOk());

        // Validate the Entrega in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEntregaUpdatableFieldsEquals(partialUpdatedEntrega, getPersistedEntrega(partialUpdatedEntrega));
    }

    @Test
    @Transactional
    void patchNonExistingEntrega() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        entrega.setId(longCount.incrementAndGet());

        // Create the Entrega
        EntregaDTO entregaDTO = entregaMapper.toDto(entrega);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEntregaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, entregaDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(entregaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Entrega in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchEntrega() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        entrega.setId(longCount.incrementAndGet());

        // Create the Entrega
        EntregaDTO entregaDTO = entregaMapper.toDto(entrega);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEntregaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(entregaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Entrega in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamEntrega() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        entrega.setId(longCount.incrementAndGet());

        // Create the Entrega
        EntregaDTO entregaDTO = entregaMapper.toDto(entrega);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEntregaMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(entregaDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Entrega in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteEntrega() throws Exception {
        // Initialize the database
        insertedEntrega = entregaRepository.saveAndFlush(entrega);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the entrega
        restEntregaMockMvc
            .perform(delete(ENTITY_API_URL_ID, entrega.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return entregaRepository.count();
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

    protected Entrega getPersistedEntrega(Entrega entrega) {
        return entregaRepository.findById(entrega.getId()).orElseThrow();
    }

    protected void assertPersistedEntregaToMatchAllProperties(Entrega expectedEntrega) {
        assertEntregaAllPropertiesEquals(expectedEntrega, getPersistedEntrega(expectedEntrega));
    }

    protected void assertPersistedEntregaToMatchUpdatableProperties(Entrega expectedEntrega) {
        assertEntregaAllUpdatablePropertiesEquals(expectedEntrega, getPersistedEntrega(expectedEntrega));
    }
}
