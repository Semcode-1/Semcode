package com.napier.sem;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Executes capital city reports (Reports 17–22) against the World database. */
public class CapitalCityRepository {

    private final Connection connection;

    public CapitalCityRepository(Connection connection) {
        this.connection = connection;
    }

    /** Report 17: All capital cities in the world organised by largest population to smallest. */
    public List<CapitalCity> allByPopulation() throws SQLException {
        String sql = """
                SELECT ci.Name, c.Name AS CountryName, ci.Population
                FROM city ci
                JOIN country c ON ci.ID = c.Capital
                ORDER BY ci.Population DESC, ci.ID ASC
                """;
        List<CapitalCity> capitals = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql);
             var results = statement.executeQuery()) {
            while (results.next()) {
                capitals.add(mapRow(results));
            }
        }
        return capitals;
    }

    /** Report 18: All capital cities in a continent organised by largest population to smallest. */
    public List<CapitalCity> allByContinent(String continent) throws SQLException {
        String sql = """
                SELECT ci.Name, c.Name AS CountryName, ci.Population
                FROM city ci
                JOIN country c ON ci.ID = c.Capital
                WHERE c.Continent = ?
                ORDER BY ci.Population DESC, ci.ID ASC
                """;
        List<CapitalCity> capitals = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.continent(statement, 1, continent);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    capitals.add(mapRow(results));
                }
            }
        }
        return capitals;
    }

    /** Report 19: All capital cities in a region organised by largest population to smallest. */
    public List<CapitalCity> allByRegion(String region) throws SQLException {
        String sql = """
                SELECT ci.Name, c.Name AS CountryName, ci.Population
                FROM city ci
                JOIN country c ON ci.ID = c.Capital
                WHERE c.Region = ?
                ORDER BY ci.Population DESC, ci.ID ASC
                """;
        List<CapitalCity> capitals = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.region(statement, 1, region);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    capitals.add(mapRow(results));
                }
            }
        }
        return capitals;
    }

    /** Report 20: Top N populated capital cities in the world. */
    public List<CapitalCity> mostPopulous(int limit) throws SQLException {
        ReportParameters.validateLimit(limit);
        String sql = """
                SELECT ci.Name, c.Name AS CountryName, ci.Population
                FROM city ci
                JOIN country c ON ci.ID = c.Capital
                ORDER BY ci.Population DESC, ci.ID ASC
                LIMIT ?
                """;
        List<CapitalCity> capitals = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.limit(statement, 1, limit);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    capitals.add(mapRow(results));
                }
            }
        }
        return capitals;
    }

    /** Report 21: Top N populated capital cities in a continent. */
    public List<CapitalCity> mostPopulousByContinent(String continent, int limit) throws SQLException {
        ReportParameters.validateLimit(limit);
        String sql = """
                SELECT ci.Name, c.Name AS CountryName, ci.Population
                FROM city ci
                JOIN country c ON ci.ID = c.Capital
                WHERE c.Continent = ?
                ORDER BY ci.Population DESC, ci.ID ASC
                LIMIT ?
                """;
        List<CapitalCity> capitals = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.continent(statement, 1, continent);
            ReportParameters.limit(statement, 2, limit);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    capitals.add(mapRow(results));
                }
            }
        }
        return capitals;
    }

    /** Report 22: Top N populated capital cities in a region. */
    public List<CapitalCity> mostPopulousByRegion(String region, int limit) throws SQLException {
        ReportParameters.validateLimit(limit);
        String sql = """
                SELECT ci.Name, c.Name AS CountryName, ci.Population
                FROM city ci
                JOIN country c ON ci.ID = c.Capital
                WHERE c.Region = ?
                ORDER BY ci.Population DESC, ci.ID ASC
                LIMIT ?
                """;
        List<CapitalCity> capitals = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.region(statement, 1, region);
            ReportParameters.limit(statement, 2, limit);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    capitals.add(mapRow(results));
                }
            }
        }
        return capitals;
    }

    private CapitalCity mapRow(ResultSet results) throws SQLException {
        return new CapitalCity(
                results.getString("Name"),
                results.getString("CountryName"),
                results.getLong("Population")
        );
    }
}
