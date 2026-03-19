package com.app.campusvirtual.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class MensajeTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Mensaje getMensajeSample1() {
        return new Mensaje().id(1L).contenido("contenido1");
    }

    public static Mensaje getMensajeSample2() {
        return new Mensaje().id(2L).contenido("contenido2");
    }

    public static Mensaje getMensajeRandomSampleGenerator() {
        return new Mensaje().id(longCount.incrementAndGet()).contenido(UUID.randomUUID().toString());
    }
}
