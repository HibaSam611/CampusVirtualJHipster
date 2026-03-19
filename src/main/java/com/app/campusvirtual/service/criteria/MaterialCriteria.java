package com.app.campusvirtual.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.app.campusvirtual.domain.Material} entity. This class is used
 * in {@link com.app.campusvirtual.web.rest.MaterialResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /materials?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class MaterialCriteria implements Serializable, Criteria {

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter titulo;

    private StringFilter rutaArchivo;

    private StringFilter enlaceExterno;

    private LongFilter temaId;

    private Boolean distinct;

    public MaterialCriteria() {}

    public MaterialCriteria(MaterialCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.titulo = other.optionalTitulo().map(StringFilter::copy).orElse(null);
        this.rutaArchivo = other.optionalRutaArchivo().map(StringFilter::copy).orElse(null);
        this.enlaceExterno = other.optionalEnlaceExterno().map(StringFilter::copy).orElse(null);
        this.temaId = other.optionalTemaId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public MaterialCriteria copy() {
        return new MaterialCriteria(this);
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

    public StringFilter getRutaArchivo() {
        return rutaArchivo;
    }

    public Optional<StringFilter> optionalRutaArchivo() {
        return Optional.ofNullable(rutaArchivo);
    }

    public StringFilter rutaArchivo() {
        if (rutaArchivo == null) {
            setRutaArchivo(new StringFilter());
        }
        return rutaArchivo;
    }

    public void setRutaArchivo(StringFilter rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    public StringFilter getEnlaceExterno() {
        return enlaceExterno;
    }

    public Optional<StringFilter> optionalEnlaceExterno() {
        return Optional.ofNullable(enlaceExterno);
    }

    public StringFilter enlaceExterno() {
        if (enlaceExterno == null) {
            setEnlaceExterno(new StringFilter());
        }
        return enlaceExterno;
    }

    public void setEnlaceExterno(StringFilter enlaceExterno) {
        this.enlaceExterno = enlaceExterno;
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
        final MaterialCriteria that = (MaterialCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(titulo, that.titulo) &&
            Objects.equals(rutaArchivo, that.rutaArchivo) &&
            Objects.equals(enlaceExterno, that.enlaceExterno) &&
            Objects.equals(temaId, that.temaId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, titulo, rutaArchivo, enlaceExterno, temaId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MaterialCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalTitulo().map(f -> "titulo=" + f + ", ").orElse("") +
            optionalRutaArchivo().map(f -> "rutaArchivo=" + f + ", ").orElse("") +
            optionalEnlaceExterno().map(f -> "enlaceExterno=" + f + ", ").orElse("") +
            optionalTemaId().map(f -> "temaId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
