package com.app.campusvirtual.service.mapper;

import static com.app.campusvirtual.domain.EntregaAsserts.*;
import static com.app.campusvirtual.domain.EntregaTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EntregaMapperTest {

    private EntregaMapper entregaMapper;

    @BeforeEach
    void setUp() {
        entregaMapper = new EntregaMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getEntregaSample1();
        var actual = entregaMapper.toEntity(entregaMapper.toDto(expected));
        assertEntregaAllPropertiesEquals(expected, actual);
    }
}
