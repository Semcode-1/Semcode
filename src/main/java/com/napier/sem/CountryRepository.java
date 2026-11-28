
package com.napier.sem;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Executes country reports against the World database. */
public class CountryRepository {

    private final Connection connection;

    public CountryRepository(Connection connection) {
        this.connection = connection;
    }

    public List<Country> mostPopulous(int limit) throws SQLException {

        // Reject zero or negative report limits.
        ReportParameters.validateLimit(limit);

        // LEFT JOIN keeps countries without a capital.
        String sql = """
                SELECT c.Code, c.Name, c.Continent, c.Region, c.Population,
                       capital.Name AS CapitalName
                FROM country c
                LEFT JOIN city capital ON capital.ID = c.Capital
                ORDER BY c.Population DESC, c.Code ASC
                LIMIT ?
                """;

        List<Country> countries = new ArrayList<>();

        try (var statement = connection.prepareStatement(sql)) {

            ReportParameters.limit(statement, 1, limit);

            try (var results = statement.executeQuery()) {

                while (results.next()) {
                    countries.add(new Country(
                            results.getString("Code"),
                            results.getString("Name"),
                            results.getString("Continent"),
                            results.getString("Region"),
                            results.getLong("Population"),
                            results.getString("CapitalName")
                    ));
                }
            }
        }

        return countries;
    }

    /** Returns the N most populous countries in a continent. */
    public List<Country> mostPopulousByContinent(
            String continent, int limit) throws SQLException {

        String sql = """
                SELECT c.Code, c.Name, c.Continent, c.Region, c.Population,
                       capital.Name AS CapitalName
                FROM country c
                LEFT JOIN city capital ON capital.ID = c.Capital
                WHERE c.Continent = ?
                ORDER BY c.Population DESC, c.Code ASC
                LIMIT ?
                """;

        List<Country> countries = new ArrayList<>();

        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.continent(statement, 1, continent);
            ReportParameters.limit(statement, 2, limit);

            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    countries.add(new Country(
                            results.getString("Code"),
                            results.getString("Name"),
                            results.getString("Continent"),
                            results.getString("Region"),
                            results.getLong("Population"),
                            results.getString("CapitalName")
                    ));
                }
            }
        }

        return countries;
    }

    /** Returns the N most populous countries in a region. */
    public List<Country> mostPopulousByRegion(
            String region, int limit) throws SQLException {

        String sql = """
                SELECT c.Code, c.Name, c.Continent, c.Region, c.Population,
                       capital.Name AS CapitalName
                FROM country c
                LEFT JOIN city capital ON capital.ID = c.Capital
                WHERE c.Region = ?
                ORDER BY c.Population DESC, c.Code ASC
                LIMIT ?
                """;

        List<Country> countries = new ArrayList<>();

        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.region(statement, 1, region);
            ReportParameters.limit(statement, 2, limit);

            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    countries.add(new Country(
                            results.getString("Code"),
                            results.getString("Name"),
                            results.getString("Continent"),
                            results.getString("Region"),
                            results.getLong("Population"),
                            results.getString("CapitalName")
                    ));
                }
            }
        }

        return countries;
    }




}
