package com.app.campusvirtual;

import com.app.campusvirtual.config.AsyncSyncConfiguration;
import com.app.campusvirtual.config.DatabaseTestcontainer;
import com.app.campusvirtual.config.JacksonConfiguration;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = {
        CampusVirtualMelitApp.class,
        JacksonConfiguration.class,
        AsyncSyncConfiguration.class,
        com.app.campusvirtual.config.JacksonHibernateConfiguration.class,
    }
)
@ImportTestcontainers(DatabaseTestcontainer.class)
public @interface IntegrationTest {}
