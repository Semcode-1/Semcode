package com.napier.sem;

import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 Standardised validation and parameter binding
 for SQL reports

 What this class accomplishes?
 It establishes one consistent mechanism for validating continent, region, country, district, city and N parameters.
 */
public final class ReportParameters {

    private ReportParameters() {
    }

    public static int validateLimit(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException(
                    "N must be greater than zero"
            );
        }
        return n;
    }

    private static String validateText(
            String value, String name) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    name + " must not be empty"
            );
        }

        return value.trim();
    }

    public static void continent(
            PreparedStatement statement,
            int index,
            String value) throws SQLException {

        statement.setString(
                index, validateText(value, "Continent")
        );
    }

    public static void region(
            PreparedStatement statement,
            int index,
            String value) throws SQLException {

        statement.setString(
                index, validateText(value, "Region")
        );
    }

    public static void country(
            PreparedStatement statement,
            int index,
            String value) throws SQLException {

        statement.setString(
                index, validateText(value, "Country")
        );
    }

    public static void district(
            PreparedStatement statement,
            int index,
            String value) throws SQLException {

        statement.setString(
                index, validateText(value, "District")
        );
    }

    public static void city(
            PreparedStatement statement,
            int index,
            String value) throws SQLException {

        statement.setString(
                index, validateText(value, "City")
        );
    }

    public static void limit(
            PreparedStatement statement,
            int index,
            int n) throws SQLException {

        statement.setInt(index, validateLimit(n));
    }
}
