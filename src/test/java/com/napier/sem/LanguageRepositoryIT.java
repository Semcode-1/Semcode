package com.napier.sem;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Checks Report 32 against raw World data, independently of the report's SQL aggregation. */
class LanguageRepositoryIT {

    private Connection connect() throws Exception {
        return DriverManager.getConnection(
                System.getenv("DB_URL"), System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
    }

    @Test
    void allFiveSpeakerTotalsAndWorldPercentagesMatchTheDataset() throws Exception {
        try (Connection connection = connect()) {
            Map<String, Long> countries = new HashMap<>();
            long worldPopulation = 0;
            try (var statement = connection.createStatement();
                 var results = statement.executeQuery("SELECT Code, Population FROM country")) {
                while (results.next()) {
                    long population = results.getLong("Population");
                    countries.put(results.getString("Code"), population);
                    worldPopulation += population;
                }
            }
            assertTrue(worldPopulation > Integer.MAX_VALUE);

            Map<String, BigDecimal> expected = new HashMap<>();
            for (String language : List.of("Chinese", "English", "Hindi", "Spanish", "Arabic")) {
                expected.put(language, BigDecimal.ZERO);
            }
            try (var statement = connection.createStatement();
                 var results = statement.executeQuery("SELECT CountryCode, Language, Percentage FROM countrylanguage")) {
                while (results.next()) {
                    String language = results.getString("Language");
                    if (expected.containsKey(language)) {
                        BigDecimal speakers = BigDecimal.valueOf(countries.get(results.getString("CountryCode")))
                                .multiply(results.getBigDecimal("Percentage")).movePointLeft(2);
                        expected.merge(language, speakers, BigDecimal::add);
                    }
                }
            }

            var reports = new LanguageRepository(connection).majorLanguages();
            assertEquals(5, reports.size());
            assertEquals(List.of("Chinese", "Hindi", "Spanish", "English", "Arabic"),
                    reports.stream().map(LanguageReport::language).toList());
            for (LanguageReport report : reports) {
                BigDecimal speakers = expected.get(report.language());
                assertEquals(speakers.setScale(0, RoundingMode.HALF_UP).longValueExact(), report.speakers());
                double percentage = speakers.multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(worldPopulation), 10, RoundingMode.HALF_UP).doubleValue();
                assertEquals(percentage, report.worldPercentage(), 0.000001, report.language());
            }
        }
    }

    @Test
    void roundsAfterSummingAndKeepsLargeTotalsWithoutFilteringOfficialLanguages() throws Exception {
        // Connection-local temporary tables leave the imported World database untouched.
        try (Connection connection = connect(); var statement = connection.createStatement()) {
            statement.execute("CREATE TEMPORARY TABLE countrylanguage (CountryCode CHAR(3), Language VARCHAR(30), Percentage DECIMAL(5,2), IsOfficial CHAR(1))");
            statement.execute("INSERT INTO countrylanguage SELECT Code, 'English', 50, 'F' FROM country");
            statement.execute("INSERT INTO countrylanguage SELECT Code, 'Chinese', 50, 'T' FROM country");
            statement.execute("INSERT INTO countrylanguage SELECT Code, 'French', 100, 'T' FROM country");

            var reports = new LanguageRepository(connection).majorLanguages();
            assertEquals(List.of("Chinese", "English"), reports.stream().map(LanguageReport::language).toList());
            for (LanguageReport report : reports) {
                assertEquals(3_039_374_725L, report.speakers());
                assertEquals(50.0, report.worldPercentage(), 0.000001);
            }
        }
    }

    @Test
    void returnsNoRowsWhenNoneOfTheRequestedLanguagesExist() throws Exception {
        try (Connection connection = connect(); var statement = connection.createStatement()) {
            statement.execute("CREATE TEMPORARY TABLE countrylanguage (CountryCode CHAR(3), Language VARCHAR(30), Percentage DECIMAL(5,2))");
            assertTrue(new LanguageRepository(connection).majorLanguages().isEmpty());
        }
    }
}
