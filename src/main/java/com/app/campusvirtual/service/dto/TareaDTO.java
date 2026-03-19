package com.app.campusvirtual.service.dto;

import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.app.campusvirtual.domain.Tarea} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TareaDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 200)
    private String titulo;

    @Lob
    private String enunciado;

    @NotNull
    private Instant fechaLimite;

    @NotNull
    private TemaDTO tema;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public Instant getFechaLimite() {
        return fechaLimite;
    }

    public void setFechaLimite(Instant fechaLimite) {
        this.fechaLimite = fechaLimite;
    }

    public TemaDTO getTema() {
        return tema;
    }

    public void setTema(TemaDTO tema) {
        this.tema = tema;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TareaDTO)) {
            return false;
        }

        TareaDTO tareaDTO = (TareaDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, tareaDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TareaDTO{" +
            "id=" + getId() +
            ", titulo='" + getTitulo() + "'" +
            ", enunciado='" + getEnunciado() + "'" +
            ", fechaLimite='" + getFechaLimite() + "'" +
            ", tema=" + getTema() +
            "}";
    }
}
