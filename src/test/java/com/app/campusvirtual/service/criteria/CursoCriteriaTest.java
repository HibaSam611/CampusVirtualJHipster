package com.app.campusvirtual.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class CursoCriteriaTest {

    @Test
    void newCursoCriteriaHasAllFiltersNullTest() {
        var cursoCriteria = new CursoCriteria();
        assertThat(cursoCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void cursoCriteriaFluentMethodsCreatesFiltersTest() {
        var cursoCriteria = new CursoCriteria();

        setAllFilters(cursoCriteria);

        assertThat(cursoCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void cursoCriteriaCopyCreatesNullFilterTest() {
        var cursoCriteria = new CursoCriteria();
        var copy = cursoCriteria.copy();

        assertThat(cursoCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(cursoCriteria)
        );
    }

    @Test
    void cursoCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var cursoCriteria = new CursoCriteria();
        setAllFilters(cursoCriteria);

        var copy = cursoCriteria.copy();

        assertThat(cursoCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(cursoCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var cursoCriteria = new CursoCriteria();

        assertThat(cursoCriteria).hasToString("CursoCriteria{}");
    }

    private static void setAllFilters(CursoCriteria cursoCriteria) {
        cursoCriteria.id();
        cursoCriteria.nombre();
        cursoCriteria.descripcion();
        cursoCriteria.esPublico();
        cursoCriteria.contrasenaAcceso();
        cursoCriteria.fechaCreacion();
        cursoCriteria.profesorId();
        cursoCriteria.alumnosId();
        cursoCriteria.distinct();
    }

    private static Condition<CursoCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getNombre()) &&
                condition.apply(criteria.getDescripcion()) &&
                condition.apply(criteria.getEsPublico()) &&
                condition.apply(criteria.getContrasenaAcceso()) &&
                condition.apply(criteria.getFechaCreacion()) &&
                condition.apply(criteria.getProfesorId()) &&
                condition.apply(criteria.getAlumnosId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<CursoCriteria> copyFiltersAre(CursoCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getNombre(), copy.getNombre()) &&
                condition.apply(criteria.getDescripcion(), copy.getDescripcion()) &&
                condition.apply(criteria.getEsPublico(), copy.getEsPublico()) &&
                condition.apply(criteria.getContrasenaAcceso(), copy.getContrasenaAcceso()) &&
                condition.apply(criteria.getFechaCreacion(), copy.getFechaCreacion()) &&
                condition.apply(criteria.getProfesorId(), copy.getProfesorId()) &&
                condition.apply(criteria.getAlumnosId(), copy.getAlumnosId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
