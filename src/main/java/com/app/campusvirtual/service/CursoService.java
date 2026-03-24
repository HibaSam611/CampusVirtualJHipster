package com.app.campusvirtual.service;

import com.app.campusvirtual.domain.Curso;
import com.app.campusvirtual.domain.User;
import com.app.campusvirtual.repository.CursoRepository;
import com.app.campusvirtual.repository.UserRepository;
import com.app.campusvirtual.security.SecurityUtils;
import com.app.campusvirtual.service.dto.CursoDTO;
import com.app.campusvirtual.service.mapper.CursoMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.app.campusvirtual.domain.Curso}.
 */
@Service
@Transactional
public class CursoService {

    private static final Logger LOG = LoggerFactory.getLogger(CursoService.class);

    private final CursoRepository cursoRepository;

    private final CursoMapper cursoMapper;

    private final UserRepository userRepository;

    public CursoService(CursoRepository cursoRepository, CursoMapper cursoMapper, UserRepository userRepository) {
        this.cursoRepository = cursoRepository;
        this.cursoMapper = cursoMapper;
        this.userRepository = userRepository;
    }

    /**
     * Get all courses for the current logged in profesor.
     *
     * @param login the login of the user.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<CursoDTO> findMisCursos(String login, Pageable pageable) {
        return cursoRepository.findByProfesorLogin(login, pageable).map(cursoMapper::toDto);
    }

    /**
     * Save a curso.
     *
     * @param cursoDTO the entity to save.
     * @return the persisted entity.
     */
    public CursoDTO save(CursoDTO cursoDTO) {
        LOG.debug("Request to save Curso : {}", cursoDTO);
        Curso curso = cursoMapper.toEntity(cursoDTO);
        curso = cursoRepository.save(curso);
        return cursoMapper.toDto(curso);
    }

    /**
     * Update a curso.
     *
     * @param cursoDTO the entity to save.
     * @return the persisted entity.
     */
    public CursoDTO update(CursoDTO cursoDTO) {
        LOG.debug("Request to update Curso : {}", cursoDTO);
        Curso curso = cursoMapper.toEntity(cursoDTO);
        curso = cursoRepository.save(curso);
        return cursoMapper.toDto(curso);
    }

    /**
     * Partially update a curso.
     *
     * @param cursoDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<CursoDTO> partialUpdate(CursoDTO cursoDTO) {
        LOG.debug("Request to partially update Curso : {}", cursoDTO);

        return cursoRepository
            .findById(cursoDTO.getId())
            .map(existingCurso -> {
                cursoMapper.partialUpdate(existingCurso, cursoDTO);

                return existingCurso;
            })
            .map(cursoRepository::save)
            .map(cursoMapper::toDto);
    }

    /**
     * Get all the cursos with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<CursoDTO> findAllWithEagerRelationships(Pageable pageable) {
        return cursoRepository.findAllWithEagerRelationships(pageable).map(cursoMapper::toDto);
    }

    /**
     * Get one curso by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<CursoDTO> findOne(Long id) {
        LOG.debug("Request to get Curso : {}", id);
        return cursoRepository.findOneWithEagerRelationships(id).map(cursoMapper::toDto);
    }

    /**
     * Matricular al usuario autenticado en un curso.
     *
     * @param cursoId id del curso
     * @param contrasena contraseña enviada por el alumno (solo necesaria si el curso es privado)
     * @return curso actualizado
     */
    public CursoDTO matricular(Long cursoId, String contrasena) {
        LOG.debug("Request to matricular current user in Curso : {}", cursoId);

        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new RuntimeException("Usuario no autenticado"));

        User alumno = userRepository.findOneByLogin(login).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Curso curso = cursoRepository.findOneWithEagerRelationships(cursoId).orElseThrow(() -> new RuntimeException("Curso no encontrado"));

        if (curso.getProfesor() != null && curso.getProfesor().getId().equals(alumno.getId())) {
            throw new RuntimeException("El profesor del curso no puede matricularse como alumno");
        }

        boolean yaMatriculado = curso
            .getAlumnoses()
            .stream()
            .anyMatch(user -> user.getId().equals(alumno.getId()));

        if (yaMatriculado) {
            throw new RuntimeException("Ya estás matriculado en este curso");
        }

        if (Boolean.FALSE.equals(curso.getEsPublico())) {
            if (contrasena == null || contrasena.isBlank()) {
                throw new RuntimeException("Este curso es privado y requiere contraseña");
            }

            if (curso.getContrasenaAcceso() == null || !curso.getContrasenaAcceso().equals(contrasena)) {
                throw new RuntimeException("La contraseña del curso es incorrecta");
            }
        }

        curso.getAlumnoses().add(alumno);
        curso = cursoRepository.save(curso);

        return cursoMapper.toDto(curso);
    }

    /**
     * Delete the curso by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Curso : {}", id);
        cursoRepository.deleteById(id);
    }
}
