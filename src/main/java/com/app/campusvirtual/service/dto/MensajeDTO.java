package com.app.campusvirtual.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.app.campusvirtual.domain.Mensaje} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class MensajeDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 2000)
    private String contenido;

    @NotNull
    private Instant fechaEnvio;

    @NotNull
    private Boolean leido;

    @NotNull
    private ChatDTO chat;

    @NotNull
    private UserDTO creador;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public Instant getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(Instant fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public Boolean getLeido() {
        return leido;
    }

    public void setLeido(Boolean leido) {
        this.leido = leido;
    }

    public ChatDTO getChat() {
        return chat;
    }

    public void setChat(ChatDTO chat) {
        this.chat = chat;
    }

    public UserDTO getCreador() {
        return creador;
    }

    public void setCreador(UserDTO creador) {
        this.creador = creador;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MensajeDTO)) {
            return false;
        }

        MensajeDTO mensajeDTO = (MensajeDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, mensajeDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MensajeDTO{" +
            "id=" + getId() +
            ", contenido='" + getContenido() + "'" +
            ", fechaEnvio='" + getFechaEnvio() + "'" +
            ", leido='" + getLeido() + "'" +
            ", chat=" + getChat() +
            ", creador=" + getCreador() +
            "}";
    }
}
