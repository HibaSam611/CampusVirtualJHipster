package com.app.campusvirtual.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.app.campusvirtual.domain.Curso} entity. This class is used
 * in {@link com.app.campusvirtual.web.rest.CursoResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /cursos?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CursoCriteria implements Serializable, Criteria {

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter nombre;

    private StringFilter descripcion;

    private BooleanFilter esPublico;

    private StringFilter contrasenaAcceso;

    private InstantFilter fechaCreacion;

    private LongFilter profesorId;

    private LongFilter alumnosId;

    private Boolean distinct;

    public CursoCriteria() {}

    public CursoCriteria(CursoCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.nombre = other.optionalNombre().map(StringFilter::copy).orElse(null);
        this.descripcion = other.optionalDescripcion().map(StringFilter::copy).orElse(null);
        this.esPublico = other.optionalEsPublico().map(BooleanFilter::copy).orElse(null);
        this.contrasenaAcceso = other.optionalContrasenaAcceso().map(StringFilter::copy).orElse(null);
        this.fechaCreacion = other.optionalFechaCreacion().map(InstantFilter::copy).orElse(null);
        this.profesorId = other.optionalProfesorId().map(LongFilter::copy).orElse(null);
        this.alumnosId = other.optionalAlumnosId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public CursoCriteria copy() {
        return new CursoCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getNombre() {
        return nombre;
    }

    public Optional<StringFilter> optionalNombre() {
        return Optional.ofNullable(nombre);
    }

    public StringFilter nombre() {
        if (nombre == null) {
            setNombre(new StringFilter());
        }
        return nombre;
    }

    public void setNombre(StringFilter nombre) {
        this.nombre = nombre;
    }

    public StringFilter getDescripcion() {
        return descripcion;
    }

    public Optional<StringFilter> optionalDescripcion() {
        return Optional.ofNullable(descripcion);
    }

    public StringFilter descripcion() {
        if (descripcion == null) {
            setDescripcion(new StringFilter());
        }
        return descripcion;
    }

    public void setDescripcion(StringFilter descripcion) {
        this.descripcion = descripcion;
    }

    public BooleanFilter getEsPublico() {
        return esPublico;
    }

    public Optional<BooleanFilter> optionalEsPublico() {
        return Optional.ofNullable(esPublico);
    }

    public BooleanFilter esPublico() {
        if (esPublico == null) {
            setEsPublico(new BooleanFilter());
        }
        return esPublico;
    }

    public void setEsPublico(BooleanFilter esPublico) {
        this.esPublico = esPublico;
    }

    public StringFilter getContrasenaAcceso() {
        return contrasenaAcceso;
    }

    public Optional<StringFilter> optionalContrasenaAcceso() {
        return Optional.ofNullable(contrasenaAcceso);
    }

    public StringFilter contrasenaAcceso() {
        if (contrasenaAcceso == null) {
            setContrasenaAcceso(new StringFilter());
        }
        return contrasenaAcceso;
    }

    public void setContrasenaAcceso(StringFilter contrasenaAcceso) {
        this.contrasenaAcceso = contrasenaAcceso;
    }

    public InstantFilter getFechaCreacion() {
        return fechaCreacion;
    }

    public Optional<InstantFilter> optionalFechaCreacion() {
        return Optional.ofNullable(fechaCreacion);
    }

    public InstantFilter fechaCreacion() {
        if (fechaCreacion == null) {
            setFechaCreacion(new InstantFilter());
        }
        return fechaCreacion;
    }

    public void setFechaCreacion(InstantFilter fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LongFilter getProfesorId() {
        return profesorId;
    }

    public Optional<LongFilter> optionalProfesorId() {
        return Optional.ofNullable(profesorId);
    }

    public LongFilter profesorId() {
        if (profesorId == null) {
            setProfesorId(new LongFilter());
        }
        return profesorId;
    }

    public void setProfesorId(LongFilter profesorId) {
        this.profesorId = profesorId;
    }

    public LongFilter getAlumnosId() {
        return alumnosId;
    }

    public Optional<LongFilter> optionalAlumnosId() {
        return Optional.ofNullable(alumnosId);
    }

    public LongFilter alumnosId() {
        if (alumnosId == null) {
            setAlumnosId(new LongFilter());
        }
        return alumnosId;
    }

    public void setAlumnosId(LongFilter alumnosId) {
        this.alumnosId = alumnosId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final CursoCriteria that = (CursoCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(nombre, that.nombre) &&
            Objects.equals(descripcion, that.descripcion) &&
            Objects.equals(esPublico, that.esPublico) &&
            Objects.equals(contrasenaAcceso, that.contrasenaAcceso) &&
            Objects.equals(fechaCreacion, that.fechaCreacion) &&
            Objects.equals(profesorId, that.profesorId) &&
            Objects.equals(alumnosId, that.alumnosId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre, descripcion, esPublico, contrasenaAcceso, fechaCreacion, profesorId, alumnosId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CursoCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalNombre().map(f -> "nombre=" + f + ", ").orElse("") +
            optionalDescripcion().map(f -> "descripcion=" + f + ", ").orElse("") +
            optionalEsPublico().map(f -> "esPublico=" + f + ", ").orElse("") +
            optionalContrasenaAcceso().map(f -> "contrasenaAcceso=" + f + ", ").orElse("") +
            optionalFechaCreacion().map(f -> "fechaCreacion=" + f + ", ").orElse("") +
            optionalProfesorId().map(f -> "profesorId=" + f + ", ").orElse("") +
            optionalAlumnosId().map(f -> "alumnosId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
