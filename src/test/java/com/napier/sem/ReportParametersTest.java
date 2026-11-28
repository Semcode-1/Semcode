
package com.napier.sem;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReportParametersTest {

    @Test
    void acceptsPositiveLimits() {
        assertEquals(1, ReportParameters.validateLimit(1));
        assertEquals(5, ReportParameters.validateLimit(5));
        assertEquals(10, ReportParameters.validateLimit(10));
    }

    @Test
    void rejectsZeroLimit() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ReportParameters.validateLimit(0)
        );
    }

    @Test
    void rejectsNegativeLimits() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ReportParameters.validateLimit(-1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> ReportParameters.validateLimit(-5)
        );
    }
}
