package com.app.campusvirtual.service.mapper;

import static com.app.campusvirtual.domain.TareaAsserts.*;
import static com.app.campusvirtual.domain.TareaTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TareaMapperTest {

    private TareaMapper tareaMapper;

    @BeforeEach
    void setUp() {
        tareaMapper = new TareaMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getTareaSample1();
        var actual = tareaMapper.toEntity(tareaMapper.toDto(expected));
        assertTareaAllPropertiesEquals(expected, actual);
    }
}
