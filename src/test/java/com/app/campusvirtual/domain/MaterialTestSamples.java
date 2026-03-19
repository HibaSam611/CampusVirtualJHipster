package com.app.campusvirtual.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class MaterialTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Material getMaterialSample1() {
        return new Material().id(1L).titulo("titulo1").rutaArchivo("rutaArchivo1").enlaceExterno("enlaceExterno1");
    }

    public static Material getMaterialSample2() {
        return new Material().id(2L).titulo("titulo2").rutaArchivo("rutaArchivo2").enlaceExterno("enlaceExterno2");
    }

    public static Material getMaterialRandomSampleGenerator() {
        return new Material()
            .id(longCount.incrementAndGet())
            .titulo(UUID.randomUUID().toString())
            .rutaArchivo(UUID.randomUUID().toString())
            .enlaceExterno(UUID.randomUUID().toString());
    }
}
