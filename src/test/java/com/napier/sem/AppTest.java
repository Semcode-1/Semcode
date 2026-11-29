package com.napier.sem;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class AppTest {

    @Test
    void defaultsToFiveCountriesAndAcceptsCustomLimit() {
        assertEquals(5, App.parseLimit(new String[0]));
        assertEquals(10, App.parseLimit(new String[]{"10"}));
    }

    @Test
    void rejectsInvalidReportSizes() {
        for (String size : new String[]{"0", "-1", "abc", "2147483648"}) {
            assertThrows(IllegalArgumentException.class, () -> App.parseLimit(new String[]{size}));
        }
        assertThrows(IllegalArgumentException.class, () -> App.parseLimit(new String[]{"5", "extra"}));
    }

    @Test
    void missingDatabaseSettingsFailBeforeConnecting() {
        var errors = new ByteArrayOutputStream();
        int result = App.run(new String[0], Map.of(), System.out, new PrintStream(errors));
        assertEquals(1, result);
        assertTrue(errors.toString().contains("DB_URL must be configured"));
    }

    @Test
    void invalidArgumentsProduceFailureExitCode() {
        var errors = new ByteArrayOutputStream();
        int result = App.run(new String[]{"0"}, Map.of(), System.out, new PrintStream(errors));
        assertEquals(1, result);
        assertTrue(errors.toString().contains("positive integer"));
    }

    @Test
    void reportParametersRejectsNonPositiveLimit() {
        assertEquals(5, ReportParameters.validateLimit(5));
        assertThrows(IllegalArgumentException.class, () -> ReportParameters.validateLimit(0));
        assertThrows(IllegalArgumentException.class, () -> ReportParameters.validateLimit(-10));
    }

    @Test
    void recordsStoreExpectedFields() {
        var country = new Country("DMA", "Dominica", "North America", "Caribbean", 71000L, "Roseau");
        assertEquals("Roseau", country.capital());

        var city = new City("Roseau", "DMA", "Dominica", "St George", 16243L);
        assertEquals("DMA", city.countryCode());

        var capital = new CapitalCity("Roseau", "Dominica", 16243L);
        assertEquals(16243L, capital.population());

        var breakdown = new PopulationBreakdown("Caribbean", 1000L, 400L, 40.0, 600L, 60.0);
        assertEquals(40.0, breakdown.cityPercentage());

        var language = new LanguageReport("English", 347077867L, 5.71);
        assertEquals("English", language.language());
    }

    @Test
    void directSelectionRejectsInvalidReportNumbersAndLimits() {
        for (String[] args : new String[][]{
                {"33", "Africa", "5"}, {"abc", "Africa", "5"},
                {"5", "Africa", "-1"}, {"5", "Africa", "not a number"},
                {"5", "Africa", "5", "extra"}
        }) {
            var errors = new ByteArrayOutputStream();
            assertEquals(1, App.run(args, Map.of(), System.out, new PrintStream(errors)));
            assertTrue(errors.toString().contains("Configuration error:"));
        }
    }

    @Test
    void missingUserAndPasswordAreReportedWithoutLeakingOtherSettings() {
        for (var environment : java.util.List.of(
                Map.of("DB_URL", "private-url"),
                Map.of("DB_URL", "private-url", "DB_USER", "user"),
                Map.of("DB_URL", " "),
                Map.of("DB_URL", "private-url", "DB_USER", "user", "DB_PASSWORD", " ")
        )) {
            var errors = new ByteArrayOutputStream();
            assertEquals(1, App.run(new String[0], environment, System.out, new PrintStream(errors)));
            assertTrue(errors.toString().contains("must be configured"));
            assertFalse(errors.toString().contains("private-url"));
        }
    }
}
