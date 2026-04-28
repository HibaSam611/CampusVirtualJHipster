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
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.PaginationUtil;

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
    private final PasswordEncoder passwordEncoder;

    public CursoService(
        CursoRepository cursoRepository,
        CursoMapper cursoMapper,
        UserRepository userRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.cursoRepository = cursoRepository;
        this.cursoMapper = cursoMapper;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Page<CursoDTO> findMisCursos(String login, Pageable pageable) {
        return cursoRepository.findByProfesorLogin(login, pageable).map(cursoMapper::toDto);
    }

    public CursoDTO save(CursoDTO cursoDTO) {
        LOG.debug("Request to save Curso : {}", cursoDTO);
        // Hashear la contraseña de acceso si existe
        if (cursoDTO.getContrasenaAcceso() != null && !cursoDTO.getContrasenaAcceso().isBlank()) {
            cursoDTO.setContrasenaAcceso(passwordEncoder.encode(cursoDTO.getContrasenaAcceso()));
        }
        Curso curso = cursoMapper.toEntity(cursoDTO);
        curso = cursoRepository.save(curso);
        return cursoMapper.toDto(curso);
    }

    public CursoDTO update(CursoDTO cursoDTO) {
        LOG.debug("Request to update Curso : {}", cursoDTO);
        // Hashear la contraseña de acceso si existe
        if (cursoDTO.getContrasenaAcceso() != null && !cursoDTO.getContrasenaAcceso().isBlank()) {
            cursoDTO.setContrasenaAcceso(passwordEncoder.encode(cursoDTO.getContrasenaAcceso()));
        }
        Curso curso = cursoMapper.toEntity(cursoDTO);
        curso = cursoRepository.save(curso);
        return cursoMapper.toDto(curso);
    }

    public Optional<CursoDTO> partialUpdate(CursoDTO cursoDTO) {
        LOG.debug("Request to partially update Curso : {}", cursoDTO);
        // Hashear la contraseña si viene en el patch
        if (cursoDTO.getContrasenaAcceso() != null && !cursoDTO.getContrasenaAcceso().isBlank()) {
            cursoDTO.setContrasenaAcceso(passwordEncoder.encode(cursoDTO.getContrasenaAcceso()));
        }
        return cursoRepository
            .findById(cursoDTO.getId())
            .map(existingCurso -> {
                cursoMapper.partialUpdate(existingCurso, cursoDTO);
                return existingCurso;
            })
            .map(cursoRepository::save)
            .map(cursoMapper::toDto);
    }

    public Page<CursoDTO> findAllWithEagerRelationships(Pageable pageable) {
        return cursoRepository.findAllWithEagerRelationships(pageable).map(cursoMapper::toDto);
    }

    // 🔥 DEJAMOS QUE DEVUELVA EL CURSO NORMALMENTE. EL FRONTEND SE ENCARGA DE FILTRAR LA VISTA.
    @Transactional(readOnly = true)
    public Optional<CursoDTO> findOne(Long id) {
        LOG.debug("Request to get Curso : {}", id);
        return cursoRepository.findOneWithEagerRelationships(id).map(cursoMapper::toDto);
    }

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
            if (curso.getContrasenaAcceso() == null || !passwordEncoder.matches(contrasena, curso.getContrasenaAcceso())) {
                throw new RuntimeException("La contraseña del curso es incorrecta");
            }
        }

        curso.getAlumnoses().add(alumno);
        curso = cursoRepository.save(curso);
        return cursoMapper.toDto(curso);
    }

    @Transactional(readOnly = true)
    public Page<CursoDTO> findCursosDisponibles(Pageable pageable, String searchTerm) {
        LOG.debug("Request to get cursos disponibles con filtro de búsqueda");
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new RuntimeException("Usuario no autenticado"));
        String terminoSeguro = (searchTerm == null || searchTerm.trim().isEmpty()) ? "" : searchTerm;
        return cursoRepository.findCursosNoMatriculados(login, terminoSeguro, pageable).map(cursoMapper::toDto);
    }

    public void delete(Long id) {
        LOG.debug("Request to delete Curso : {}", id);
        cursoRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<CursoDTO> findMiMochila(String login, Pageable pageable) {
        LOG.debug("Request to get Mi Mochila for user : {}", login);
        return cursoRepository.findByAlumnosesLogin(login, pageable).map(cursoMapper::toDto);
    }
}
