package com.app.campusvirtual.service.mapper;

import static com.app.campusvirtual.domain.TemaAsserts.*;
import static com.app.campusvirtual.domain.TemaTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TemaMapperTest {

    private TemaMapper temaMapper;

    @BeforeEach
    void setUp() {
        temaMapper = new TemaMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getTemaSample1();
        var actual = temaMapper.toEntity(temaMapper.toDto(expected));
        assertTemaAllPropertiesEquals(expected, actual);
    }
}
