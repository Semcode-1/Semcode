package com.napier.sem;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Executes country reports (Reports 1–6) against the World database. */
public class CountryRepository {

    private final Connection connection;

    public CountryRepository(Connection connection) {
        this.connection = connection;
    }

    /** Report 1: All countries in the world organised by largest population to smallest. */
    public List<Country> allByPopulation() throws SQLException {
        String sql = """
                SELECT c.Code, c.Name, c.Continent, c.Region, c.Population,
                       capital.Name AS CapitalName
                FROM country c
                LEFT JOIN city capital ON capital.ID = c.Capital
                ORDER BY c.Population DESC, c.Code ASC
                """;

        List<Country> countries = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql);
             var results = statement.executeQuery()) {
            while (results.next()) {
                countries.add(mapRow(results));
            }
        }
        return countries;
    }

    /** Report 2: All countries in a continent organised by largest population to smallest. */
    public List<Country> allByContinent(String continent) throws SQLException {
        String sql = """
                SELECT c.Code, c.Name, c.Continent, c.Region, c.Population,
                       capital.Name AS CapitalName
                FROM country c
                LEFT JOIN city capital ON capital.ID = c.Capital
                WHERE c.Continent = ?
                ORDER BY c.Population DESC, c.Code ASC
                """;

        List<Country> countries = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.continent(statement, 1, continent);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    countries.add(mapRow(results));
                }
            }
        }
        return countries;
    }

    /** Report 3: All countries in a region organised by largest population to smallest. */
    public List<Country> allByRegion(String region) throws SQLException {
        String sql = """
                SELECT c.Code, c.Name, c.Continent, c.Region, c.Population,
                       capital.Name AS CapitalName
                FROM country c
                LEFT JOIN city capital ON capital.ID = c.Capital
                WHERE c.Region = ?
                ORDER BY c.Population DESC, c.Code ASC
                """;

        List<Country> countries = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.region(statement, 1, region);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    countries.add(mapRow(results));
                }
            }
        }
        return countries;
    }

    /** Report 4: Top N populated countries in the world. */
    public List<Country> mostPopulous(int limit) throws SQLException {
        ReportParameters.validateLimit(limit);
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
                    countries.add(mapRow(results));
                }
            }
        }
        return countries;
    }

    /** Report 5: Top N populated countries in a continent. */
    public List<Country> mostPopulousByContinent(String continent, int limit) throws SQLException {
        ReportParameters.validateLimit(limit);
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
                    countries.add(mapRow(results));
                }
            }
        }
        return countries;
    }

    /** Report 6: Top N populated countries in a region. */
    public List<Country> mostPopulousByRegion(String region, int limit) throws SQLException {
        ReportParameters.validateLimit(limit);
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
                    countries.add(mapRow(results));
                }
            }
        }
        return countries;
    }

    private Country mapRow(ResultSet results) throws SQLException {
        return new Country(
                results.getString("Code"),
                results.getString("Name"),
                results.getString("Continent"),
                results.getString("Region"),
                results.getLong("Population"),
                results.getString("CapitalName")
        );
    }
}
