package com.lottery.admin.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Runtime smoke for the required PostgreSQL and Redis container dependencies. */
@Disabled("Enable when Docker images are available in CI/local environment")
@Testcontainers
class Phase2ContainersTest {
    @Container static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16");
    @Container static final GenericContainer<?> REDIS = new GenericContainer<>("redis:7").withExposedPorts(6379);
    @Test void containersAreAvailable() { }
}
