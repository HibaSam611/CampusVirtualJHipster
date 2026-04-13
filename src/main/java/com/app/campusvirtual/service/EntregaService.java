package com.app.campusvirtual.service;

import com.app.campusvirtual.domain.Entrega;
import com.app.campusvirtual.domain.User;
import com.app.campusvirtual.repository.EntregaRepository;
import com.app.campusvirtual.repository.UserRepository;
import com.app.campusvirtual.security.SecurityUtils;
import com.app.campusvirtual.service.dto.EntregaDTO;
import com.app.campusvirtual.service.mapper.EntregaMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.app.campusvirtual.domain.Entrega}.
 */
@Service
@Transactional
public class EntregaService {

    private static final Logger LOG = LoggerFactory.getLogger(EntregaService.class);

    private final EntregaRepository entregaRepository;
    private final EntregaMapper entregaMapper;
    private final UserRepository userRepository;

    public EntregaService(EntregaRepository entregaRepository, EntregaMapper entregaMapper, UserRepository userRepository) {
        this.entregaRepository = entregaRepository;
        this.entregaMapper = entregaMapper;
        this.userRepository = userRepository;
    }

    /**
     * Save a entrega.
     */
    public EntregaDTO save(EntregaDTO entregaDTO) {
        LOG.debug("Request to save Entrega : {}", entregaDTO);

        // 1. LÓGICA ANTI-DUPLICADOS
        // Si no viene ID, comprobamos si ya existe una entrega para este alumno y tarea
        if (entregaDTO.getId() == null && entregaDTO.getAlumno() != null && entregaDTO.getTarea() != null) {
            Optional<Entrega> entregaExistente = entregaRepository.findOneByAlumnoIdAndTareaId(
                entregaDTO.getAlumno().getId(),
                entregaDTO.getTarea().getId()
            );

            if (entregaExistente.isPresent()) {
                LOG.debug("Ya existe una entrega, actualizando la existente en lugar de crear una nueva");
                entregaDTO.setId(entregaExistente.get().getId());
                return this.update(entregaDTO);
            }
        }

        Entrega entrega = entregaMapper.toEntity(entregaDTO);

        // 2. LÓGICA DE ASIGNACIÓN DE USUARIO
        String loginActivo = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new RuntimeException("No auth"));

        // Si el que guarda es PROFE y el DTO trae un alumno, respetamos ese alumno
        if (
            (SecurityUtils.hasCurrentUserThisAuthority("ROLE_PROFESOR") || SecurityUtils.hasCurrentUserThisAuthority("ROLE_ADMIN")) &&
            entregaDTO.getAlumno() != null
        ) {
            User alumnoReal = userRepository
                .findById(entregaDTO.getAlumno().getId())
                .orElseThrow(() -> new RuntimeException("Alumno no encontrado"));
            entrega.setAlumno(alumnoReal);
        } else {
            // Si es un alumno entregando su tarea, forzamos su propio usuario
            User alumnoSess = userRepository.findOneByLogin(loginActivo).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            entrega.setAlumno(alumnoSess);
        }

        entrega = entregaRepository.save(entrega);
        return entregaMapper.toDto(entrega);
    }

    /**
     * Update a entrega.
     */
    public EntregaDTO update(EntregaDTO entregaDTO) {
        LOG.debug("Request to update Entrega : {}", entregaDTO);
        Entrega entrega = entregaMapper.toEntity(entregaDTO);

        // Si el DTO trae una nota, forzamos el estado a CALIFICADO usando el Enum del JDL
        if (entregaDTO.getNota() != null) {
            entrega.setEstado(com.app.campusvirtual.domain.enumeration.EstadoEntrega.CALIFICADO);
        }

        entrega = entregaRepository.save(entrega);
        return entregaMapper.toDto(entrega);
    }

    /**
     * Partially update a entrega.
     */
    public Optional<EntregaDTO> partialUpdate(EntregaDTO entregaDTO) {
        LOG.debug("Request to partially update Entrega : {}", entregaDTO);

        return entregaRepository
            .findById(entregaDTO.getId())
            .map(existingEntrega -> {
                entregaMapper.partialUpdate(existingEntrega, entregaDTO);
                return existingEntrega;
            })
            .map(entregaRepository::save)
            .map(entregaMapper::toDto);
    }

    /**
     * Get all the entregas with eager load of many-to-many relationships.
     */
    public Page<EntregaDTO> findAllWithEagerRelationships(Pageable pageable) {
        return entregaRepository.findAllWithEagerRelationships(pageable).map(entregaMapper::toDto);
    }

    /**
     * Get one entrega by id.
     */
    @Transactional(readOnly = true)
    public Optional<EntregaDTO> findOne(Long id) {
        LOG.debug("Request to get Entrega : {}", id);
        return entregaRepository.findOneWithEagerRelationships(id).map(entregaMapper::toDto);
    }

    /**
     * Get all entregas for the current authenticated alumno.
     */
    @Transactional(readOnly = true)
    public Page<EntregaDTO> findByAlumnoLogin(String login, Pageable pageable) {
        LOG.debug("Request to get Entregas for alumno : {}", login);
        return entregaRepository.findByAlumnoLogin(login, pageable).map(entregaMapper::toDto);
    }

    /**
     * Delete the entrega by id.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Entrega : {}", id);
        entregaRepository.deleteById(id);
    }
}
