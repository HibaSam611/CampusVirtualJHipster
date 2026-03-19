package com.app.campusvirtual.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class TemaTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Tema getTemaSample1() {
        return new Tema().id(1L).titulo("titulo1").orden(1);
    }

    public static Tema getTemaSample2() {
        return new Tema().id(2L).titulo("titulo2").orden(2);
    }

    public static Tema getTemaRandomSampleGenerator() {
        return new Tema().id(longCount.incrementAndGet()).titulo(UUID.randomUUID().toString()).orden(intCount.incrementAndGet());
    }
}
