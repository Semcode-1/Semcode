package com.napier.sem;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the city reports (Reports 7-16) against the real World database.
 *
 * <p>The expected figures were worked out independently from the raw {@code city} and
 * {@code country} tables of the world dataset (4,079 cities), not by running the
 * repository, so a wrong join, filter, ordering or limit shows up as a failure here.</p>
 */
class CityRepositoryIT {

    private static Connection connection;
    private static CityRepository repository;

    @BeforeAll
    static void connect() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        assertNotNull(url, "DB_URL must be configured");
        assertNotNull(user, "DB_USER must be configured");
        assertNotNull(password, "DB_PASSWORD must be configured");

        connection = DriverManager.getConnection(url, user, password);
        repository = new CityRepository(connection);
    }

    @AfterAll
    static void disconnect() throws SQLException {
        if (connection != null) {
            connection.close();
        }
    }

    // ==================== All cities (Reports 7-11) ====================

    @Test
    void report7ListsEveryCityInTheWorldLargestFirst() throws SQLException {
        List<City> cities = repository.allByPopulation();

        assertReport(cities, 4_079, 1_429_559_884L);
        assertEquals(new City("Mumbai (Bombay)", "IND", "India", "Maharashtra", 10_500_000L), cities.get(0));
        assertEquals(new City("Seoul", "KOR", "South Korea", "Seoul", 9_981_619L), cities.get(1));
        assertEquals(new City("São Paulo", "BRA", "Brazil", "São Paulo", 9_968_485L), cities.get(2));
        assertEquals(new City("Shanghai", "CHN", "China", "Shanghai", 9_696_300L), cities.get(3));
        assertEquals(new City("Jakarta", "IDN", "Indonesia", "Jakarta Raya", 9_604_900L), cities.get(4));
        assertEquals("Adamstown", cities.get(cities.size() - 1).name());
        assertEquals(42L, cities.get(cities.size() - 1).population());
    }

    @Test
    void report8ListsTheCitiesOfEachContinent() throws SQLException {
        assertContinent("Asia", 1_766, 697_604_103L, "Mumbai (Bombay)", 10_500_000L);
        assertContinent("Europe", 841, 241_942_813L, "Moscow", 8_389_200L);
        assertContinent("North America", 581, 168_250_381L, "Ciudad de México", 8_591_309L);
        assertContinent("South America", 470, 172_037_859L, "São Paulo", 9_968_485L);
        assertContinent("Africa", 366, 135_838_579L, "Cairo", 6_789_479L);
        assertContinent("Oceania", 55, 13_886_149L, "Sydney", 3_276_207L);
    }

    @Test
    void report8ContinentsTogetherCoverEveryCityExactlyOnce() throws SQLException {
        int count = 0;
        long population = 0;
        for (String continent : List.of(
                "Asia", "Europe", "North America", "South America", "Africa", "Oceania", "Antarctica")) {
            List<City> cities = repository.allByContinent(continent);
            count += cities.size();
            population += totalPopulation(cities);
        }

        assertEquals(4_079, count);
        assertEquals(1_429_559_884L, population);
    }

    @Test
    void report9ListsTheCitiesOfARegion() throws SQLException {
        List<City> caribbean = repository.allByRegion("Caribbean");

        assertReport(caribbean, 58, 11_067_550L);
        assertEquals(new City("La Habana", "CUB", "Cuba", "La Habana", 2_256_000L), caribbean.get(0));
        assertEquals(new City("Santo Domingo de Guzmán", "DOM", "Dominican Republic", "Distrito Nacional",
                1_609_966L), caribbean.get(1));
        assertEquals("Port-au-Prince", caribbean.get(2).name());
        assertEquals("The Valley", caribbean.get(57).name());
        assertEquals(595L, caribbean.get(57).population());

        List<City> easternAsia = repository.allByRegion("Eastern Asia");

        assertReport(easternAsia, 740, 317_476_534L);
        assertEquals("Seoul", easternAsia.get(0).name());
        assertEquals("Shanghai", easternAsia.get(1).name());
        assertEquals("Tokyo", easternAsia.get(2).name());
    }

    @Test
    void report10ListsTheCitiesOfACountryByNameOrCode() throws SQLException {
        List<City> byName = repository.allByCountry("United Kingdom");
        List<City> byCode = repository.allByCountry("GBR");

        assertReport(byName, 81, 22_436_673L);
        assertEquals(byName, byCode, "country name and country code must give the same report");
        assertTrue(byName.stream().allMatch(city -> city.countryCode().equals("GBR")
                && city.country().equals("United Kingdom")));
        assertEquals(List.of("London", "Birmingham", "Glasgow", "Liverpool", "Edinburgh"),
                names(byName.subList(0, 5)));
        assertEquals(7_285_000L, byName.get(0).population());

        assertEquals(List.of(
                new City("Belize City", "BLZ", "Belize", "Belize City", 55_810L),
                new City("Belmopan", "BLZ", "Belize", "Cayo", 7_105L)
        ), repository.allByCountry("Belize"));
    }

    @Test
    void report11ListsTheCitiesOfADistrict() throws SQLException {
        List<City> england = repository.allByDistrict("England");

        assertReport(england, 71, 19_978_543L);
        assertTrue(england.stream().allMatch(city -> city.district().equals("England")));
        assertEquals(List.of("London", "Birmingham", "Liverpool", "Sheffield", "Manchester"),
                names(england.subList(0, 5)));
        assertEquals("Grimsby", england.get(70).name());

        assertEquals(List.of(
                new City("Glasgow", "GBR", "United Kingdom", "Scotland", 619_680L),
                new City("Edinburgh", "GBR", "United Kingdom", "Scotland", 450_180L),
                new City("Aberdeen", "GBR", "United Kingdom", "Scotland", 213_070L),
                new City("Dundee", "GBR", "United Kingdom", "Scotland", 146_690L)
        ), repository.allByDistrict("Scotland"));
    }

    // ==================== Top N cities (Reports 12-16) ====================

    @Test
    void report12ReturnsTheTopNCitiesInTheWorld() throws SQLException {
        assertEquals(List.of("Mumbai (Bombay)", "Seoul", "São Paulo", "Shanghai", "Jakarta"),
                names(repository.mostPopulous(5)));
        assertEquals(List.of(new City("Mumbai (Bombay)", "IND", "India", "Maharashtra", 10_500_000L)),
                repository.mostPopulous(1));
    }

    @Test
    void report13ReturnsTheTopNCitiesInAContinent() throws SQLException {
        List<City> europe = repository.mostPopulousByContinent("Europe", 3);

        assertEquals(List.of(
                new City("Moscow", "RUS", "Russian Federation", "Moscow (City)", 8_389_200L),
                new City("London", "GBR", "United Kingdom", "England", 7_285_000L),
                new City("St Petersburg", "RUS", "Russian Federation", "Pietari", 4_694_000L)
        ), europe);
        assertEquals(List.of("Sydney", "Melbourne", "Brisbane"),
                names(repository.mostPopulousByContinent("Oceania", 3)));
    }

    @Test
    void report14ReturnsTheTopNCitiesInARegion() throws SQLException {
        assertEquals(List.of("La Habana", "Santo Domingo de Guzmán", "Port-au-Prince", "San Juan",
                "Santiago de Cuba"), names(repository.mostPopulousByRegion("Caribbean", 5)));
        assertEquals(433_180L, repository.mostPopulousByRegion("Caribbean", 5).get(4).population());
    }

    @Test
    void report15ReturnsTheTopNCitiesInACountry() throws SQLException {
        List<City> byCode = repository.mostPopulousByCountry("GBR", 5);

        assertEquals(List.of(
                new City("London", "GBR", "United Kingdom", "England", 7_285_000L),
                new City("Birmingham", "GBR", "United Kingdom", "England", 1_013_000L),
                new City("Glasgow", "GBR", "United Kingdom", "Scotland", 619_680L),
                new City("Liverpool", "GBR", "United Kingdom", "England", 461_000L),
                new City("Edinburgh", "GBR", "United Kingdom", "Scotland", 450_180L)
        ), byCode);
        assertEquals(byCode, repository.mostPopulousByCountry("United Kingdom", 5));
    }

    @Test
    void report16ReturnsTheTopNCitiesInADistrict() throws SQLException {
        assertEquals(List.of("London", "Birmingham", "Liverpool", "Sheffield", "Manchester"),
                names(repository.mostPopulousByDistrict("England", 5)));
        assertEquals(List.of("Glasgow", "Edinburgh"),
                names(repository.mostPopulousByDistrict("Scotland", 2)));
    }

    // ==================== Top N against the full report ====================

    @Test
    void everyTopNReportIsThePrefixOfItsFullReport() throws SQLException {
        List<City> world = repository.allByPopulation();
        List<City> europe = repository.allByContinent("Europe");
        List<City> caribbean = repository.allByRegion("Caribbean");
        List<City> unitedKingdom = repository.allByCountry("GBR");
        List<City> england = repository.allByDistrict("England");

        for (int n : new int[]{1, 10, 50}) {
            int limit = n;
            assertAll("N = " + limit,
                    () -> assertEquals(world.subList(0, limit), repository.mostPopulous(limit)),
                    () -> assertEquals(europe.subList(0, limit),
                            repository.mostPopulousByContinent("Europe", limit)),
                    () -> assertEquals(caribbean.subList(0, limit),
                            repository.mostPopulousByRegion("Caribbean", limit)),
                    () -> assertEquals(unitedKingdom.subList(0, limit),
                            repository.mostPopulousByCountry("GBR", limit)),
                    () -> assertEquals(england.subList(0, limit),
                            repository.mostPopulousByDistrict("England", limit)));
        }
    }

    @Test
    void aLimitLargerThanTheAreaReturnsEveryCityInIt() throws SQLException {
        assertAll(
                () -> assertEquals(4_079, repository.mostPopulous(10_000).size()),
                () -> assertEquals(55, repository.mostPopulousByContinent("Oceania", 10_000).size()),
                () -> assertEquals(58, repository.mostPopulousByRegion("Caribbean", 10_000).size()),
                () -> assertEquals(2, repository.mostPopulousByCountry("Belize", 10_000).size()),
                () -> assertEquals(4, repository.mostPopulousByDistrict("Scotland", 10_000).size()));
    }

    // ==================== Areas with no cities ====================

    @Test
    void unknownOrEmptyAreasGiveAnEmptyReport() {
        assertAll(
                () -> assertTrue(repository.allByContinent("Antarctica").isEmpty(), "no cities in Antarctica"),
                () -> assertTrue(repository.allByContinent("Atlantis").isEmpty()),
                () -> assertTrue(repository.allByRegion("Atlantis").isEmpty()),
                () -> assertTrue(repository.allByCountry("Atlantis").isEmpty()),
                () -> assertTrue(repository.allByDistrict("Atlantis").isEmpty()),
                () -> assertTrue(repository.mostPopulousByContinent("Antarctica", 5).isEmpty()),
                () -> assertTrue(repository.mostPopulousByRegion("Atlantis", 5).isEmpty()),
                () -> assertTrue(repository.mostPopulousByCountry("Atlantis", 5).isEmpty()),
                () -> assertTrue(repository.mostPopulousByDistrict("Atlantis", 5).isEmpty()));
    }

    // ==================== Helpers ====================

    private static void assertContinent(
            String continent, int expectedCount, long expectedPopulation,
            String largestCity, long largestPopulation) throws SQLException {
        List<City> cities = repository.allByContinent(continent);

        assertReport(cities, expectedCount, expectedPopulation);
        assertEquals(largestCity, cities.get(0).name(), "largest city in " + continent);
        assertEquals(largestPopulation, cities.get(0).population(), "largest city in " + continent);
    }

    /** Row count, combined population, complete rows and largest-to-smallest ordering. */
    private static void assertReport(List<City> cities, int expectedCount, long expectedPopulation) {
        assertEquals(expectedCount, cities.size(), "number of cities");
        assertEquals(expectedPopulation, totalPopulation(cities), "combined population");
        for (int i = 0; i < cities.size(); i++) {
            City city = cities.get(i);
            assertNotNull(city.name());
            assertNotNull(city.country());
            assertNotNull(city.district());
            if (i > 0) {
                assertTrue(cities.get(i - 1).population() >= city.population(),
                        city.name() + " is out of population order");
            }
        }
    }

    private static long totalPopulation(List<City> cities) {
        return cities.stream().mapToLong(City::population).sum();
    }

    private static List<String> names(List<City> cities) {
        List<String> names = new ArrayList<>();
        for (City city : cities) {
            names.add(city.name());
        }
        return names;
    }
}
