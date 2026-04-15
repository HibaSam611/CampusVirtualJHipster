package com.app.campusvirtual.domain;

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
 * A Curso.
 */
@Entity
@Table(name = "curso")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Curso implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(min = 3, max = 150)
    @Column(name = "nombre", length = 150, nullable = false)
    private String nombre;

    @Size(max = 1000)
    @Column(name = "descripcion", length = 1000)
    private String descripcion;

    @NotNull
    @Column(name = "es_publico", nullable = false)
    private Boolean esPublico;

    @Size(max = 255)
    @Column(name = "contrasena_acceso", length = 255)
    private String contrasenaAcceso;

    @NotNull
    @Column(name = "fecha_creacion", nullable = false)
    private Instant fechaCreacion;

    @Size(max = 500)
    @Column(name = "ruta_imagen", length = 500)
    private String rutaImagen;

    @ManyToOne(optional = false)
    @NotNull
    private User profesor;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_curso__alumnos",
        joinColumns = @JoinColumn(name = "curso_id"),
        inverseJoinColumns = @JoinColumn(name = "alumnos_id")
    )
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    private Set<User> alumnoses = new HashSet<>();

    @OneToMany(mappedBy = "curso", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Set<Tema> temas = new HashSet<>();

    @OneToMany(mappedBy = "curso", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Set<Chat> chats = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Curso id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return this.nombre;
    }

    public Curso nombre(String nombre) {
        this.setNombre(nombre);
        return this;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return this.descripcion;
    }

    public Curso descripcion(String descripcion) {
        this.setDescripcion(descripcion);
        return this;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Boolean getEsPublico() {
        return this.esPublico;
    }

    public Curso esPublico(Boolean esPublico) {
        this.setEsPublico(esPublico);
        return this;
    }

    public void setEsPublico(Boolean esPublico) {
        this.esPublico = esPublico;
    }

    public String getContrasenaAcceso() {
        return this.contrasenaAcceso;
    }

    public Curso contrasenaAcceso(String contrasenaAcceso) {
        this.setContrasenaAcceso(contrasenaAcceso);
        return this;
    }

    public void setContrasenaAcceso(String contrasenaAcceso) {
        this.contrasenaAcceso = contrasenaAcceso;
    }

    public Instant getFechaCreacion() {
        return this.fechaCreacion;
    }

    public Curso fechaCreacion(Instant fechaCreacion) {
        this.setFechaCreacion(fechaCreacion);
        return this;
    }

    public void setFechaCreacion(Instant fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getRutaImagen() {
        return this.rutaImagen;
    }

    public Curso rutaImagen(String rutaImagen) {
        this.setRutaImagen(rutaImagen);
        return this;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }

    public User getProfesor() {
        return this.profesor;
    }

    public void setProfesor(User user) {
        this.profesor = user;
    }

    public Curso profesor(User user) {
        this.setProfesor(user);
        return this;
    }

    public Set<User> getAlumnoses() {
        return this.alumnoses;
    }

    public void setAlumnoses(Set<User> users) {
        this.alumnoses = users;
    }

    public Curso alumnoses(Set<User> users) {
        this.setAlumnoses(users);
        return this;
    }

    public Curso addAlumnos(User user) {
        this.alumnoses.add(user);
        return this;
    }

    public Curso removeAlumnos(User user) {
        this.alumnoses.remove(user);
        return this;
    }

    public Set<Tema> getTemas() {
        return this.temas;
    }

    public void setTemas(Set<Tema> temas) {
        this.temas = temas;
    }

    public Set<Chat> getChats() {
        return this.chats;
    }

    public void setChats(Set<Chat> chats) {
        this.chats = chats;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Curso)) {
            return false;
        }
        return getId() != null && getId().equals(((Curso) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Curso{" +
            "id=" + getId() +
            ", nombre='" + getNombre() + "'" +
            ", descripcion='" + getDescripcion() + "'" +
            ", esPublico='" + getEsPublico() + "'" +
            ", contrasenaAcceso='" + getContrasenaAcceso() + "'" +
            ", fechaCreacion='" + getFechaCreacion() + "'" +
            "}";
    }
}
