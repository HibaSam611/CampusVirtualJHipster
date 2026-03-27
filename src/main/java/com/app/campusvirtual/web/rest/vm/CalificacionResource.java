package com.app.campusvirtual.web.rest.vm;

import com.app.campusvirtual.security.AuthoritiesConstants;
import com.app.campusvirtual.security.SecurityUtils;
import com.app.campusvirtual.service.dto.CalificacionCursoDTO;
import com.app.campusvirtual.service.mapper.CalificacionService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller para gestionar las Calificaciones consolidando datos de Entregas.
 */
@RestController
@RequestMapping("/api/calificaciones")
public class CalificacionResource {

    private final Logger log = LoggerFactory.getLogger(CalificacionResource.class);
    private final CalificacionService calificacionService;

    public CalificacionResource(CalificacionService calificacionService) {
        this.calificacionService = calificacionService;
    }

    /**
     * GET  /alumno/curso/{cursoId} : Obtiene las notas del alumno autenticado para un curso.
     */
    @GetMapping("/alumno/curso/{cursoId}")
    @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.USER + "\")")
    public ResponseEntity<CalificacionCursoDTO> getMisCalificacionesEnCurso(@PathVariable Long cursoId) {
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
            new RuntimeException("No se encontró el login del usuario actual")
        );

        log.debug("REST request para ver notas del alumno {} en curso {}", login, cursoId);
        CalificacionCursoDTO result = calificacionService.getCalificacionesAlumnoEnCurso(cursoId, login);
        return ResponseEntity.ok().body(result);
    }

    /**
     * GET  /profesor/curso/{cursoId} : Obtiene el listado de notas de todos los alumnos (para profesores).
     */
    @GetMapping("/profesor/curso/{cursoId}")
    @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\") or hasAuthority('ROLE_PROFESOR')")
    public ResponseEntity<List<CalificacionCursoDTO>> getNotasGlobalesCurso(@PathVariable Long cursoId) {
        log.debug("REST request para que el profesor vea todas las notas del curso {}", cursoId);
        List<CalificacionCursoDTO> result = calificacionService.getCalificacionesGlobalesCurso(cursoId);
        return ResponseEntity.ok().body(result);
    }
}
