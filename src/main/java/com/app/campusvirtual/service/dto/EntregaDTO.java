package com.app.campusvirtual.service.dto;

import com.app.campusvirtual.domain.enumeration.EstadoEntrega;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.app.campusvirtual.domain.Entrega} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EntregaDTO implements Serializable {

    private Long id;

    private Instant fechaInicio;

    @NotNull
    private Instant fechaEntrega;

    @NotNull
    @Size(max = 500)
    private String rutaArchivo;

    @DecimalMin(value = "0")
    @DecimalMax(value = "10")
    private Double nota;

    @Lob
    private String feedbackProfesor;

    @NotNull
    private EstadoEntrega estado;

    @NotNull
    private TareaDTO tarea;

    @NotNull
    private UserDTO alumno;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Instant fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Instant getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(Instant fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public String getRutaArchivo() {
        return rutaArchivo;
    }

    public void setRutaArchivo(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    public Double getNota() {
        return nota;
    }

    public void setNota(Double nota) {
        this.nota = nota;
    }

    public String getFeedbackProfesor() {
        return feedbackProfesor;
    }

    public void setFeedbackProfesor(String feedbackProfesor) {
        this.feedbackProfesor = feedbackProfesor;
    }

    public EstadoEntrega getEstado() {
        return estado;
    }

    public void setEstado(EstadoEntrega estado) {
        this.estado = estado;
    }

    public TareaDTO getTarea() {
        return tarea;
    }

    public void setTarea(TareaDTO tarea) {
        this.tarea = tarea;
    }

    public UserDTO getAlumno() {
        return alumno;
    }

    public void setAlumno(UserDTO alumno) {
        this.alumno = alumno;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EntregaDTO)) {
            return false;
        }

        EntregaDTO entregaDTO = (EntregaDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, entregaDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EntregaDTO{" +
            "id=" + getId() +
            ", fechaInicio='" + getFechaInicio() + "'" +
            ", fechaEntrega='" + getFechaEntrega() + "'" +
            ", rutaArchivo='" + getRutaArchivo() + "'" +
            ", nota=" + getNota() +
            ", feedbackProfesor='" + getFeedbackProfesor() + "'" +
            ", estado='" + getEstado() + "'" +
            ", tarea=" + getTarea() +
            ", alumno=" + getAlumno() +
            "}";
    }
}
