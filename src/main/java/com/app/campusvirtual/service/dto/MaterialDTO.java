package com.app.campusvirtual.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.app.campusvirtual.domain.Material} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class MaterialDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 200)
    private String titulo;

    @Size(max = 500)
    private String rutaArchivo;

    @Size(max = 1000)
    private String enlaceExterno;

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

    public String getRutaArchivo() {
        return rutaArchivo;
    }

    public void setRutaArchivo(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    public String getEnlaceExterno() {
        return enlaceExterno;
    }

    public void setEnlaceExterno(String enlaceExterno) {
        this.enlaceExterno = enlaceExterno;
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
        if (!(o instanceof MaterialDTO)) {
            return false;
        }

        MaterialDTO materialDTO = (MaterialDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, materialDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MaterialDTO{" +
            "id=" + getId() +
            ", titulo='" + getTitulo() + "'" +
            ", rutaArchivo='" + getRutaArchivo() + "'" +
            ", enlaceExterno='" + getEnlaceExterno() + "'" +
            ", tema=" + getTema() +
            "}";
    }
}
