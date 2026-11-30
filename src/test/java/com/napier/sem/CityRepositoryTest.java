package com.napier.sem;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the city reports (Reports 7-16).
 *
 * <p>No database is needed: the JDBC objects are replaced with small test doubles that
 * hand back prepared rows and record the SQL and the bound parameters, so each test can
 * check both the mapped result and the query that was sent.</p>
 */
class CityRepositoryTest {

    private static final String ORDERING = "ORDER BY ci.Population DESC, ci.ID ASC";

    // ==================== Normal results: all cities (Reports 7-11) ====================

    @Test
    void report7AllByPopulationMapsEveryColumnInQueryOrder() throws SQLException {
        var jdbc = new FakeJdbc(sampleRows());

        List<City> cities = new CityRepository(jdbc.connection()).allByPopulation();

        assertEquals(List.of(
                new City("Mumbai (Bombay)", "IND", "India", "Maharashtra", 10_500_000L),
                new City("London", "GBR", "United Kingdom", "England", 7_285_000L),
                new City("Belmopan", "BLZ", "Belize", "Cayo", 7_105L)
        ), cities);
        assertTrue(jdbc.parameters().isEmpty(), "Report 7 takes no parameters");
        assertOrderedWithoutLimit(jdbc.sql());
        assertFalse(jdbc.sql().contains("WHERE"), "Report 7 must not filter the cities");
    }

    @Test
    void report8AllByContinentBindsTheContinent() throws SQLException {
        var jdbc = new FakeJdbc(sampleRows());

        List<City> cities = new CityRepository(jdbc.connection()).allByContinent("Europe");

        assertEquals(3, cities.size());
        assertEquals("Mumbai (Bombay)", cities.get(0).name());
        assertEquals(Map.of(1, "Europe"), jdbc.parameters());
        assertTrue(jdbc.sql().contains("WHERE c.Continent = ?"));
        assertOrderedWithoutLimit(jdbc.sql());
    }

    @Test
    void report9AllByRegionBindsTheRegion() throws SQLException {
        var jdbc = new FakeJdbc(sampleRows());

        List<City> cities = new CityRepository(jdbc.connection()).allByRegion("Caribbean");

        assertEquals(3, cities.size());
        assertEquals(Map.of(1, "Caribbean"), jdbc.parameters());
        assertTrue(jdbc.sql().contains("WHERE c.Region = ?"));
        assertOrderedWithoutLimit(jdbc.sql());
    }

    @Test
    void report10AllByCountryBindsTheCountryAsBothCodeAndName() throws SQLException {
        var jdbc = new FakeJdbc(sampleRows());

        List<City> cities = new CityRepository(jdbc.connection()).allByCountry("United Kingdom");

        assertEquals(3, cities.size());
        assertEquals(Map.of(1, "United Kingdom", 2, "United Kingdom"), jdbc.parameters());
        assertTrue(jdbc.sql().contains("WHERE c.Code = ? OR c.Name = ?"));
        assertOrderedWithoutLimit(jdbc.sql());
    }

    @Test
    void report11AllByDistrictBindsTheDistrict() throws SQLException {
        var jdbc = new FakeJdbc(sampleRows());

        List<City> cities = new CityRepository(jdbc.connection()).allByDistrict("England");

        assertEquals(3, cities.size());
        assertEquals(Map.of(1, "England"), jdbc.parameters());
        assertTrue(jdbc.sql().contains("WHERE ci.District = ?"));
        assertOrderedWithoutLimit(jdbc.sql());
    }

    // ==================== Normal results: top N cities (Reports 12-16) ====================

    @Test
    void report12MostPopulousBindsTheLimit() throws SQLException {
        var jdbc = new FakeJdbc(sampleRows());

        List<City> cities = new CityRepository(jdbc.connection()).mostPopulous(3);

        assertEquals(3, cities.size());
        assertEquals(10_500_000L, cities.get(0).population());
        assertEquals(Map.of(1, 3), jdbc.parameters());
        assertOrderedWithLimit(jdbc.sql());
        assertFalse(jdbc.sql().contains("WHERE"), "Report 12 must not filter the cities");
    }

    @Test
    void report13MostPopulousByContinentBindsContinentThenLimit() throws SQLException {
        var jdbc = new FakeJdbc(sampleRows());

        List<City> cities = new CityRepository(jdbc.connection()).mostPopulousByContinent("Asia", 10);

        assertEquals(3, cities.size());
        assertEquals(Map.of(1, "Asia", 2, 10), jdbc.parameters());
        assertTrue(jdbc.sql().contains("WHERE c.Continent = ?"));
        assertOrderedWithLimit(jdbc.sql());
    }

    @Test
    void report14MostPopulousByRegionBindsRegionThenLimit() throws SQLException {
        var jdbc = new FakeJdbc(sampleRows());

        List<City> cities = new CityRepository(jdbc.connection()).mostPopulousByRegion("Eastern Asia", 7);

        assertEquals(3, cities.size());
        assertEquals(Map.of(1, "Eastern Asia", 2, 7), jdbc.parameters());
        assertTrue(jdbc.sql().contains("WHERE c.Region = ?"));
        assertOrderedWithLimit(jdbc.sql());
    }

    @Test
    void report15MostPopulousByCountryBindsCountryTwiceThenLimit() throws SQLException {
        var jdbc = new FakeJdbc(sampleRows());

        List<City> cities = new CityRepository(jdbc.connection()).mostPopulousByCountry("GBR", 5);

        assertEquals(3, cities.size());
        assertEquals(Map.of(1, "GBR", 2, "GBR", 3, 5), jdbc.parameters());
        assertTrue(jdbc.sql().contains("WHERE c.Code = ? OR c.Name = ?"));
        assertOrderedWithLimit(jdbc.sql());
    }

    @Test
    void report16MostPopulousByDistrictBindsDistrictThenLimit() throws SQLException {
        var jdbc = new FakeJdbc(sampleRows());

        List<City> cities = new CityRepository(jdbc.connection()).mostPopulousByDistrict("Scotland", 2);

        assertEquals(3, cities.size());
        assertEquals(Map.of(1, "Scotland", 2, 2), jdbc.parameters());
        assertTrue(jdbc.sql().contains("WHERE ci.District = ?"));
        assertOrderedWithLimit(jdbc.sql());
    }

    @Test
    void everyReportSelectsTheColumnsTheRequirementAsksFor() throws SQLException {
        for (ReportCall report : allReports()) {
            var jdbc = new FakeJdbc(sampleRows());

            report.run(new CityRepository(jdbc.connection()));

            String sql = jdbc.sql();
            assertAll(report.name(),
                    () -> assertTrue(sql.contains("ci.Name"), "city name"),
                    () -> assertTrue(sql.contains("c.Name AS CountryName"), "country name"),
                    () -> assertTrue(sql.contains("ci.District"), "district"),
                    () -> assertTrue(sql.contains("ci.Population"), "population"),
                    () -> assertTrue(sql.contains("JOIN country c ON ci.CountryCode = c.Code")),
                    () -> assertEquals(1, jdbc.statementsClosed(), "statement must be closed"),
                    () -> assertEquals(1, jdbc.resultSetsClosed(), "result set must be closed"));
        }
    }

    @Test
    void filterValuesAreTrimmedBeforeBinding() throws SQLException {
        var jdbc = new FakeJdbc(sampleRows());
        var repository = new CityRepository(jdbc.connection());

        repository.allByContinent("  Europe ");
        assertEquals(Map.of(1, "Europe"), jdbc.parameters());

        repository.mostPopulousByCountry("\tGBR ", 5);
        assertEquals(Map.of(1, "GBR", 2, "GBR", 3, 5), jdbc.parameters());
    }

    // ==================== Null values in the ResultSet ====================

    @Test
    void nullColumnsAreMappedToNullTextAndZeroPopulation() throws SQLException {
        Map<String, Object> row = new HashMap<>();
        row.put("Name", "Nowhere");
        row.put("CountryCode", null);
        row.put("CountryName", null);
        row.put("District", null);
        row.put("Population", null);

        for (ReportCall report : allReports()) {
            List<City> cities = report.run(new CityRepository(new FakeJdbc(List.of(row)).connection()));

            assertEquals(1, cities.size(), report.name());
            City city = cities.get(0);
            assertAll(report.name(),
                    () -> assertEquals("Nowhere", city.name()),
                    () -> assertNull(city.countryCode()),
                    () -> assertNull(city.country()),
                    () -> assertNull(city.district()),
                    () -> assertEquals(0L, city.population()));
        }
    }

    // ==================== Empty ResultSet ====================

    @Test
    void allTenReportsReturnAnEmptyListWhenNoCitiesAreFound() throws SQLException {
        for (ReportCall report : allReports()) {
            var jdbc = new FakeJdbc(List.of());

            List<City> cities = report.run(new CityRepository(jdbc.connection()));

            assertTrue(cities.isEmpty(), report.name() + " should return an empty list");
            assertEquals(1, jdbc.statementsClosed(), report.name() + " should close its statement");
        }
    }

    // ==================== Invalid N ====================

    @Test
    void rejectsZeroOrNegativeLimitsBeforeQueryingTheDatabase() {
        for (int limit : new int[]{0, -1, -50, Integer.MIN_VALUE}) {
            var jdbc = new FakeJdbc(sampleRows());
            var repository = new CityRepository(jdbc.connection());

            assertAll("N = " + limit,
                    () -> assertInvalidLimit(() -> repository.mostPopulous(limit)),
                    () -> assertInvalidLimit(() -> repository.mostPopulousByContinent("Asia", limit)),
                    () -> assertInvalidLimit(() -> repository.mostPopulousByRegion("Caribbean", limit)),
                    () -> assertInvalidLimit(() -> repository.mostPopulousByCountry("GBR", limit)),
                    () -> assertInvalidLimit(() -> repository.mostPopulousByDistrict("England", limit)));
            assertEquals(0, jdbc.statementsPrepared(), "no query may be prepared for N = " + limit);
        }
    }

    @Test
    void acceptsTheSmallestAndLargestValidLimits() throws SQLException {
        var jdbc = new FakeJdbc(sampleRows());
        var repository = new CityRepository(jdbc.connection());

        repository.mostPopulous(1);
        assertEquals(Map.of(1, 1), jdbc.parameters());

        repository.mostPopulous(Integer.MAX_VALUE);
        assertEquals(Map.of(1, Integer.MAX_VALUE), jdbc.parameters());
    }

    // ==================== Invalid area filters ====================

    @Test
    void rejectsNullEmptyOrBlankFiltersWithoutRunningAQuery() {
        for (String filter : new String[]{null, "", "   ", " \t\n"}) {
            var jdbc = new FakeJdbc(sampleRows());
            var repository = new CityRepository(jdbc.connection());

            assertAll("filter = " + (filter == null ? "null" : "\"" + filter + "\""),
                    () -> assertInvalidFilter("Continent", () -> repository.allByContinent(filter)),
                    () -> assertInvalidFilter("Region", () -> repository.allByRegion(filter)),
                    () -> assertInvalidFilter("Country", () -> repository.allByCountry(filter)),
                    () -> assertInvalidFilter("District", () -> repository.allByDistrict(filter)),
                    () -> assertInvalidFilter("Continent", () -> repository.mostPopulousByContinent(filter, 5)),
                    () -> assertInvalidFilter("Region", () -> repository.mostPopulousByRegion(filter, 5)),
                    () -> assertInvalidFilter("Country", () -> repository.mostPopulousByCountry(filter, 5)),
                    () -> assertInvalidFilter("District", () -> repository.mostPopulousByDistrict(filter, 5)));
            assertEquals(0, jdbc.queriesExecuted(), "no query may run for an invalid filter");
            assertEquals(jdbc.statementsPrepared(), jdbc.statementsClosed(),
                    "statements must be closed when validation fails");
        }
    }

    // ==================== Database failures ====================

    @Test
    void databaseErrorsAreNotSwallowedAndTheStatementIsStillClosed() {
        for (ReportCall report : allReports()) {
            var failure = new SQLException("connection lost", "08S01");
            var jdbc = new FakeJdbc(failure);

            SQLException thrown = assertThrows(SQLException.class,
                    () -> report.run(new CityRepository(jdbc.connection())), report.name());

            assertSame(failure, thrown, report.name());
            assertEquals(1, jdbc.statementsClosed(), report.name() + " should close its statement");
        }
    }

    // ==================== Helpers ====================

    private static void assertOrderedWithoutLimit(String sql) {
        assertTrue(sql.contains(ORDERING), "largest population first, ties by city ID");
        assertFalse(sql.contains("LIMIT"), "an 'all cities' report must not be limited");
    }

    private static void assertOrderedWithLimit(String sql) {
        assertTrue(sql.contains(ORDERING), "largest population first, ties by city ID");
        assertTrue(sql.stripTrailing().endsWith("LIMIT ?"), "a 'top N' report must be limited by a parameter");
    }

    private static void assertInvalidLimit(org.junit.jupiter.api.function.Executable call) {
        var thrown = assertThrows(IllegalArgumentException.class, call);
        assertEquals("N must be greater than zero", thrown.getMessage());
    }

    private static void assertInvalidFilter(String name, org.junit.jupiter.api.function.Executable call) {
        var thrown = assertThrows(IllegalArgumentException.class, call);
        assertEquals(name + " must not be empty", thrown.getMessage());
    }

    /** One of the ten city reports, called with valid arguments. */
    private interface ReportQuery {
        List<City> run(CityRepository repository) throws SQLException;
    }

    private record ReportCall(String name, ReportQuery query) {
        List<City> run(CityRepository repository) throws SQLException {
            return query.run(repository);
        }
    }

    private static List<ReportCall> allReports() {
        return List.of(
                new ReportCall("Report 7", CityRepository::allByPopulation),
                new ReportCall("Report 8", repository -> repository.allByContinent("Europe")),
                new ReportCall("Report 9", repository -> repository.allByRegion("Caribbean")),
                new ReportCall("Report 10", repository -> repository.allByCountry("GBR")),
                new ReportCall("Report 11", repository -> repository.allByDistrict("England")),
                new ReportCall("Report 12", repository -> repository.mostPopulous(5)),
                new ReportCall("Report 13", repository -> repository.mostPopulousByContinent("Europe", 5)),
                new ReportCall("Report 14", repository -> repository.mostPopulousByRegion("Caribbean", 5)),
                new ReportCall("Report 15", repository -> repository.mostPopulousByCountry("GBR", 5)),
                new ReportCall("Report 16", repository -> repository.mostPopulousByDistrict("England", 5))
        );
    }

    private static List<Map<String, Object>> sampleRows() {
        return List.of(
                row("Mumbai (Bombay)", "IND", "India", "Maharashtra", 10_500_000L),
                row("London", "GBR", "United Kingdom", "England", 7_285_000L),
                row("Belmopan", "BLZ", "Belize", "Cayo", 7_105L)
        );
    }

    private static Map<String, Object> row(
            String name, String countryCode, String country, String district, long population) {
        return Map.of(
                "Name", name,
                "CountryCode", countryCode,
                "CountryName", country,
                "District", district,
                "Population", population
        );
    }

    /**
     * Lightweight JDBC test doubles built with dynamic proxies. Records what the
     * repository asked for so tests can assert on it.
     */
    private static final class FakeJdbc {

        private final List<Map<String, Object>> rows;
        private final SQLException failure;
        private final List<String> statements = new ArrayList<>();
        private final Map<Integer, Object> parameters = new TreeMap<>();
        private int statementsClosed;
        private int resultSetsClosed;
        private int queriesExecuted;

        FakeJdbc(List<Map<String, Object>> rows) {
            this.rows = rows;
            this.failure = null;
        }

        /** Every query fails with the given exception. */
        FakeJdbc(SQLException failure) {
            this.rows = List.of();
            this.failure = failure;
        }

        /** SQL text of the most recently prepared statement. */
        String sql() {
            return statements.get(statements.size() - 1);
        }

        /** Parameters bound to the most recently prepared statement, by index. */
        Map<Integer, Object> parameters() {
            return parameters;
        }

        int statementsPrepared() {
            return statements.size();
        }

        int statementsClosed() {
            return statementsClosed;
        }

        int resultSetsClosed() {
            return resultSetsClosed;
        }

        int queriesExecuted() {
            return queriesExecuted;
        }

        Connection connection() {
            return (Connection) Proxy.newProxyInstance(
                    Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class},
                    (proxy, method, args) -> {
                        if ("prepareStatement".equals(method.getName())) {
                            statements.add((String) args[0]);
                            parameters.clear();
                            return preparedStatement();
                        }
                        throw new UnsupportedOperationException(method.getName());
                    }
            );
        }

        private PreparedStatement preparedStatement() {
            return (PreparedStatement) Proxy.newProxyInstance(
                    PreparedStatement.class.getClassLoader(),
                    new Class<?>[]{PreparedStatement.class},
                    (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "setString", "setInt" -> {
                                parameters.put((Integer) args[0], args[1]);
                                return null;
                            }
                            case "executeQuery" -> {
                                queriesExecuted++;
                                if (failure != null) {
                                    throw failure;
                                }
                                return resultSet();
                            }
                            case "close" -> {
                                statementsClosed++;
                                return null;
                            }
                            default -> throw new UnsupportedOperationException(method.getName());
                        }
                    }
            );
        }

        private ResultSet resultSet() {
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
                                // JDBC returns 0 for SQL NULL when read as a long.
                                Object value = rows.get(index.get()).get((String) args[0]);
                                return value == null ? 0L : ((Number) value).longValue();
                            }
                            case "close" -> {
                                resultSetsClosed++;
                                return null;
                            }
                            default -> throw new UnsupportedOperationException(method.getName());
                        }
                    }
            );
        }
    }
}
