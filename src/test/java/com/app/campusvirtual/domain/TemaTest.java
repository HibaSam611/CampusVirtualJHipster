package com.app.campusvirtual.domain;

import static com.app.campusvirtual.domain.CursoTestSamples.*;
import static com.app.campusvirtual.domain.TemaTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.app.campusvirtual.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TemaTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Tema.class);
        Tema tema1 = getTemaSample1();
        Tema tema2 = new Tema();
        assertThat(tema1).isNotEqualTo(tema2);

        tema2.setId(tema1.getId());
        assertThat(tema1).isEqualTo(tema2);

        tema2 = getTemaSample2();
        assertThat(tema1).isNotEqualTo(tema2);
    }

    @Test
    void cursoTest() {
        Tema tema = getTemaRandomSampleGenerator();
        Curso cursoBack = getCursoRandomSampleGenerator();

        tema.setCurso(cursoBack);
        assertThat(tema.getCurso()).isEqualTo(cursoBack);

        tema.curso(null);
        assertThat(tema.getCurso()).isNull();
    }
}
