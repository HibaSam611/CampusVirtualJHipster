package com.app.campusvirtual.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Tarea.
 */
@Entity
@Table(name = "tarea")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Tarea implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 200)
    @Column(name = "titulo", length = 200, nullable = false)
    private String titulo;

    @Lob
    @Column(name = "enunciado")
    private String enunciado;

    @NotNull
    @Column(name = "fecha_limite", nullable = false)
    private Instant fechaLimite;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "curso" }, allowSetters = true)
    private Tema tema;

    @OneToMany(mappedBy = "tarea", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Set<Entrega> entregas = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Tarea id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return this.titulo;
    }

    public Tarea titulo(String titulo) {
        this.setTitulo(titulo);
        return this;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getEnunciado() {
        return this.enunciado;
    }

    public Tarea enunciado(String enunciado) {
        this.setEnunciado(enunciado);
        return this;
    }

    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public Instant getFechaLimite() {
        return this.fechaLimite;
    }

    public Tarea fechaLimite(Instant fechaLimite) {
        this.setFechaLimite(fechaLimite);
        return this;
    }

    public void setFechaLimite(Instant fechaLimite) {
        this.fechaLimite = fechaLimite;
    }

    public Tema getTema() {
        return this.tema;
    }

    public void setTema(Tema tema) {
        this.tema = tema;
    }

    public Tarea tema(Tema tema) {
        this.setTema(tema);
        return this;
    }

    public Set<Entrega> getEntregas() {
        return this.entregas;
    }

    public void setEntregas(Set<Entrega> entregas) {
        if (this.entregas != null) {
            this.entregas.forEach(i -> i.setTarea(null));
        }
        if (entregas != null) {
            entregas.forEach(i -> i.setTarea(this));
        }
        this.entregas = entregas;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Tarea)) {
            return false;
        }
        return getId() != null && getId().equals(((Tarea) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Tarea{" +
            "id=" + getId() +
            ", titulo='" + getTitulo() + "'" +
            ", enunciado='" + getEnunciado() + "'" +
            ", fechaLimite='" + getFechaLimite() + "'" +
            "}";
    }
}
