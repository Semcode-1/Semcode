package com.napier.sem;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AppIT {

    private Connection connect() throws Exception {
        return DriverManager.getConnection(
                System.getenv("DB_URL"),
                System.getenv("DB_USER"),
                System.getenv("DB_PASSWORD")
        );
    }

    @Test
    void worldDatabaseContainsCities() throws Exception {
        String url = System.getenv("DB_URL");
        String username = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        assertNotNull(url, "DB_URL must be configured");
        assertNotNull(username, "DB_USER must be configured");
        assertNotNull(password, "DB_PASSWORD must be configured");

        try (Connection connection = DriverManager.getConnection(url, username, password);
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery("SELECT COUNT(*) FROM world.city")) {

            assertTrue(results.next());
            int cityCount = results.getInt(1);
            assertTrue(cityCount > 0, "World database should contain cities");
        }
    }

    @Test
    void countryReportReturnsCorrectPopulationOrderAndCapital() throws Exception {
        try (Connection connection = connect()) {
            var repository = new CountryRepository(connection);
            var countries = repository.mostPopulous(5);
            assertEquals(List.of("CHN", "IND", "USA", "IDN", "BRA"),
                    countries.stream().map(Country::code).toList());
            assertEquals(1_277_558_000L, countries.get(0).population());
            assertEquals("Peking", countries.get(0).capital());
            assertEquals(1, repository.mostPopulous(1).size());

            // Countries without capitals must survive the LEFT JOIN.
            var allCountries = repository.mostPopulous(1000);
            assertEquals(239, allCountries.size());
            assertTrue(allCountries.stream().anyMatch(country -> country.capital() == null));
        }
    }

    @Test
void report4RunsNonInteractivelyWithoutWaitingForInput() {
    var output = new java.io.ByteArrayOutputStream();
    var errors = new java.io.ByteArrayOutputStream();

    // Simulate GitHub Actions running without keyboard input.
    var noInput = new java.io.ByteArrayInputStream(new byte[0]);

    int exitCode = App.run(
            new String[]{"4", "", "5"},
            System.getenv(),
            noInput,
            new java.io.PrintStream(output),
            new java.io.PrintStream(errors)
    );

    // The application must complete successfully.
    assertEquals(0, exitCode, errors.toString());

    // Report 4 must execute and display its results.
    assertTrue(output.toString().contains("Top 5 countries by population:"));
    assertTrue(output.toString().contains("CHN | China"));

    // The interactive menu must never be displayed.
    assertFalse(output.toString().contains("Select a report"));
}

    @Test
    void applicationPrintsDatabaseReport() {
        var output = new java.io.ByteArrayOutputStream();
        var errors = new java.io.ByteArrayOutputStream();
        int exit = App.run(new String[]{"5"}, System.getenv(),
                new java.io.PrintStream(output), new java.io.PrintStream(errors));
        assertEquals(0, exit, errors.toString());
        assertTrue(output.toString().contains("CHN | China | Asia | Eastern Asia | 1277558000 | Peking"));
        assertEquals(8, output.toString().lines().count());

    }

    @Test
    void continentReportWithoutFilterUsesDefaultInsteadOfFailing() {
        var output = new java.io.ByteArrayOutputStream();
        var errors = new java.io.ByteArrayOutputStream();
        int exit = App.run(new String[]{"2", "", "5"}, System.getenv(),
                new java.io.PrintStream(output), new java.io.PrintStream(errors));
        assertEquals(0, exit, errors.toString());
        assertTrue(output.toString().contains("All countries in Europe by population:"));
        assertTrue(errors.toString().contains("using default continent"));
    }

    @Test
    void blankFilterAndLimitStillSelectTheRequestedReport() {
        var output = new java.io.ByteArrayOutputStream();
        var errors = new java.io.ByteArrayOutputStream();
        int exit = App.run(new String[]{"17", "", ""}, System.getenv(),
                new java.io.PrintStream(output), new java.io.PrintStream(errors));
        assertEquals(0, exit, errors.toString());
        assertTrue(output.toString().contains("All capital cities in the world by population:"));
    }

    @Test
    void databaseAuthenticationFailureIsNotReportedAsSuccess() {
        var environment = new java.util.HashMap<>(System.getenv());
        environment.put("DB_PASSWORD", "deliberately-incorrect-integration-test-password");
        var output = new java.io.ByteArrayOutputStream();
        var errors = new java.io.ByteArrayOutputStream();
        assertEquals(1, App.run(new String[0], environment,
                new java.io.PrintStream(output), new java.io.PrintStream(errors)));
        assertEquals("", output.toString());
        assertTrue(errors.toString().contains("Database report failed"));
        assertFalse(errors.toString().contains(environment.get("DB_PASSWORD")));
    }

    @Test
    void continentReportReturnsOnlyAsianCountries() throws Exception {
        try (Connection connection = connect()) {
            var repository = new CountryRepository(connection);
            var countries = repository.mostPopulousByContinent("Asia", 5);

            assertEquals(5, countries.size());
            assertTrue(countries.stream().allMatch(country -> country.continent().equals("Asia")));
            assertEquals("CHN", countries.get(0).code());
            assertEquals(1_277_558_000L, countries.get(0).population());
        }
    }

    @Test
    void regionReportReturnsOnlyEasternAsianCountries() throws Exception {
        try (Connection connection = connect()) {
            var repository = new CountryRepository(connection);
            var countries = repository.mostPopulousByRegion("Eastern Asia", 5);

            assertEquals(5, countries.size());
            assertTrue(countries.stream().allMatch(country -> country.region().equals("Eastern Asia")));
            assertEquals("CHN", countries.get(0).code());
        }
    }

    @Test
    void cityReportFiltersByCountry() throws Exception {
        try (Connection connection = connect()) {
            var repository = new CityRepository(connection);
            var cities = repository.mostPopulousByCountry("GBR", 5);

            assertEquals(5, cities.size());
            assertTrue(cities.stream().allMatch(city -> city.countryCode().equals("GBR")));
            assertEquals("London", cities.get(0).name());
            assertEquals(7_285_000L, cities.get(0).population());
        }
    }

    @Test
    void cityReportFiltersByDistrict() throws Exception {
        try (Connection connection = connect()) {
            var repository = new CityRepository(connection);
            var cities = repository.mostPopulousByDistrict("England", 5);

            assertEquals(5, cities.size());
            assertTrue(cities.stream().allMatch(city -> city.district().equals("England")));
            assertEquals("London", cities.get(0).name());
        }
    }

    @Test
    void capitalCityReportsReturnOrderedCapitals() throws Exception {
        try (Connection connection = connect()) {
            var repository = new CapitalCityRepository(connection);

            var topWorld = repository.mostPopulous(3);
            assertEquals(3, topWorld.size());
            assertEquals("Seoul", topWorld.get(0).name());
            assertEquals(9_981_619L, topWorld.get(0).population());

            var europeCapitals = repository.allByContinent("Europe");
            assertFalse(europeCapitals.isEmpty());
            assertEquals("Moscow", europeCapitals.get(0).name());

            var caribbeanTop = repository.mostPopulousByRegion("Caribbean", 2);
            assertEquals(2, caribbeanTop.size());
            assertEquals("La Habana", caribbeanTop.get(0).name());
        }
    }

    @Test
    void populationBreakdownsAndTotalsReturnAccurateCounts() throws Exception {
        try (Connection connection = connect()) {
            var repository = new PopulationRepository(connection);

            // Reports 23–25: Urban vs. Non-Urban Breakdowns
            var continents = repository.breakdownByContinent();
            assertEquals(7, continents.size());
            assertEquals("Asia", continents.get(0).name());
            assertTrue(continents.get(0).totalPopulation() >= continents.get(0).cityPopulation());

            var regions = repository.breakdownByRegion();
            assertFalse(regions.isEmpty());

            var countries = repository.breakdownByCountry();
            assertEquals(239, countries.size());

            // Reports 26–31: Accessible Population Figures
            assertEquals(6_078_749_450L, repository.worldPopulation());
            assertEquals(3_705_025_700L, repository.continentPopulation("Asia").orElseThrow());
            assertEquals(38_140_000L, repository.regionPopulation("Caribbean").orElseThrow());
            assertEquals(1_277_558_000L, repository.countryPopulation("China").orElseThrow());
            assertEquals(19_978_543L, repository.districtPopulation("England").orElseThrow());
            assertEquals(7_285_000L, repository.cityPopulation("London, GBR").orElseThrow());


        }
    }
    @Test
      void cityPopulationDistinguishesCitiesWithIdenticalNames() throws Exception {
      try (Connection connection = connect()) {
        var repository = new PopulationRepository(connection);

        // London, United Kingdom
        assertEquals(7_285_000L,
                repository.cityPopulation("London, GBR").orElseThrow());

        // London, Canada
        assertEquals(339_917L,
                repository.cityPopulation("London, CAN").orElseThrow());

        // A city name alone must not combine different cities.
        assertThrows(IllegalArgumentException.class,
                () -> repository.cityPopulation("London"));

        // A non-existent city should return an empty result.
        assertTrue(repository.cityPopulation("NonexistentCity123").isEmpty());
    }
}

    @Test
    void languageReportReturnsFiveMajorLanguagesOrderedDescending() throws Exception {
        try (Connection connection = connect()) {
            var repository = new LanguageRepository(connection);
            var languages = repository.majorLanguages();

            assertEquals(5, languages.size());
            assertEquals(List.of("Chinese", "Hindi", "Spanish", "English", "Arabic"),
                    languages.stream().map(LanguageReport::language).toList());
            assertTrue(languages.get(0).speakers() > languages.get(1).speakers());
            assertTrue(languages.get(0).worldPercentage() > 15.0);
        }
    }
}
