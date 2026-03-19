package com.app.campusvirtual.service.mapper;

import static com.app.campusvirtual.domain.MaterialAsserts.*;
import static com.app.campusvirtual.domain.MaterialTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MaterialMapperTest {

    private MaterialMapper materialMapper;

    @BeforeEach
    void setUp() {
        materialMapper = new MaterialMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getMaterialSample1();
        var actual = materialMapper.toEntity(materialMapper.toDto(expected));
        assertMaterialAllPropertiesEquals(expected, actual);
    }
}
