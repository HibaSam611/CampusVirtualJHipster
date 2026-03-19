package com.app.campusvirtual.service.mapper;

import static com.app.campusvirtual.domain.MensajeAsserts.*;
import static com.app.campusvirtual.domain.MensajeTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MensajeMapperTest {

    private MensajeMapper mensajeMapper;

    @BeforeEach
    void setUp() {
        mensajeMapper = new MensajeMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getMensajeSample1();
        var actual = mensajeMapper.toEntity(mensajeMapper.toDto(expected));
        assertMensajeAllPropertiesEquals(expected, actual);
    }
}
