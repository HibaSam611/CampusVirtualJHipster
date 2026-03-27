package com.app.campusvirtual.service.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class CalificacionCursoDTO implements Serializable {

    private Long cursoId;
    private String nombreCurso;
    private List<CalificacionTareaDTO> tareas = new ArrayList<>();
    private Double notaMedia;
    private String nombreAlumno;

    // Método para calcular la media al vuelo
    public void calcularMedia() {
        if (tareas == null || tareas.isEmpty()) {
            this.notaMedia = 0.0;
            return;
        }
        double suma = 0;
        int cont = 0;
        for (CalificacionTareaDTO t : tareas) {
            if (t.getNota() != null) {
                suma += t.getNota();
                cont++;
            }
        }
        this.notaMedia = cont > 0 ? (double) Math.round((suma / cont) * 100) / 100 : 0.0;
    }

    // Getters y Setters
    public Long getCursoId() {
        return cursoId;
    }

    public void setCursoId(Long cursoId) {
        this.cursoId = cursoId;
    }

    public String getNombreCurso() {
        return nombreCurso;
    }

    public void setNombreCurso(String nombreCurso) {
        this.nombreCurso = nombreCurso;
    }

    public List<CalificacionTareaDTO> getTareas() {
        return tareas;
    }

    public void setTareas(List<CalificacionTareaDTO> tareas) {
        this.tareas = tareas;
    }

    public Double getNotaMedia() {
        return notaMedia;
    }

    public void setNotaMedia(Double notaMedia) {
        this.notaMedia = notaMedia;
    }

    public String getNombreAlumno() {
        return nombreAlumno;
    }

    public void setNombreAlumno(String nombreAlumno) {
        this.nombreAlumno = nombreAlumno;
    }
}
