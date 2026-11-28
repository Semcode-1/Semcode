
package com.napier.sem;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PopulationReportTest {

    @Test
    void calculatesPopulationBreakdownCorrectly() {

        PopulationReport report = PopulationReport.create(
                "Europe",
                10_000_000L,
                6_000_000L
        );

        assertEquals("Europe", report.name());
        assertEquals(10_000_000L, report.totalPopulation());
        assertEquals(6_000_000L, report.cityPopulation());
        assertEquals(4_000_000L, report.nonCityPopulation());

        assertEquals(60.0, report.cityPercentage(), 0.001);
        assertEquals(40.0, report.nonCityPercentage(), 0.001);
    }

    @Test
    void handlesZeroPopulation() {

        PopulationReport report = PopulationReport.create(
                "Empty Region", 0L, 0L
        );

        assertEquals(0L, report.nonCityPopulation());
        assertEquals(0.0, report.cityPercentage());
        assertEquals(0.0, report.nonCityPercentage());
    }

    @Test
    void rejectsNullName() {

        assertThrows(IllegalArgumentException.class,
                () -> PopulationReport.create(
                        null, 1000L, 500L
                ));
    }

    @Test
    void rejectsEmptyName() {

        assertThrows(IllegalArgumentException.class,
                () -> PopulationReport.create(
                        "", 1000L, 500L
                ));
    }

    @Test
    void rejectsNegativePopulation() {

        assertThrows(IllegalArgumentException.class,
                () -> PopulationReport.create(
                        "Europe", -1000L, 500L
                ));
    }

    @Test
    void rejectsCityPopulationExceedingTotal() {

        assertThrows(IllegalArgumentException.class,
                () -> PopulationReport.create(
                        "Europe", 1000L, 1500L
                ));
    }

    @Test
    void handlesPopulationBeyondIntegerRange() {

        PopulationReport report = PopulationReport.create(
                "Large Population",
                5_000_000_000L,
                3_000_000_000L
        );

        assertEquals(2_000_000_000L,
                report.nonCityPopulation());

        assertEquals(60.0,
                report.cityPercentage(), 0.001);
    }
}
