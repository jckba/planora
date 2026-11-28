package com.planora.backend;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.postgresql.PostgreSQLContainer;

public abstract class IntegrationTest {

    @ServiceConnection
    static final PostgreSQLContainer POSTGRES =
        new PostgreSQLContainer("postgres:18-alpine")
            .withDatabaseName("planora")
            .withUsername("planora")
            .withPassword("planora");

    static {
        POSTGRES.start();
    }
}


