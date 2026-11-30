package com.napier.sem;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Executes city reports (Reports 7–16) against the World database. */
public class CityRepository {

    private final Connection connection;

    public CityRepository(Connection connection) {
        this.connection = connection;
    }

    /** Report 7: All cities in the world organised by largest population to smallest. */
    public List<City> allByPopulation() throws SQLException {
        String sql = """
                SELECT ci.Name, ci.CountryCode, c.Name AS CountryName, ci.District, ci.Population
                FROM city ci
                JOIN country c ON ci.CountryCode = c.Code
                ORDER BY ci.Population DESC, ci.ID ASC
                """;
        List<City> cities = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql);
             var results = statement.executeQuery()) {
            while (results.next()) {
                cities.add(mapRow(results));
            }
        }
        return cities;
    }

    /** Report 8: All cities in a continent organised by largest population to smallest. */
    public List<City> allByContinent(String continent) throws SQLException {
        String sql = """
                SELECT ci.Name, ci.CountryCode, c.Name AS CountryName, ci.District, ci.Population
                FROM city ci
                JOIN country c ON ci.CountryCode = c.Code
                WHERE c.Continent = ?
                ORDER BY ci.Population DESC, ci.ID ASC
                """;
        List<City> cities = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.continent(statement, 1, continent);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    cities.add(mapRow(results));
                }
            }
        }
        return cities;
    }

    /** Report 9: All cities in a region organised by largest population to smallest. */
    public List<City> allByRegion(String region) throws SQLException {
        String sql = """
                SELECT ci.Name, ci.CountryCode, c.Name AS CountryName, ci.District, ci.Population
                FROM city ci
                JOIN country c ON ci.CountryCode = c.Code
                WHERE c.Region = ?
                ORDER BY ci.Population DESC, ci.ID ASC
                """;
        List<City> cities = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.region(statement, 1, region);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    cities.add(mapRow(results));
                }
            }
        }
        return cities;
    }

    /** Report 10: All cities in a country (by Code or Name) organised by largest population to smallest. */
    public List<City> allByCountry(String country) throws SQLException {
        String sql = """
                SELECT ci.Name, ci.CountryCode, c.Name AS CountryName, ci.District, ci.Population
                FROM city ci
                JOIN country c ON ci.CountryCode = c.Code
                WHERE c.Code = ? OR c.Name = ?
                ORDER BY ci.Population DESC, ci.ID ASC
                """;
        List<City> cities = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.country(statement, 1, country);
            ReportParameters.country(statement, 2, country);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    cities.add(mapRow(results));
                }
            }
        }
        return cities;
    }

    /** Report 11: All cities in a district organised by largest population to smallest. */
    public List<City> allByDistrict(String district) throws SQLException {
        String sql = """
                SELECT ci.Name, ci.CountryCode, c.Name AS CountryName, ci.District, ci.Population
                FROM city ci
                JOIN country c ON ci.CountryCode = c.Code
                WHERE ci.District = ?
                ORDER BY ci.Population DESC, ci.ID ASC
                """;
        List<City> cities = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.district(statement, 1, district);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    cities.add(mapRow(results));
                }
            }
        }
        return cities;
    }

    /** Report 12: Top N populated cities in the world. */
    public List<City> mostPopulous(int limit) throws SQLException {
        ReportParameters.validateLimit(limit);
        String sql = """
                SELECT ci.Name, ci.CountryCode, c.Name AS CountryName, ci.District, ci.Population
                FROM city ci
                JOIN country c ON ci.CountryCode = c.Code
                ORDER BY ci.Population DESC, ci.ID ASC
                LIMIT ?
                """;
        List<City> cities = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.limit(statement, 1, limit);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    cities.add(mapRow(results));
                }
            }
        }
        return cities;
    }

    /** Report 13: Top N populated cities in a continent. */
    public List<City> mostPopulousByContinent(String continent, int limit) throws SQLException {
        ReportParameters.validateLimit(limit);
        String sql = """
                SELECT ci.Name, ci.CountryCode, c.Name AS CountryName, ci.District, ci.Population
                FROM city ci
                JOIN country c ON ci.CountryCode = c.Code
                WHERE c.Continent = ?
                ORDER BY ci.Population DESC, ci.ID ASC
                LIMIT ?
                """;
        List<City> cities = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.continent(statement, 1, continent);
            ReportParameters.limit(statement, 2, limit);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    cities.add(mapRow(results));
                }
            }
        }
        return cities;
    }

    /** Report 14: Top N populated cities in a region. */
    public List<City> mostPopulousByRegion(String region, int limit) throws SQLException {
        ReportParameters.validateLimit(limit);
        String sql = """
                SELECT ci.Name, ci.CountryCode, c.Name AS CountryName, ci.District, ci.Population
                FROM city ci
                JOIN country c ON ci.CountryCode = c.Code
                WHERE c.Region = ?
                ORDER BY ci.Population DESC, ci.ID ASC
                LIMIT ?
                """;
        List<City> cities = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.region(statement, 1, region);
            ReportParameters.limit(statement, 2, limit);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    cities.add(mapRow(results));
                }
            }
        }
        return cities;
    }

    /** Report 15: Top N populated cities in a country (by Code or Name). */
    public List<City> mostPopulousByCountry(String country, int limit) throws SQLException {
        ReportParameters.validateLimit(limit);
        String sql = """
                SELECT ci.Name, ci.CountryCode, c.Name AS CountryName, ci.District, ci.Population
                FROM city ci
                JOIN country c ON ci.CountryCode = c.Code
                WHERE c.Code = ? OR c.Name = ?
                ORDER BY ci.Population DESC, ci.ID ASC
                LIMIT ?
                """;
        List<City> cities = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.country(statement, 1, country);
            ReportParameters.country(statement, 2, country);
            ReportParameters.limit(statement, 3, limit);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    cities.add(mapRow(results));
                }
            }
        }
        return cities;
    }

    /** Report 16: Top N populated cities in a district. */
    public List<City> mostPopulousByDistrict(String district, int limit) throws SQLException {
        ReportParameters.validateLimit(limit);
        String sql = """
                SELECT ci.Name, ci.CountryCode, c.Name AS CountryName, ci.District, ci.Population
                FROM city ci
                JOIN country c ON ci.CountryCode = c.Code
                WHERE ci.District = ?
                ORDER BY ci.Population DESC, ci.ID ASC
                LIMIT ?
                """;
        List<City> cities = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            ReportParameters.district(statement, 1, district);
            ReportParameters.limit(statement, 2, limit);
            try (var results = statement.executeQuery()) {
                while (results.next()) {
                    cities.add(mapRow(results));
                }
            }
        }
        return cities;
    }

    private City mapRow(ResultSet results) throws SQLException {
        return new City(
                results.getString("Name"),
                results.getString("CountryCode"),
                results.getString("CountryName"),
                results.getString("District"),
                results.getLong("Population")
        );
    }
}