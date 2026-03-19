package com.app.campusvirtual.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.app.campusvirtual.domain.Tema} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TemaDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 200)
    private String titulo;

    @NotNull
    @Min(value = 1)
    private Integer orden;

    @NotNull
    private CursoDTO curso;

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

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }

    public CursoDTO getCurso() {
        return curso;
    }

    public void setCurso(CursoDTO curso) {
        this.curso = curso;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TemaDTO)) {
            return false;
        }

        TemaDTO temaDTO = (TemaDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, temaDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TemaDTO{" +
            "id=" + getId() +
            ", titulo='" + getTitulo() + "'" +
            ", orden=" + getOrden() +
            ", curso=" + getCurso() +
            "}";
    }
}
