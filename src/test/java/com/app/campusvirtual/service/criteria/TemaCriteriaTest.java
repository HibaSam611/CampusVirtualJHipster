package com.app.campusvirtual.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class TemaCriteriaTest {

    @Test
    void newTemaCriteriaHasAllFiltersNullTest() {
        var temaCriteria = new TemaCriteria();
        assertThat(temaCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void temaCriteriaFluentMethodsCreatesFiltersTest() {
        var temaCriteria = new TemaCriteria();

        setAllFilters(temaCriteria);

        assertThat(temaCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void temaCriteriaCopyCreatesNullFilterTest() {
        var temaCriteria = new TemaCriteria();
        var copy = temaCriteria.copy();

        assertThat(temaCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(temaCriteria)
        );
    }

    @Test
    void temaCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var temaCriteria = new TemaCriteria();
        setAllFilters(temaCriteria);

        var copy = temaCriteria.copy();

        assertThat(temaCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(temaCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var temaCriteria = new TemaCriteria();

        assertThat(temaCriteria).hasToString("TemaCriteria{}");
    }

    private static void setAllFilters(TemaCriteria temaCriteria) {
        temaCriteria.id();
        temaCriteria.titulo();
        temaCriteria.orden();
        temaCriteria.cursoId();
        temaCriteria.distinct();
    }

    private static Condition<TemaCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getTitulo()) &&
                condition.apply(criteria.getOrden()) &&
                condition.apply(criteria.getCursoId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<TemaCriteria> copyFiltersAre(TemaCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getTitulo(), copy.getTitulo()) &&
                condition.apply(criteria.getOrden(), copy.getOrden()) &&
                condition.apply(criteria.getCursoId(), copy.getCursoId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
