package com.app.campusvirtual.domain;

import static com.app.campusvirtual.domain.EntregaTestSamples.*;
import static com.app.campusvirtual.domain.TareaTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.app.campusvirtual.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class EntregaTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Entrega.class);
        Entrega entrega1 = getEntregaSample1();
        Entrega entrega2 = new Entrega();
        assertThat(entrega1).isNotEqualTo(entrega2);

        entrega2.setId(entrega1.getId());
        assertThat(entrega1).isEqualTo(entrega2);

        entrega2 = getEntregaSample2();
        assertThat(entrega1).isNotEqualTo(entrega2);
    }

    @Test
    void tareaTest() {
        Entrega entrega = getEntregaRandomSampleGenerator();
        Tarea tareaBack = getTareaRandomSampleGenerator();

        entrega.setTarea(tareaBack);
        assertThat(entrega.getTarea()).isEqualTo(tareaBack);

        entrega.tarea(null);
        assertThat(entrega.getTarea()).isNull();
    }
}
