package com.napier.sem;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.OptionalLong;

import static org.junit.jupiter.api.Assertions.*;

class PopulationRepositoryIT {

    private static Connection connection;
    private static PopulationRepository repository;

    @BeforeAll
    static void connect() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        assertNotNull(url, "DB_URL must be configured");
        assertNotNull(user, "DB_USER must be configured");
        assertNotNull(password, "DB_PASSWORD must be configured");

        connection = DriverManager.getConnection(url, user, password);
        repository = new PopulationRepository(connection);
    }

    @AfterAll
    static void disconnect() throws SQLException {
        if (connection != null) {
            connection.close();
        }
    }

    // Report 23
    @Test
    void continentBreakdownReturnsCorrectPopulation() throws SQLException {
        PopulationBreakdown report =
                repository.continentBreakdown("Asia").orElseThrow();

        assertEquals("Asia", report.name());
        assertTrue(report.totalPopulation() > 0);
        assertTrue(report.cityPopulation() > 0);
        assertEquals(
                report.totalPopulation(),
                report.cityPopulation() + report.nonCityPopulation()
        );
        assertEquals(100.0,
                report.cityPercentage() + report.nonCityPercentage(),
                0.001);
    }

    // Report 24
    @Test
    void regionBreakdownReturnsCorrectPopulation() throws SQLException {
        PopulationBreakdown report =
                repository.regionBreakdown("Eastern Asia").orElseThrow();

        assertEquals("Eastern Asia", report.name());
        assertTrue(report.totalPopulation() > 0);
        assertEquals(
                report.totalPopulation(),
                report.cityPopulation() + report.nonCityPopulation()
        );
    }

    // Report 25
    @Test
    void countryBreakdownReturnsCorrectPopulation() throws SQLException {
        PopulationBreakdown report =
                repository.countryBreakdown("GBR").orElseThrow();

        assertEquals("United Kingdom", report.name());
        assertTrue(report.totalPopulation() > 0);
        assertEquals(
                report.totalPopulation(),
                report.cityPopulation() + report.nonCityPopulation()
        );
    }

    // Report 26
    @Test
    void worldPopulationExceedsIntegerRange() throws SQLException {
        assertTrue(repository.worldPopulation() > Integer.MAX_VALUE);
    }

    // Report 27
    @Test
    void continentPopulationReturnsCorrectTotal() throws SQLException {
        OptionalLong population =
                repository.continentPopulation("Asia");

        assertTrue(population.isPresent());
        assertTrue(population.getAsLong() > 0);

        assertEquals(
                repository.continentBreakdown("Asia")
                        .orElseThrow().totalPopulation(),
                population.getAsLong()
        );
    }

    // Report 28
    @Test
    void regionPopulationReturnsCorrectTotal() throws SQLException {
        OptionalLong population =
                repository.regionPopulation("Eastern Asia");

        assertTrue(population.isPresent());

        assertEquals(
                repository.regionBreakdown("Eastern Asia")
                        .orElseThrow().totalPopulation(),
                population.getAsLong()
        );
    }

    // Report 29
    @Test
    void countryPopulationReturnsCorrectTotal() throws SQLException {
        OptionalLong population =
                repository.countryPopulation("CHN");

        assertTrue(population.isPresent());
        assertEquals(1_277_558_000L, population.getAsLong());
    }

    // Report 30
    @Test
    void districtPopulationReturnsCorrectTotal() throws SQLException {
        OptionalLong population =
                repository.districtPopulation("England");

        assertTrue(population.isPresent());
        assertTrue(population.getAsLong() > 0);
    }

    // Report 31
    @Test
    void cityPopulationReturnsCorrectTotal() throws SQLException {
        OptionalLong population = repository.cityPopulation(1);

        assertTrue(population.isPresent());
        assertTrue(population.getAsLong() > 0);
    }

    @Test
    void missingContinentReturnsEmpty() throws SQLException {
        assertTrue(repository.continentBreakdown(
                "Unknown Continent").isEmpty());
        assertTrue(repository.continentPopulation(
                "Unknown Continent").isEmpty());
    }

    @Test
    void missingRegionReturnsEmpty() throws SQLException {
        assertTrue(repository.regionBreakdown(
                "Unknown Region").isEmpty());
        assertTrue(repository.regionPopulation(
                "Unknown Region").isEmpty());
    }

    @Test
    void missingCountryReturnsEmpty() throws SQLException {
        assertTrue(repository.countryBreakdown("ZZZ").isEmpty());
        assertTrue(repository.countryPopulation("ZZZ").isEmpty());
    }

    @Test
    void missingDistrictReturnsEmpty() throws SQLException {
        assertTrue(repository.districtPopulation(
                "Unknown District XYZ").isEmpty());
    }

    @Test
    void missingCityReturnsEmpty() throws SQLException {
        assertTrue(repository.cityPopulation(
                Integer.MAX_VALUE).isEmpty());
    }

    @Test
    void rejectsNullGeographicParameters() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repository.continentPopulation(null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repository.regionPopulation(null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repository.countryPopulation(null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repository.districtPopulation(null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repository.continentBreakdown(null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repository.regionBreakdown(null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repository.countryBreakdown(null))
        );
    }

    @Test
    void rejectsEmptyGeographicParameters() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repository.continentPopulation("")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repository.regionPopulation("  ")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repository.countryPopulation("")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repository.districtPopulation(" "))
        );
    }

    @Test
    void rejectsInvalidCityId() {
        assertThrows(IllegalArgumentException.class,
                () -> repository.cityPopulation(0));

        assertThrows(IllegalArgumentException.class,
                () -> repository.cityPopulation(-1));
    }
}
