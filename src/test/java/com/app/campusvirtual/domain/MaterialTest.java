package com.app.campusvirtual.domain;

import static com.app.campusvirtual.domain.MaterialTestSamples.*;
import static com.app.campusvirtual.domain.TemaTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.app.campusvirtual.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class MaterialTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Material.class);
        Material material1 = getMaterialSample1();
        Material material2 = new Material();
        assertThat(material1).isNotEqualTo(material2);

        material2.setId(material1.getId());
        assertThat(material1).isEqualTo(material2);

        material2 = getMaterialSample2();
        assertThat(material1).isNotEqualTo(material2);
    }

    @Test
    void temaTest() {
        Material material = getMaterialRandomSampleGenerator();
        Tema temaBack = getTemaRandomSampleGenerator();

        material.setTema(temaBack);
        assertThat(material.getTema()).isEqualTo(temaBack);

        material.tema(null);
        assertThat(material.getTema()).isNull();
    }
}
