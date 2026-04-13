package com.app.campusvirtual.service.mapper;

import com.app.campusvirtual.domain.Entrega;
import com.app.campusvirtual.repository.EntregaRepository;
import com.app.campusvirtual.security.SecurityUtils;
import com.app.campusvirtual.service.dto.CalificacionCursoDTO;
import com.app.campusvirtual.service.dto.CalificacionTareaDTO;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CalificacionService {

    private final Logger log = LoggerFactory.getLogger(CalificacionService.class);
    private final EntregaRepository entregaRepository;

    public CalificacionService(EntregaRepository entregaRepository) {
        this.entregaRepository = entregaRepository;
    }

    /**
     * Obtiene el resumen de calificaciones de un alumno para un curso específico.
     */
    public CalificacionCursoDTO getCalificacionesAlumnoEnCurso(Long cursoId, String alumnoLogin) {
        log.debug("Solicitando calificaciones para alumno: {} en curso: {}", alumnoLogin, cursoId);

        List<Entrega> entregas = entregaRepository.findAllByAlumnoLoginAndCursoId(alumnoLogin, cursoId);

        CalificacionCursoDTO dto = new CalificacionCursoDTO();
        dto.setCursoId(cursoId);
        dto.setNombreAlumno(alumnoLogin);

        if (!entregas.isEmpty()) {
            dto.setNombreCurso(entregas.get(0).getTarea().getTema().getCurso().getNombre());

            List<CalificacionTareaDTO> tareasDTO = entregas.stream().map(this::mapToTareaDTO).collect(Collectors.toList());

            dto.setTareas(tareasDTO);
            dto.calcularMedia();
        }

        return dto;
    }

    /**
     * Mapea una entidad Entrega a un DTO de calificación individual.
     */
    private CalificacionTareaDTO mapToTareaDTO(Entrega entrega) {
        CalificacionTareaDTO dto = new CalificacionTareaDTO();
        dto.setTareaId(entrega.getTarea().getId());
        dto.setTituloTarea(entrega.getTarea().getTitulo());
        dto.setNota(entrega.getNota());
        dto.setEstado(entrega.getEstado().toString());
        dto.setFechaEntrega(entrega.getFechaEntrega());
        return dto;
    }

    /**
     * Lógica para el profesor: Obtiene las notas de todos los alumnos de un curso.
     * Esto devuelve una lista de resúmenes (uno por cada alumno).
     */
    public List<CalificacionCursoDTO> getCalificacionesGlobalesCurso(Long cursoId) {
        List<Entrega> todasLasEntregas = entregaRepository.findAllByCursoId(cursoId);

        // Agrupamos por alumno para crear un "boletín" por cada uno
        return todasLasEntregas
            .stream()
            .collect(Collectors.groupingBy(e -> e.getAlumno().getLogin()))
            .entrySet()
            .stream()
            .map(entry -> {
                CalificacionCursoDTO cursoDTO = new CalificacionCursoDTO();
                cursoDTO.setCursoId(cursoId);
                cursoDTO.setNombreCurso(entry.getValue().get(0).getTarea().getTema().getCurso().getNombre());
                cursoDTO.setNombreAlumno(entry.getKey());
                cursoDTO.setTareas(entry.getValue().stream().map(this::mapToTareaDTO).collect(Collectors.toList()));
                cursoDTO.calcularMedia();
                return cursoDTO;
            })
            .collect(Collectors.toList());
    }
}
