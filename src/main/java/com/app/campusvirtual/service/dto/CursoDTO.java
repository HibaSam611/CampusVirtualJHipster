package com.app.campusvirtual.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link com.app.campusvirtual.domain.Curso} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CursoDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(min = 3, max = 150)
    private String nombre;

    @Size(max = 1000)
    private String descripcion;

    @NotNull
    private Boolean esPublico;

    @Size(max = 255)
    private String contrasenaAcceso;

    @NotNull
    private Instant fechaCreacion;

    @Size(max = 500)
    private String rutaImagen;

    @NotNull
    private UserDTO profesor;

    private Set<UserDTO> alumnoses = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Boolean getEsPublico() {
        return esPublico;
    }

    public void setEsPublico(Boolean esPublico) {
        this.esPublico = esPublico;
    }

    public String getContrasenaAcceso() {
        return contrasenaAcceso;
    }

    public void setContrasenaAcceso(String contrasenaAcceso) {
        this.contrasenaAcceso = contrasenaAcceso;
    }

    public Instant getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Instant fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }

    public UserDTO getProfesor() {
        return profesor;
    }

    public void setProfesor(UserDTO profesor) {
        this.profesor = profesor;
    }

    public Set<UserDTO> getAlumnoses() {
        return alumnoses;
    }

    public void setAlumnoses(Set<UserDTO> alumnoses) {
        this.alumnoses = alumnoses;
    }

    @AssertTrue(message = "La contraseña es obligatoria cuando el curso es privado")
    public boolean isContrasenaValidaParaCursoPrivado() {
        if (Boolean.TRUE.equals(esPublico)) {
            return true;
        }
        return contrasenaAcceso != null && !contrasenaAcceso.isBlank();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CursoDTO)) {
            return false;
        }

        CursoDTO cursoDTO = (CursoDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, cursoDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CursoDTO{" +
            "id=" + getId() +
            ", nombre='" + getNombre() + "'" +
            ", descripcion='" + getDescripcion() + "'" +
            ", esPublico='" + getEsPublico() + "'" +
            ", contrasenaAcceso='" + getContrasenaAcceso() + "'" +
            ", fechaCreacion='" + getFechaCreacion() + "'" +
            ", profesor=" + getProfesor() +
            ", alumnoses=" + getAlumnoses() +
            "}";
    }
}
