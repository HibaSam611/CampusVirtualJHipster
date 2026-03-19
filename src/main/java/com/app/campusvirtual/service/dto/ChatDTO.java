package com.app.campusvirtual.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link com.app.campusvirtual.domain.Chat} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ChatDTO implements Serializable {

    private Long id;

    @Size(max = 150)
    private String nombre;

    @NotNull
    private Instant fechaCreacion;

    private CursoDTO curso;

    private UserDTO admin;

    private Set<UserDTO> usuarioses = new HashSet<>();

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

    public Instant getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Instant fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public CursoDTO getCurso() {
        return curso;
    }

    public void setCurso(CursoDTO curso) {
        this.curso = curso;
    }

    public UserDTO getAdmin() {
        return admin;
    }

    public void setAdmin(UserDTO admin) {
        this.admin = admin;
    }

    public Set<UserDTO> getUsuarioses() {
        return usuarioses;
    }

    public void setUsuarioses(Set<UserDTO> usuarioses) {
        this.usuarioses = usuarioses;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ChatDTO)) {
            return false;
        }

        ChatDTO chatDTO = (ChatDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, chatDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ChatDTO{" +
            "id=" + getId() +
            ", nombre='" + getNombre() + "'" +
            ", fechaCreacion='" + getFechaCreacion() + "'" +
            ", curso=" + getCurso() +
            ", admin=" + getAdmin() +
            ", usuarioses=" + getUsuarioses() +
            "}";
    }
}
