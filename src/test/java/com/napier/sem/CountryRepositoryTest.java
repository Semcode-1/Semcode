package com.napier.sem;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class CountryRepositoryTest {

    // ==================== Normal & Null Capital Tests (Reports 1–6) ====================

    @Test
    void allByPopulationMapsRowsAndHandlesNullCapital() throws SQLException {
        List<Map<String, Object>> rows = List.of(
                Map.of("Code", "CHN", "Name", "China", "Continent", "Asia",
                        "Region", "Eastern Asia", "Population", 1_277_558_000L, "CapitalName", "Peking"),
                rowWithNullCapital("ATA", "Antarctica", "Antarctica", "Antarctica", 0L)
        );
        var repo = new CountryRepository(mockConnection(rows));

        List<Country> result = repo.allByPopulation();

        assertEquals(2, result.size());
        assertEquals("CHN", result.get(0).code());
        assertEquals("Peking", result.get(0).capital());
        assertEquals("ATA", result.get(1).code());
        assertNull(result.get(1).capital());
    }

    @Test
    void allByContinentMapsFilteredRows() throws SQLException {
        List<Map<String, Object>> rows = List.of(
                Map.of("Code", "DMA", "Name", "Dominica", "Continent", "North America",
                        "Region", "Caribbean", "Population", 71_000L, "CapitalName", "Roseau")
        );
        var repo = new CountryRepository(mockConnection(rows));

        List<Country> result = repo.allByContinent("North America");

        assertEquals(1, result.size());
        assertEquals("Dominica", result.get(0).name());
        assertEquals("Roseau", result.get(0).capital());
    }

    @Test
    void allByRegionMapsFilteredRows() throws SQLException {
        List<Map<String, Object>> rows = List.of(
                Map.of("Code", "DMA", "Name", "Dominica", "Continent", "North America",
                        "Region", "Caribbean", "Population", 71_000L, "CapitalName", "Roseau")
        );
        var repo = new CountryRepository(mockConnection(rows));

        List<Country> result = repo.allByRegion("Caribbean");

        assertEquals(1, result.size());
        assertEquals("Caribbean", result.get(0).region());
    }

    @Test
    void mostPopulousTopNMethodsReturnExpectedRows() throws SQLException {
        List<Map<String, Object>> rows = List.of(
                Map.of("Code", "CHN", "Name", "China", "Continent", "Asia",
                        "Region", "Eastern Asia", "Population", 1_277_558_000L, "CapitalName", "Peking")
        );
        var repo = new CountryRepository(mockConnection(rows));

        assertEquals(1, repo.mostPopulous(1).size());
        assertEquals(1, repo.mostPopulousByContinent("Asia", 1).size());
        assertEquals(1, repo.mostPopulousByRegion("Eastern Asia", 1).size());
    }

    // ==================== Empty ResultSet Tests ====================

    @Test
    void returnsEmptyListWhenQueryFindsNoCountries() throws SQLException {
        var repo = new CountryRepository(mockConnection(List.of()));

        assertAll(
                () -> assertTrue(repo.allByPopulation().isEmpty()),
                () -> assertTrue(repo.allByContinent("Unknown").isEmpty()),
                () -> assertTrue(repo.allByRegion("Unknown").isEmpty()),
                () -> assertTrue(repo.mostPopulous(5).isEmpty()),
                () -> assertTrue(repo.mostPopulousByContinent("Unknown", 5).isEmpty()),
                () -> assertTrue(repo.mostPopulousByRegion("Unknown", 5).isEmpty())
        );
    }

    // ==================== Invalid Input Validation Tests ====================

    @Test
    void rejectsZeroOrNegativeLimits() {
        var repo = new CountryRepository(mockConnection(List.of()));

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> repo.mostPopulous(0)),
                () -> assertThrows(IllegalArgumentException.class, () -> repo.mostPopulous(-3)),
                () -> assertThrows(IllegalArgumentException.class, () -> repo.mostPopulousByContinent("Asia", 0)),
                () -> assertThrows(IllegalArgumentException.class, () -> repo.mostPopulousByContinent("Asia", -1)),
                () -> assertThrows(IllegalArgumentException.class, () -> repo.mostPopulousByRegion("Caribbean", 0)),
                () -> assertThrows(IllegalArgumentException.class, () -> repo.mostPopulousByRegion("Caribbean", -5))
        );
    }

    @Test
    void rejectsNullOrBlankContinentAndRegion() {
        var repo = new CountryRepository(mockConnection(List.of()));

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> repo.allByContinent(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> repo.allByContinent("   ")),
                () -> assertThrows(IllegalArgumentException.class, () -> repo.mostPopulousByContinent(null, 5)),
                () -> assertThrows(IllegalArgumentException.class, () -> repo.mostPopulousByContinent("", 5)),
                () -> assertThrows(IllegalArgumentException.class, () -> repo.allByRegion(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> repo.allByRegion(" \t ")),
                () -> assertThrows(IllegalArgumentException.class, () -> repo.mostPopulousByRegion(null, 5)),
                () -> assertThrows(IllegalArgumentException.class, () -> repo.mostPopulousByRegion("", 5))
        );
    }

    // ==================== Lightweight JDBC Test Doubles ====================

    private static Map<String, Object> rowWithNullCapital(
            String code, String name, String continent, String region, long population) {
        var map = new java.util.HashMap<String, Object>();
        map.put("Code", code);
        map.put("Name", name);
        map.put("Continent", continent);
        map.put("Region", region);
        map.put("Population", population);
        map.put("CapitalName", null);
        return map;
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
                            Object val = rows.get(index.get()).get((String) args[0]);
                            return val == null ? 0L : ((Number) val).longValue();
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
