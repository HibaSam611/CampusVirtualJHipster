package com.app.campusvirtual.domain;

import static com.app.campusvirtual.domain.TareaTestSamples.*;
import static com.app.campusvirtual.domain.TemaTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.app.campusvirtual.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TareaTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Tarea.class);
        Tarea tarea1 = getTareaSample1();
        Tarea tarea2 = new Tarea();
        assertThat(tarea1).isNotEqualTo(tarea2);

        tarea2.setId(tarea1.getId());
        assertThat(tarea1).isEqualTo(tarea2);

        tarea2 = getTareaSample2();
        assertThat(tarea1).isNotEqualTo(tarea2);
    }

    @Test
    void temaTest() {
        Tarea tarea = getTareaRandomSampleGenerator();
        Tema temaBack = getTemaRandomSampleGenerator();

        tarea.setTema(temaBack);
        assertThat(tarea.getTema()).isEqualTo(temaBack);

        tarea.tema(null);
        assertThat(tarea.getTema()).isNull();
    }
}
