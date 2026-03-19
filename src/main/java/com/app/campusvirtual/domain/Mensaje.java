package com.app.campusvirtual.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Mensaje.
 */
@Entity
@Table(name = "mensaje")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Mensaje implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 2000)
    @Column(name = "contenido", length = 2000, nullable = false)
    private String contenido;

    @NotNull
    @Column(name = "fecha_envio", nullable = false)
    private Instant fechaEnvio;

    @NotNull
    @Column(name = "leido", nullable = false)
    private Boolean leido;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "curso", "admin", "usuarioses" }, allowSetters = true)
    private Chat chat;

    @ManyToOne(optional = false)
    @NotNull
    private User creador;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Mensaje id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContenido() {
        return this.contenido;
    }

    public Mensaje contenido(String contenido) {
        this.setContenido(contenido);
        return this;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public Instant getFechaEnvio() {
        return this.fechaEnvio;
    }

    public Mensaje fechaEnvio(Instant fechaEnvio) {
        this.setFechaEnvio(fechaEnvio);
        return this;
    }

    public void setFechaEnvio(Instant fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public Boolean getLeido() {
        return this.leido;
    }

    public Mensaje leido(Boolean leido) {
        this.setLeido(leido);
        return this;
    }

    public void setLeido(Boolean leido) {
        this.leido = leido;
    }

    public Chat getChat() {
        return this.chat;
    }

    public void setChat(Chat chat) {
        this.chat = chat;
    }

    public Mensaje chat(Chat chat) {
        this.setChat(chat);
        return this;
    }

    public User getCreador() {
        return this.creador;
    }

    public void setCreador(User user) {
        this.creador = user;
    }

    public Mensaje creador(User user) {
        this.setCreador(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Mensaje)) {
            return false;
        }
        return getId() != null && getId().equals(((Mensaje) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Mensaje{" +
            "id=" + getId() +
            ", contenido='" + getContenido() + "'" +
            ", fechaEnvio='" + getFechaEnvio() + "'" +
            ", leido='" + getLeido() + "'" +
            "}";
    }
}
