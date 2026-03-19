package com.app.campusvirtual.domain;

import com.app.campusvirtual.domain.enumeration.EstadoEntrega;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Entrega.
 */
@Entity
@Table(name = "entrega")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Entrega implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "fecha_inicio")
    private Instant fechaInicio;

    @NotNull
    @Column(name = "fecha_entrega", nullable = false)
    private Instant fechaEntrega;

    @NotNull
    @Size(max = 500)
    @Column(name = "ruta_archivo", length = 500, nullable = false)
    private String rutaArchivo;

    @DecimalMin(value = "0")
    @DecimalMax(value = "10")
    @Column(name = "nota")
    private Double nota;

    @Lob
    @Column(name = "feedback_profesor")
    private String feedbackProfesor;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoEntrega estado;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "tema" }, allowSetters = true)
    private Tarea tarea;

    @ManyToOne(optional = false)
    @NotNull
    private User alumno;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Entrega id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getFechaInicio() {
        return this.fechaInicio;
    }

    public Entrega fechaInicio(Instant fechaInicio) {
        this.setFechaInicio(fechaInicio);
        return this;
    }

    public void setFechaInicio(Instant fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Instant getFechaEntrega() {
        return this.fechaEntrega;
    }

    public Entrega fechaEntrega(Instant fechaEntrega) {
        this.setFechaEntrega(fechaEntrega);
        return this;
    }

    public void setFechaEntrega(Instant fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public String getRutaArchivo() {
        return this.rutaArchivo;
    }

    public Entrega rutaArchivo(String rutaArchivo) {
        this.setRutaArchivo(rutaArchivo);
        return this;
    }

    public void setRutaArchivo(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    public Double getNota() {
        return this.nota;
    }

    public Entrega nota(Double nota) {
        this.setNota(nota);
        return this;
    }

    public void setNota(Double nota) {
        this.nota = nota;
    }

    public String getFeedbackProfesor() {
        return this.feedbackProfesor;
    }

    public Entrega feedbackProfesor(String feedbackProfesor) {
        this.setFeedbackProfesor(feedbackProfesor);
        return this;
    }

    public void setFeedbackProfesor(String feedbackProfesor) {
        this.feedbackProfesor = feedbackProfesor;
    }

    public EstadoEntrega getEstado() {
        return this.estado;
    }

    public Entrega estado(EstadoEntrega estado) {
        this.setEstado(estado);
        return this;
    }

    public void setEstado(EstadoEntrega estado) {
        this.estado = estado;
    }

    public Tarea getTarea() {
        return this.tarea;
    }

    public void setTarea(Tarea tarea) {
        this.tarea = tarea;
    }

    public Entrega tarea(Tarea tarea) {
        this.setTarea(tarea);
        return this;
    }

    public User getAlumno() {
        return this.alumno;
    }

    public void setAlumno(User user) {
        this.alumno = user;
    }

    public Entrega alumno(User user) {
        this.setAlumno(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Entrega)) {
            return false;
        }
        return getId() != null && getId().equals(((Entrega) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Entrega{" +
            "id=" + getId() +
            ", fechaInicio='" + getFechaInicio() + "'" +
            ", fechaEntrega='" + getFechaEntrega() + "'" +
            ", rutaArchivo='" + getRutaArchivo() + "'" +
            ", nota=" + getNota() +
            ", feedbackProfesor='" + getFeedbackProfesor() + "'" +
            ", estado='" + getEstado() + "'" +
            "}";
    }
}
