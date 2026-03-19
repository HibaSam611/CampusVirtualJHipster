package com.app.campusvirtual.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.app.campusvirtual.domain.Mensaje} entity. This class is used
 * in {@link com.app.campusvirtual.web.rest.MensajeResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /mensajes?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class MensajeCriteria implements Serializable, Criteria {

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter contenido;

    private InstantFilter fechaEnvio;

    private BooleanFilter leido;

    private LongFilter chatId;

    private LongFilter creadorId;

    private Boolean distinct;

    public MensajeCriteria() {}

    public MensajeCriteria(MensajeCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.contenido = other.optionalContenido().map(StringFilter::copy).orElse(null);
        this.fechaEnvio = other.optionalFechaEnvio().map(InstantFilter::copy).orElse(null);
        this.leido = other.optionalLeido().map(BooleanFilter::copy).orElse(null);
        this.chatId = other.optionalChatId().map(LongFilter::copy).orElse(null);
        this.creadorId = other.optionalCreadorId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public MensajeCriteria copy() {
        return new MensajeCriteria(this);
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

    public StringFilter getContenido() {
        return contenido;
    }

    public Optional<StringFilter> optionalContenido() {
        return Optional.ofNullable(contenido);
    }

    public StringFilter contenido() {
        if (contenido == null) {
            setContenido(new StringFilter());
        }
        return contenido;
    }

    public void setContenido(StringFilter contenido) {
        this.contenido = contenido;
    }

    public InstantFilter getFechaEnvio() {
        return fechaEnvio;
    }

    public Optional<InstantFilter> optionalFechaEnvio() {
        return Optional.ofNullable(fechaEnvio);
    }

    public InstantFilter fechaEnvio() {
        if (fechaEnvio == null) {
            setFechaEnvio(new InstantFilter());
        }
        return fechaEnvio;
    }

    public void setFechaEnvio(InstantFilter fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public BooleanFilter getLeido() {
        return leido;
    }

    public Optional<BooleanFilter> optionalLeido() {
        return Optional.ofNullable(leido);
    }

    public BooleanFilter leido() {
        if (leido == null) {
            setLeido(new BooleanFilter());
        }
        return leido;
    }

    public void setLeido(BooleanFilter leido) {
        this.leido = leido;
    }

    public LongFilter getChatId() {
        return chatId;
    }

    public Optional<LongFilter> optionalChatId() {
        return Optional.ofNullable(chatId);
    }

    public LongFilter chatId() {
        if (chatId == null) {
            setChatId(new LongFilter());
        }
        return chatId;
    }

    public void setChatId(LongFilter chatId) {
        this.chatId = chatId;
    }

    public LongFilter getCreadorId() {
        return creadorId;
    }

    public Optional<LongFilter> optionalCreadorId() {
        return Optional.ofNullable(creadorId);
    }

    public LongFilter creadorId() {
        if (creadorId == null) {
            setCreadorId(new LongFilter());
        }
        return creadorId;
    }

    public void setCreadorId(LongFilter creadorId) {
        this.creadorId = creadorId;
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
        final MensajeCriteria that = (MensajeCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(contenido, that.contenido) &&
            Objects.equals(fechaEnvio, that.fechaEnvio) &&
            Objects.equals(leido, that.leido) &&
            Objects.equals(chatId, that.chatId) &&
            Objects.equals(creadorId, that.creadorId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, contenido, fechaEnvio, leido, chatId, creadorId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MensajeCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalContenido().map(f -> "contenido=" + f + ", ").orElse("") +
            optionalFechaEnvio().map(f -> "fechaEnvio=" + f + ", ").orElse("") +
            optionalLeido().map(f -> "leido=" + f + ", ").orElse("") +
            optionalChatId().map(f -> "chatId=" + f + ", ").orElse("") +
            optionalCreadorId().map(f -> "creadorId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
