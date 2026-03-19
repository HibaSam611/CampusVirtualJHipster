package com.app.campusvirtual.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class EntregaTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Entrega getEntregaSample1() {
        return new Entrega().id(1L).rutaArchivo("rutaArchivo1");
    }

    public static Entrega getEntregaSample2() {
        return new Entrega().id(2L).rutaArchivo("rutaArchivo2");
    }

    public static Entrega getEntregaRandomSampleGenerator() {
        return new Entrega().id(longCount.incrementAndGet()).rutaArchivo(UUID.randomUUID().toString());
    }
}
