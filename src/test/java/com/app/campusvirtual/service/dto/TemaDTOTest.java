package com.app.campusvirtual.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.app.campusvirtual.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TemaDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(TemaDTO.class);
        TemaDTO temaDTO1 = new TemaDTO();
        temaDTO1.setId(1L);
        TemaDTO temaDTO2 = new TemaDTO();
        assertThat(temaDTO1).isNotEqualTo(temaDTO2);
        temaDTO2.setId(temaDTO1.getId());
        assertThat(temaDTO1).isEqualTo(temaDTO2);
        temaDTO2.setId(2L);
        assertThat(temaDTO1).isNotEqualTo(temaDTO2);
        temaDTO1.setId(null);
        assertThat(temaDTO1).isNotEqualTo(temaDTO2);
    }
}
