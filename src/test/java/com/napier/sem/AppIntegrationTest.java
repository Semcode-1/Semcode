package com.napier.sem;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.DriverManager;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/** Exercises Kirtley's report selection through the application against live MySQL. */
class AppIntegrationTest {

    @ParameterizedTest(name = "Report {0}: {1}")
    @CsvSource(value = {
            "1;;All countries in the world;239", "2;Africa;All countries in Africa;58",
            "3;Eastern Africa;All countries in Eastern Africa;20", "4;;Top 5 countries;5",
            "5;Africa;Top 5 countries in Africa;5", "6;Eastern Africa;Top 5 countries in Eastern Africa;5",
            "7;;All cities in the world;4079", "8;Africa;All cities in Africa;366",
            "9;Eastern Africa;All cities in Eastern Africa;72", "10;Nigeria;All cities in Nigeria;64",
            "11;Lagos;All cities in district Lagos;6", "12;;Top 5 cities in the world;5",
            "13;Africa;Top 5 cities in Africa;5", "14;Eastern Africa;Top 5 cities in Eastern Africa;5",
            "15;Nigeria;Top 5 cities in Nigeria;5", "16;Lagos;Top 5 cities in district Lagos;5",
            "17;;All capital cities in the world;232", "18;Africa;All capital cities in Africa;57",
            "19;Eastern Africa;All capital cities in Eastern Africa;19", "20;;Top 5 capital cities in the world;5",
            "21;Africa;Top 5 capital cities in Africa;5", "22;Eastern Africa;Top 5 capital cities in Eastern Africa;5",
            "23;;Population breakdown by Continent;7", "24;;Population breakdown by Region;25",
            "25;;Population breakdown by Country;239", "26;;World Population: 6078749450;-1",
            "27;Africa;Population of Continent (Africa): 784475000;-1",
            "28;Eastern Africa;Population of Region (Eastern Africa):; -1",
            "29;Nigeria;Population of Country (Nigeria): 111506000;-1",
            "30;Lagos;Population of District (Lagos):; -1",
            "31;Abuja;Population of City (Abuja): 350100;-1",
            "32;;Major Languages Report:;5"
    }, delimiter = ';')
    void directSelectionExecutesEveryReport(int report, String filter, String heading, int rows) {
        var output = new ByteArrayOutputStream();
        var errors = new ByteArrayOutputStream();
        int exit = App.run(new String[]{Integer.toString(report), filter == null ? "" : filter, "5"},
                System.getenv(), new ByteArrayInputStream(new byte[0]), new PrintStream(output), new PrintStream(errors));
        String text = output.toString(StandardCharsets.UTF_8);
        assertEquals(0, exit, errors.toString());
        assertTrue(text.contains(heading), text);
        assertFalse(text.contains("Enter report number"), "An unattended run must execute the requested report.");
        if (rows >= 0) {
            assertEquals(rows + 1, text.lines().filter(line -> line.contains(" | ")).count());
        }
    }

    @Test
    void languageMenuPrintsExactValuesAndReturnsToTheMenu() throws Exception {
        var output = new ByteArrayOutputStream();
        var errors = new ByteArrayOutputStream();
        int exit = App.run(new String[0], System.getenv(), input("32\n0\n"),
                new PrintStream(output), new PrintStream(errors));
        String text = output.toString(StandardCharsets.UTF_8);
        assertEquals(0, exit, errors.toString());
        assertTrue(text.contains("Language | Speakers | % of World Population"));
        try (var connection = DriverManager.getConnection(System.getenv("DB_URL"),
                System.getenv("DB_USER"), System.getenv("DB_PASSWORD"))) {
            for (LanguageReport report : new LanguageRepository(connection).majorLanguages()) {
                assertTrue(text.contains(String.format(Locale.getDefault(), "%s | %d | %.2f%%",
                        report.language(), report.speakers(), report.worldPercentage())), text);
            }
        }
        assertTrue(text.contains("Exiting World Reporting System."));
        assertTrue(errors.toString().contains("Database connection closed successfully"));
    }

    @Test
    void menuRecoversFromInvalidSelectionsAndInputs() {
        var output = new ByteArrayOutputStream();
        var errors = new ByteArrayOutputStream();
        String choices = "abc\n-1\n33\n5\n\n5\nAfrica\nzero\n5\nAfrica\n0\n5\nAfrica\n2\n0\n";
        assertEquals(0, App.run(new String[0], System.getenv(), input(choices),
                new PrintStream(output), new PrintStream(errors)), errors.toString());
        String text = output.toString();
        assertTrue(text.contains("Invalid selection."));
        assertTrue(text.contains("Input error: Input cannot be blank"));
        assertTrue(text.contains("Input error: Value must be a positive integer"));
        assertTrue(text.contains("NGA | Nigeria | Africa"));
        assertTrue(text.contains("EGY | Egypt | Africa"));
        assertFalse(text.contains("ETH | Ethiopia | Africa"));
    }

    @Test
    void endOfInputDuringAPromptDoesNotHang() {
        var output = new ByteArrayOutputStream();
        assertEquals(0, App.run(new String[0], System.getenv(), input("5\n"),
                new PrintStream(output), System.err));
        assertTrue(output.toString().contains("Input error: Missing input"));
    }

    @Test
    void emptyCountryResultIsNotReportedAsSuccess() {
        var errors = new ByteArrayOutputStream();
        assertEquals(1, App.run(new String[]{"2", "No such continent", "5"}, System.getenv(),
                new PrintStream(new ByteArrayOutputStream()), new PrintStream(errors)));
        assertTrue(errors.toString().contains("Database report failed"));
    }

    @Test
    void unknownPopulationLocationHasAnExplicitMessage() {
        var output = new ByteArrayOutputStream();
        assertEquals(0, App.run(new String[]{"29", "No such country", "5"}, System.getenv(),
                new PrintStream(output), System.err));
        assertTrue(output.toString().contains("No population record found"));
    }

    private ByteArrayInputStream input(String value) {
        return new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8));
    }
}
