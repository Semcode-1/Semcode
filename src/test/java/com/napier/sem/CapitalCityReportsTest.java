package com.napier.sem;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.stream.Stream;

import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class CapitalCityReportsTest {

    @FunctionalInterface
    interface ReportCall {
        void run() throws SQLException;
    }

    // All six reports with normal database results.
    static Stream<Arguments> normalReports() {
        return Stream.of(
            Arguments.of("Report 17", "All Capital Cities Worldwide",
                (ReportCall) () -> CapitalCityReports.allWorld()),

            Arguments.of("Report 18", "Capital Cities in Asia",
                (ReportCall) () -> CapitalCityReports.byContinent("Asia")),

            Arguments.of("Report 19", "Capital Cities in Caribbean",
                (ReportCall) () -> CapitalCityReports.byRegion("Caribbean")),

            Arguments.of("Report 20", "Top 5 Capital Cities Worldwide",
                (ReportCall) () -> CapitalCityReports.topNWorld(5)),

            Arguments.of("Report 21", "Top 5 Capital Cities in Asia",
                (ReportCall) () -> CapitalCityReports.topNByContinent("Asia", 5)),

            Arguments.of("Report 22", "Top 5 Capital Cities in Caribbean",
                (ReportCall) () -> CapitalCityReports.topNByRegion("Caribbean", 5))
        );
    }

    // All six reports when executeQuery returns null.
    static Stream<Arguments> nullResultReports() {
        return normalReports();
    }

    // All six reports when the ResultSet contains no records.
    static Stream<Arguments> emptyResultReports() {
        return normalReports();
    }

    // Invalid N values for Reports 20, 21 and 22.
    static Stream<Arguments> invalidLimitReports() {
        return Stream.of(
            Arguments.of("Report 20 - zero",
                (ReportCall) () -> CapitalCityReports.topNWorld(0)),
            Arguments.of("Report 20 - negative",
                (ReportCall) () -> CapitalCityReports.topNWorld(-1)),

            Arguments.of("Report 21 - zero",
                (ReportCall) () -> CapitalCityReports.topNByContinent("Asia", 0)),
            Arguments.of("Report 21 - negative",
                (ReportCall) () -> CapitalCityReports.topNByContinent("Asia", -1)),

            Arguments.of("Report 22 - zero",
                (ReportCall) () -> CapitalCityReports.topNByRegion("Caribbean", 0)),
            Arguments.of("Report 22 - negative",
                (ReportCall) () -> CapitalCityReports.topNByRegion("Caribbean", -1))
        );
    }

    @ParameterizedTest(name = "{0} - normal results")
    @MethodSource("normalReports")
    void testNormalResults(
            String report,
            String expectedTitle,
            ReportCall call) throws Exception {

        String output = runWithMockDatabase(call, "NORMAL");

        assertTrue(output.contains(expectedTitle));
        assertTrue(output.contains("Example City"));
        assertTrue(output.contains("Example Country"));
        assertTrue(output.contains("100000"));
        assertTrue(output.contains("Total records: 1"));
    }

    @ParameterizedTest(name = "{0} - null ResultSet")
    @MethodSource("nullResultReports")
    void testNullResultSet(
            String report,
            String expectedTitle,
            ReportCall call) throws Exception {

        String output = runWithMockDatabase(call, "NULL");

        assertTrue(output.contains(expectedTitle));
        assertTrue(output.contains("No records available."));
    }

    @ParameterizedTest(name = "{0} - empty results")
    @MethodSource("emptyResultReports")
    void testEmptyResultSet(
            String report,
            String expectedTitle,
            ReportCall call) throws Exception {

        String output = runWithMockDatabase(call, "EMPTY");

        assertTrue(output.contains(expectedTitle));
        assertTrue(output.contains("No records available."));
    }

    @ParameterizedTest(name = "{0} - invalid N")
    @MethodSource("invalidLimitReports")
    void testInvalidLimits(
            String report,
            ReportCall call) {

        assertThrows(
            IllegalArgumentException.class,
            call::run
        );
    }

    private String runWithMockDatabase(
            ReportCall call, String resultType) throws Exception {

        Connection connection = mock(Connection.class);
        PreparedStatement statement = mock(PreparedStatement.class);
        ResultSet results = mock(ResultSet.class);

        when(connection.prepareStatement(anyString()))
                .thenReturn(statement);

        if ("NULL".equals(resultType)) {
            when(statement.executeQuery()).thenReturn(null);
        } else {
            when(statement.executeQuery()).thenReturn(results);

            if ("NORMAL".equals(resultType)) {
                when(results.next()).thenReturn(true, false);
                when(results.getString("Name"))
                        .thenReturn("Example City");
                when(results.getString("Country"))
                        .thenReturn("Example Country");
                when(results.getLong("Population"))
                        .thenReturn(100000L);
            } else {
                when(results.next()).thenReturn(false);
            }
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try (MockedStatic<DatabaseConnection> databaseMock =
                     mockStatic(DatabaseConnection.class)) {

            databaseMock.when(DatabaseConnection::getConnection)
                    .thenReturn(connection);

            try {
                System.setOut(new PrintStream(output, true,
                        StandardCharsets.UTF_8));

                call.run();

            } finally {
                System.setOut(originalOut);
            }
        }

        return output.toString(StandardCharsets.UTF_8);
    }
}
