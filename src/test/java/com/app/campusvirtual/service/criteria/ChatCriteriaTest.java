package com.app.campusvirtual.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class ChatCriteriaTest {

    @Test
    void newChatCriteriaHasAllFiltersNullTest() {
        var chatCriteria = new ChatCriteria();
        assertThat(chatCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void chatCriteriaFluentMethodsCreatesFiltersTest() {
        var chatCriteria = new ChatCriteria();

        setAllFilters(chatCriteria);

        assertThat(chatCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void chatCriteriaCopyCreatesNullFilterTest() {
        var chatCriteria = new ChatCriteria();
        var copy = chatCriteria.copy();

        assertThat(chatCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(chatCriteria)
        );
    }

    @Test
    void chatCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var chatCriteria = new ChatCriteria();
        setAllFilters(chatCriteria);

        var copy = chatCriteria.copy();

        assertThat(chatCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(chatCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var chatCriteria = new ChatCriteria();

        assertThat(chatCriteria).hasToString("ChatCriteria{}");
    }

    private static void setAllFilters(ChatCriteria chatCriteria) {
        chatCriteria.id();
        chatCriteria.nombre();
        chatCriteria.fechaCreacion();
        chatCriteria.cursoId();
        chatCriteria.adminId();
        chatCriteria.usuariosId();
        chatCriteria.distinct();
    }

    private static Condition<ChatCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getNombre()) &&
                condition.apply(criteria.getFechaCreacion()) &&
                condition.apply(criteria.getCursoId()) &&
                condition.apply(criteria.getAdminId()) &&
                condition.apply(criteria.getUsuariosId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<ChatCriteria> copyFiltersAre(ChatCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getNombre(), copy.getNombre()) &&
                condition.apply(criteria.getFechaCreacion(), copy.getFechaCreacion()) &&
                condition.apply(criteria.getCursoId(), copy.getCursoId()) &&
                condition.apply(criteria.getAdminId(), copy.getAdminId()) &&
                condition.apply(criteria.getUsuariosId(), copy.getUsuariosId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
