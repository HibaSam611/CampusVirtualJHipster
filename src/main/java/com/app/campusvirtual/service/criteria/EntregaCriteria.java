package com.app.campusvirtual.service.criteria;

import com.app.campusvirtual.domain.enumeration.EstadoEntrega;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.app.campusvirtual.domain.Entrega} entity. This class is used
 * in {@link com.app.campusvirtual.web.rest.EntregaResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /entregas?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EntregaCriteria implements Serializable, Criteria {

    /**
     * Class for filtering EstadoEntrega
     */
    public static class EstadoEntregaFilter extends Filter<EstadoEntrega> {

        public EstadoEntregaFilter() {}

        public EstadoEntregaFilter(EstadoEntregaFilter filter) {
            super(filter);
        }

        @Override
        public EstadoEntregaFilter copy() {
            return new EstadoEntregaFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private InstantFilter fechaInicio;

    private InstantFilter fechaEntrega;

    private StringFilter rutaArchivo;

    private DoubleFilter nota;

    private EstadoEntregaFilter estado;

    private LongFilter tareaId;

    private LongFilter alumnoId;

    private Boolean distinct;

    public EntregaCriteria() {}

    public EntregaCriteria(EntregaCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.fechaInicio = other.optionalFechaInicio().map(InstantFilter::copy).orElse(null);
        this.fechaEntrega = other.optionalFechaEntrega().map(InstantFilter::copy).orElse(null);
        this.rutaArchivo = other.optionalRutaArchivo().map(StringFilter::copy).orElse(null);
        this.nota = other.optionalNota().map(DoubleFilter::copy).orElse(null);
        this.estado = other.optionalEstado().map(EstadoEntregaFilter::copy).orElse(null);
        this.tareaId = other.optionalTareaId().map(LongFilter::copy).orElse(null);
        this.alumnoId = other.optionalAlumnoId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public EntregaCriteria copy() {
        return new EntregaCriteria(this);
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

    public InstantFilter getFechaInicio() {
        return fechaInicio;
    }

    public Optional<InstantFilter> optionalFechaInicio() {
        return Optional.ofNullable(fechaInicio);
    }

    public InstantFilter fechaInicio() {
        if (fechaInicio == null) {
            setFechaInicio(new InstantFilter());
        }
        return fechaInicio;
    }

    public void setFechaInicio(InstantFilter fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public InstantFilter getFechaEntrega() {
        return fechaEntrega;
    }

    public Optional<InstantFilter> optionalFechaEntrega() {
        return Optional.ofNullable(fechaEntrega);
    }

    public InstantFilter fechaEntrega() {
        if (fechaEntrega == null) {
            setFechaEntrega(new InstantFilter());
        }
        return fechaEntrega;
    }

    public void setFechaEntrega(InstantFilter fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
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

    public DoubleFilter getNota() {
        return nota;
    }

    public Optional<DoubleFilter> optionalNota() {
        return Optional.ofNullable(nota);
    }

    public DoubleFilter nota() {
        if (nota == null) {
            setNota(new DoubleFilter());
        }
        return nota;
    }

    public void setNota(DoubleFilter nota) {
        this.nota = nota;
    }

    public EstadoEntregaFilter getEstado() {
        return estado;
    }

    public Optional<EstadoEntregaFilter> optionalEstado() {
        return Optional.ofNullable(estado);
    }

    public EstadoEntregaFilter estado() {
        if (estado == null) {
            setEstado(new EstadoEntregaFilter());
        }
        return estado;
    }

    public void setEstado(EstadoEntregaFilter estado) {
        this.estado = estado;
    }

    public LongFilter getTareaId() {
        return tareaId;
    }

    public Optional<LongFilter> optionalTareaId() {
        return Optional.ofNullable(tareaId);
    }

    public LongFilter tareaId() {
        if (tareaId == null) {
            setTareaId(new LongFilter());
        }
        return tareaId;
    }

    public void setTareaId(LongFilter tareaId) {
        this.tareaId = tareaId;
    }

    public LongFilter getAlumnoId() {
        return alumnoId;
    }

    public Optional<LongFilter> optionalAlumnoId() {
        return Optional.ofNullable(alumnoId);
    }

    public LongFilter alumnoId() {
        if (alumnoId == null) {
            setAlumnoId(new LongFilter());
        }
        return alumnoId;
    }

    public void setAlumnoId(LongFilter alumnoId) {
        this.alumnoId = alumnoId;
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
        final EntregaCriteria that = (EntregaCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(fechaInicio, that.fechaInicio) &&
            Objects.equals(fechaEntrega, that.fechaEntrega) &&
            Objects.equals(rutaArchivo, that.rutaArchivo) &&
            Objects.equals(nota, that.nota) &&
            Objects.equals(estado, that.estado) &&
            Objects.equals(tareaId, that.tareaId) &&
            Objects.equals(alumnoId, that.alumnoId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, fechaInicio, fechaEntrega, rutaArchivo, nota, estado, tareaId, alumnoId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EntregaCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalFechaInicio().map(f -> "fechaInicio=" + f + ", ").orElse("") +
            optionalFechaEntrega().map(f -> "fechaEntrega=" + f + ", ").orElse("") +
            optionalRutaArchivo().map(f -> "rutaArchivo=" + f + ", ").orElse("") +
            optionalNota().map(f -> "nota=" + f + ", ").orElse("") +
            optionalEstado().map(f -> "estado=" + f + ", ").orElse("") +
            optionalTareaId().map(f -> "tareaId=" + f + ", ").orElse("") +
            optionalAlumnoId().map(f -> "alumnoId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
