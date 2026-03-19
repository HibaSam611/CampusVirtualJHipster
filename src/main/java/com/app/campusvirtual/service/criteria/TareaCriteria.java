package com.app.campusvirtual.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.app.campusvirtual.domain.Tarea} entity. This class is used
 * in {@link com.app.campusvirtual.web.rest.TareaResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /tareas?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TareaCriteria implements Serializable, Criteria {

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter titulo;

    private InstantFilter fechaLimite;

    private LongFilter temaId;

    private Boolean distinct;

    public TareaCriteria() {}

    public TareaCriteria(TareaCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.titulo = other.optionalTitulo().map(StringFilter::copy).orElse(null);
        this.fechaLimite = other.optionalFechaLimite().map(InstantFilter::copy).orElse(null);
        this.temaId = other.optionalTemaId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public TareaCriteria copy() {
        return new TareaCriteria(this);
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

    public StringFilter getTitulo() {
        return titulo;
    }

    public Optional<StringFilter> optionalTitulo() {
        return Optional.ofNullable(titulo);
    }

    public StringFilter titulo() {
        if (titulo == null) {
            setTitulo(new StringFilter());
        }
        return titulo;
    }

    public void setTitulo(StringFilter titulo) {
        this.titulo = titulo;
    }

    public InstantFilter getFechaLimite() {
        return fechaLimite;
    }

    public Optional<InstantFilter> optionalFechaLimite() {
        return Optional.ofNullable(fechaLimite);
    }

    public InstantFilter fechaLimite() {
        if (fechaLimite == null) {
            setFechaLimite(new InstantFilter());
        }
        return fechaLimite;
    }

    public void setFechaLimite(InstantFilter fechaLimite) {
        this.fechaLimite = fechaLimite;
    }

    public LongFilter getTemaId() {
        return temaId;
    }

    public Optional<LongFilter> optionalTemaId() {
        return Optional.ofNullable(temaId);
    }

    public LongFilter temaId() {
        if (temaId == null) {
            setTemaId(new LongFilter());
        }
        return temaId;
    }

    public void setTemaId(LongFilter temaId) {
        this.temaId = temaId;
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
        final TareaCriteria that = (TareaCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(titulo, that.titulo) &&
            Objects.equals(fechaLimite, that.fechaLimite) &&
            Objects.equals(temaId, that.temaId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, titulo, fechaLimite, temaId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TareaCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalTitulo().map(f -> "titulo=" + f + ", ").orElse("") +
            optionalFechaLimite().map(f -> "fechaLimite=" + f + ", ").orElse("") +
            optionalTemaId().map(f -> "temaId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
