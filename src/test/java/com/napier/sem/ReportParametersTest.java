
package com.napier.sem;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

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

    @Test
    void trimsAndBindsValidGeographicParameters() throws SQLException {
        Map<Integer, Object> bound = new HashMap<>();
        PreparedStatement statement = recordingStatement(bound);

        ReportParameters.continent(statement, 1, "  Asia  ");
        ReportParameters.region(statement, 2, " Caribbean ");
        ReportParameters.country(statement, 3, " Dominica ");
        ReportParameters.district(statement, 4, " England ");
        ReportParameters.city(statement, 5, " Roseau ");
        ReportParameters.limit(statement, 6, 15);

        assertEquals("Asia", bound.get(1));
        assertEquals("Caribbean", bound.get(2));
        assertEquals("Dominica", bound.get(3));
        assertEquals("England", bound.get(4));
        assertEquals("Roseau", bound.get(5));
        assertEquals(15, bound.get(6));
    }

    @Test
    void rejectsNullOrBlankGeographicParameters() {
        PreparedStatement statement = recordingStatement(new HashMap<>());

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ReportParameters.continent(statement, 1, null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ReportParameters.continent(statement, 1, "   ")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ReportParameters.region(statement, 1, null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ReportParameters.region(statement, 1, "")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ReportParameters.country(statement, 1, null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ReportParameters.country(statement, 1, " \t ")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ReportParameters.district(statement, 1, null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ReportParameters.district(statement, 1, "")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ReportParameters.city(statement, 1, null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ReportParameters.city(statement, 1, "  "))
        );
    }

    private static PreparedStatement recordingStatement(Map<Integer, Object> bound) {
        return (PreparedStatement) Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(),
                new Class<?>[]{PreparedStatement.class},
                (proxy, method, args) -> {
                    if (("setString".equals(method.getName()) || "setInt".equals(method.getName()))
                            && args != null && args.length == 2) {
                        bound.put((Integer) args[0], args[1]);
                        return null;
                    }
                    throw new UnsupportedOperationException(method.getName());
                }
        );
    }
}
