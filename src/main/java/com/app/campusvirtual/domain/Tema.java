package com.app.campusvirtual.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Tema.
 */
@Entity
@Table(name = "tema")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Tema implements Serializable {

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

    @NotNull
    @Min(value = 1)
    @Column(name = "orden", nullable = false)
    private Integer orden;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "profesor", "alumnoses" }, allowSetters = true)
    private Curso curso;

    @OneToMany(mappedBy = "tema", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Set<Material> materiales = new HashSet<>();

    @OneToMany(mappedBy = "tema", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Set<Tarea> tareas = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Tema id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return this.titulo;
    }

    public Tema titulo(String titulo) {
        this.setTitulo(titulo);
        return this;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Integer getOrden() {
        return this.orden;
    }

    public Tema orden(Integer orden) {
        this.setOrden(orden);
        return this;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }

    public Curso getCurso() {
        return this.curso;
    }

    public void setCurso(Curso curso) {
        this.curso = curso;
    }

    public Tema curso(Curso curso) {
        this.setCurso(curso);
        return this;
    }

    public Set<Material> getMateriales() {
        return this.materiales;
    }

    public void setMateriales(Set<Material> materiales) {
        if (this.materiales != null) {
            this.materiales.forEach(i -> i.setTema(null));
        }
        if (materiales != null) {
            materiales.forEach(i -> i.setTema(this));
        }
        this.materiales = materiales;
    }

    public Set<Tarea> getTareas() {
        return this.tareas;
    }

    public void setTareas(Set<Tarea> tareas) {
        if (this.tareas != null) {
            this.tareas.forEach(i -> i.setTema(null));
        }
        if (tareas != null) {
            tareas.forEach(i -> i.setTema(this));
        }
        this.tareas = tareas;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Tema)) {
            return false;
        }
        return getId() != null && getId().equals(((Tema) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Tema{" +
            "id=" + getId() +
            ", titulo='" + getTitulo() + "'" +
            ", orden=" + getOrden() +
            "}";
    }
}
