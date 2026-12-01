
package com.napier.sem;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataModelTest {

    @Test
    void testCountryModel() {
        Country country = new Country(
                "ATG",
                "Antigua and Barbuda",
                "North America",
                "Caribbean",
                100000L,
                "Saint John's"
        );

        assertEquals("ATG", country.code());
        assertEquals("Antigua and Barbuda", country.name());
        assertEquals(100000L, country.population());
        assertEquals("Saint John's", country.capital());
    }

    @Test
    void testCityModel() {
        City city = new City(
                "St John's",
                "ATG",
                "Antigua and Barbuda",
                "Saint John",
                22000L
        );

        assertEquals("St John's", city.name());
        assertEquals("ATG", city.countryCode());
        assertEquals("Antigua and Barbuda", city.country());
        assertEquals("Saint John", city.district());
        assertEquals(22000L, city.population());
    }

    @Test
    void testLanguageModel() {
        Language language = new Language(
                "ATG",
                "English",
                true,
                new BigDecimal("95.7")
        );

        assertEquals("English", language.getLanguage());
        assertTrue(language.isOfficial());
        assertEquals(
                0,
                new BigDecimal("95.7").compareTo(language.getPercentage())
        );
    }

    @Test
    void testPopulationReport() {
        PopulationReport report = PopulationReport.create(
                "Antigua and Barbuda",
                100000L,
                22000L
        );

        assertEquals("Antigua and Barbuda", report.name());
        assertEquals(100000L, report.totalPopulation());
        assertEquals(22000L, report.cityPopulation());
        assertEquals(78000L, report.nonCityPopulation());

        assertEquals(22.0, report.cityPercentage(), 0.001);
        assertEquals(78.0, report.nonCityPercentage(), 0.001);

        assertThrows(
                IllegalArgumentException.class,
                () -> PopulationReport.create(
                        "Invalid",
                        100000L,
                        150000L
                )
        );
    }

    @Test
    void testConsoleTablePrinter() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;

        try {
            System.setOut(new PrintStream(output));

            ConsoleTablePrinter.print(
                    List.of("Country", "Population"),
                    List.of(List.of("Antigua", "100000"))
            );
        } finally {
            System.setOut(original);
        }

        assertTrue(output.toString().contains("Country"));
        assertTrue(output.toString().contains("Antigua"));
        assertTrue(output.toString().contains("100000"));
    }
}
