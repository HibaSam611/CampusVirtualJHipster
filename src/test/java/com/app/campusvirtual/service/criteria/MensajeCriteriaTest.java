package com.app.campusvirtual.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class MensajeCriteriaTest {

    @Test
    void newMensajeCriteriaHasAllFiltersNullTest() {
        var mensajeCriteria = new MensajeCriteria();
        assertThat(mensajeCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void mensajeCriteriaFluentMethodsCreatesFiltersTest() {
        var mensajeCriteria = new MensajeCriteria();

        setAllFilters(mensajeCriteria);

        assertThat(mensajeCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void mensajeCriteriaCopyCreatesNullFilterTest() {
        var mensajeCriteria = new MensajeCriteria();
        var copy = mensajeCriteria.copy();

        assertThat(mensajeCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(mensajeCriteria)
        );
    }

    @Test
    void mensajeCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var mensajeCriteria = new MensajeCriteria();
        setAllFilters(mensajeCriteria);

        var copy = mensajeCriteria.copy();

        assertThat(mensajeCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(mensajeCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var mensajeCriteria = new MensajeCriteria();

        assertThat(mensajeCriteria).hasToString("MensajeCriteria{}");
    }

    private static void setAllFilters(MensajeCriteria mensajeCriteria) {
        mensajeCriteria.id();
        mensajeCriteria.contenido();
        mensajeCriteria.fechaEnvio();
        mensajeCriteria.leido();
        mensajeCriteria.chatId();
        mensajeCriteria.creadorId();
        mensajeCriteria.distinct();
    }

    private static Condition<MensajeCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getContenido()) &&
                condition.apply(criteria.getFechaEnvio()) &&
                condition.apply(criteria.getLeido()) &&
                condition.apply(criteria.getChatId()) &&
                condition.apply(criteria.getCreadorId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<MensajeCriteria> copyFiltersAre(MensajeCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getContenido(), copy.getContenido()) &&
                condition.apply(criteria.getFechaEnvio(), copy.getFechaEnvio()) &&
                condition.apply(criteria.getLeido(), copy.getLeido()) &&
                condition.apply(criteria.getChatId(), copy.getChatId()) &&
                condition.apply(criteria.getCreadorId(), copy.getCreadorId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
