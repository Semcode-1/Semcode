package com.napier.sem;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class CapitalCityRepositoryTest {

    // ==================== Normal Results Tests (Reports 17–22) ====================

    @Test
    void allByPopulationMapsCapitalCityRows() throws SQLException {
        var repo = new CapitalCityRepository(mockConnection(sampleRows()));

        List<CapitalCity> result = repo.allByPopulation();

        assertEquals(2, result.size());
        assertEquals("Tokyo", result.get(0).name());
        assertEquals("Japan", result.get(0).country());
        assertEquals(13_960_000L, result.get(0).population());
        assertEquals("Roseau", result.get(1).name());
    }

    @Test
    void allByContinentMapsFilteredCapitalCities() throws SQLException {
        var repo = new CapitalCityRepository(mockConnection(sampleRows()));

        List<CapitalCity> result = repo.allByContinent("Asia");

        assertEquals(2, result.size());
        assertEquals("Tokyo", result.get(0).name());
        assertEquals("Japan", result.get(0).country());
    }

    @Test
    void allByRegionMapsFilteredCapitalCities() throws SQLException {
        var repo = new CapitalCityRepository(mockConnection(sampleRows()));

        List<CapitalCity> result = repo.allByRegion("Caribbean");

        assertEquals(2, result.size());
        assertEquals("Roseau", result.get(1).name());
        assertEquals("Dominica", result.get(1).country());
    }

    @Test
    void mostPopulousReturnsTopNCapitalCities() throws SQLException {
        var repo = new CapitalCityRepository(mockConnection(sampleRows()));

        List<CapitalCity> result = repo.mostPopulous(1);

        assertEquals(2, result.size());
        assertEquals("Tokyo", result.get(0).name());
    }

    @Test
    void mostPopulousByContinentReturnsFilteredCapitalCities() throws SQLException {
        var repo = new CapitalCityRepository(mockConnection(sampleRows()));

        List<CapitalCity> result = repo.mostPopulousByContinent("Asia", 5);

        assertEquals(2, result.size());
        assertEquals("Tokyo", result.get(0).name());
    }

    @Test
    void mostPopulousByRegionReturnsFilteredCapitalCities() throws SQLException {
        var repo = new CapitalCityRepository(mockConnection(sampleRows()));

        List<CapitalCity> result = repo.mostPopulousByRegion("Caribbean", 5);

        assertEquals(2, result.size());
        assertEquals("Roseau", result.get(1).name());
    }

    // ==================== Empty ResultSet Tests ====================

    @Test
    void allSixReportsReturnEmptyListsWhenNoCapitalCitiesAreFound() throws SQLException {
        var repo = new CapitalCityRepository(mockConnection(List.of()));

        assertAll(
                () -> assertTrue(repo.allByPopulation().isEmpty()),
                () -> assertTrue(repo.allByContinent("Unknown").isEmpty()),
                () -> assertTrue(repo.allByRegion("Unknown").isEmpty()),
                () -> assertTrue(repo.mostPopulous(5).isEmpty()),
                () -> assertTrue(repo.mostPopulousByContinent("Unknown", 5).isEmpty()),
                () -> assertTrue(repo.mostPopulousByRegion("Unknown", 5).isEmpty())
        );
    }

    @Test
    void reportMenuDisplaysMessageWhenCapitalCityFilterHasNoMatches() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ReportMenu menu = new ReportMenu(
                mockConnection(List.of()),
                new PrintStream(output)
        );

        assertDoesNotThrow(() -> menu.runReport(21, "Atlantis", 10));
        assertTrue(output.toString().contains("No matching capital cities found."));
    }

    // ==================== Invalid Input Validation Tests ====================

    @Test
    void rejectsZeroOrNegativeLimits() {
        var repo = new CapitalCityRepository(mockConnection(List.of()));

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repo.mostPopulous(0)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repo.mostPopulous(-3)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repo.mostPopulousByContinent("Asia", 0)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repo.mostPopulousByContinent("Asia", -1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repo.mostPopulousByRegion("Caribbean", 0)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repo.mostPopulousByRegion("Caribbean", -5))
        );
    }

    @Test
    void rejectsNullOrBlankContinentAndRegion() {
        var repo = new CapitalCityRepository(mockConnection(List.of()));

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repo.allByContinent(null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repo.allByContinent("   ")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repo.mostPopulousByContinent(null, 5)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repo.mostPopulousByContinent("", 5)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repo.allByRegion(null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repo.allByRegion(" \t ")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repo.mostPopulousByRegion(null, 5)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> repo.mostPopulousByRegion("", 5))
        );
    }

    // ==================== Lightweight JDBC Test Doubles ====================

    private static List<Map<String, Object>> sampleRows() {
        return List.of(
                Map.of(
                        "Name", "Tokyo",
                        "CountryName", "Japan",
                        "Population", 13_960_000L
                ),
                Map.of(
                        "Name", "Roseau",
                        "CountryName", "Dominica",
                        "Population", 16_582L
                )
        );
    }

    private static Connection mockConnection(List<Map<String, Object>> rows) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if ("prepareStatement".equals(method.getName())) {
                        return mockPreparedStatement(rows);
                    }
                    if ("close".equals(method.getName())) {
                        return null;
                    }
                    throw new UnsupportedOperationException(method.getName());
                }
        );
    }

    private static PreparedStatement mockPreparedStatement(List<Map<String, Object>> rows) {
        return (PreparedStatement) Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(),
                new Class<?>[]{PreparedStatement.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "setString", "setInt", "close" -> {
                            return null;
                        }
                        case "executeQuery" -> {
                            return mockResultSet(rows);
                        }
                        default -> throw new UnsupportedOperationException(method.getName());
                    }
                }
        );
    }

    private static ResultSet mockResultSet(List<Map<String, Object>> rows) {
        AtomicInteger index = new AtomicInteger(-1);

        return (ResultSet) Proxy.newProxyInstance(
                ResultSet.class.getClassLoader(),
                new Class<?>[]{ResultSet.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "next" -> {
                            return index.incrementAndGet() < rows.size();
                        }
                        case "getString" -> {
                            return (String) rows.get(index.get()).get((String) args[0]);
                        }
                        case "getLong" -> {
                            Object value = rows.get(index.get()).get((String) args[0]);
                            return value == null ? 0L : ((Number) value).longValue();
                        }
                        case "close" -> {
                            return null;
                        }
                        default -> throw new UnsupportedOperationException(method.getName());
                    }
                }
        );
    }
}
