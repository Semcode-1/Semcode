package com.napier.sem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;

/** Executes urban/non-urban breakdowns (Reports 23–25) and total population queries (Reports 26–31). */
public class PopulationRepository {

    private final Connection connection;

    public PopulationRepository(Connection connection) {
        this.connection = connection;
    }

    // ==================== Reports 23–25: Full Breakdown Lists (for ReportMenu) ====================

    /** Report 23: Population breakdown per continent. */
    public List<PopulationBreakdown> breakdownByContinent() throws SQLException {
        return queryBreakdownList("c.Continent");
    }

    /** Report 24: Population breakdown per region. */
    public List<PopulationBreakdown> breakdownByRegion() throws SQLException {
        return queryBreakdownList("c.Region");
    }

    /** Report 25: Population breakdown per country. */
    public List<PopulationBreakdown> breakdownByCountry() throws SQLException {
        return queryBreakdownList("c.Name");
    }

    private List<PopulationBreakdown> queryBreakdownList(String groupColumn) throws SQLException {
        String sql = """
                SELECT %s AS GroupName,
                       SUM(COALESCE(c.Population, 0)) AS TotalPopulation,
                       SUM(COALESCE(ct.city_population, 0)) AS CityPopulation
                FROM country c
                LEFT JOIN (
                    SELECT CountryCode, SUM(Population) AS city_population
                    FROM city
                    GROUP BY CountryCode
                ) ct ON c.Code = ct.CountryCode
                GROUP BY %s
                ORDER BY TotalPopulation DESC, GroupName ASC
                """.formatted(groupColumn, groupColumn);

        List<PopulationBreakdown> rows = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                long total = results.getLong("TotalPopulation");
                long cityPop = Math.min(total, results.getLong("CityPopulation"));
                rows.add(PopulationBreakdown.create(
                        results.getString("GroupName"),
                        total,
                        cityPop
                ));
            }
        }
        return rows;
    }

    // ==================== Reports 23–25: Single-Entity Breakdowns (for PopulationRepositoryIT) ====================

    public Optional<PopulationBreakdown> continentBreakdown(String continent) throws SQLException {
        String sql = """
                SELECT c.Continent AS name,
                       SUM(COALESCE(c.Population, 0)) AS total_population,
                       SUM(COALESCE(ct.city_population, 0)) AS city_population
                FROM country c
                LEFT JOIN (
                    SELECT CountryCode, SUM(Population) AS city_population
                    FROM city
                    GROUP BY CountryCode
                ) ct ON c.Code = ct.CountryCode
                WHERE c.Continent = ?
                GROUP BY c.Continent
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            ReportParameters.continent(statement, 1, continent);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return Optional.empty();
                }
                long total = results.getLong("total_population");
                long cityPop = Math.min(total, results.getLong("city_population"));
                return Optional.of(PopulationBreakdown.create(
                        results.getString("name"),
                        total,
                        cityPop
                ));
            }
        }
    }

    public Optional<PopulationBreakdown> regionBreakdown(String region) throws SQLException {
        String sql = """
                SELECT c.Region AS name,
                       SUM(COALESCE(c.Population, 0)) AS total_population,
                       SUM(COALESCE(ct.city_population, 0)) AS city_population
                FROM country c
                LEFT JOIN (
                    SELECT CountryCode, SUM(Population) AS city_population
                    FROM city
                    GROUP BY CountryCode
                ) ct ON c.Code = ct.CountryCode
                WHERE c.Region = ?
                GROUP BY c.Region
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            ReportParameters.region(statement, 1, region);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return Optional.empty();
                }
                long total = results.getLong("total_population");
                long cityPop = Math.min(total, results.getLong("city_population"));
                return Optional.of(PopulationBreakdown.create(
                        results.getString("name"),
                        total,
                        cityPop
                ));
            }
        }
    }

    public Optional<PopulationBreakdown> countryBreakdown(String countryCodeOrName) throws SQLException {
        String sql = """
                SELECT c.Name AS name,
                       COALESCE(c.Population, 0) AS total_population,
                       COALESCE(ct.city_population, 0) AS city_population
                FROM country c
                LEFT JOIN (
                    SELECT CountryCode, SUM(Population) AS city_population
                    FROM city
                    GROUP BY CountryCode
                ) ct ON c.Code = ct.CountryCode
                WHERE c.Code = ? OR c.Name = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            ReportParameters.country(statement, 1, countryCodeOrName);
            ReportParameters.country(statement, 2, countryCodeOrName);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return Optional.empty();
                }
                long total = results.getLong("total_population");
                long cityPop = Math.min(total, results.getLong("city_population"));
                return Optional.of(PopulationBreakdown.create(
                        results.getString("name"),
                        total,
                        cityPop
                ));
            }
        }
    }

    // ==================== Reports 26–31: Total Population Figures ====================

    /** Report 26: Total population of the world. */
    public long worldPopulation() throws SQLException {
        String sql = "SELECT COALESCE(SUM(Population), 0) AS total FROM country";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            results.next();
            return results.getLong("total");
        }
    }

    /** Report 27: Total population of a continent. */
    public OptionalLong continentPopulation(String continent) throws SQLException {
        String sql = "SELECT SUM(Population) AS total FROM country WHERE Continent = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            ReportParameters.continent(statement, 1, continent);
            try (ResultSet results = statement.executeQuery()) {
                results.next();
                long total = results.getLong("total");
                return results.wasNull() ? OptionalLong.empty() : OptionalLong.of(total);
            }
        }
    }

    /** Report 28: Total population of a region. */
    public OptionalLong regionPopulation(String region) throws SQLException {
        String sql = "SELECT SUM(Population) AS total FROM country WHERE Region = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            ReportParameters.region(statement, 1, region);
            try (ResultSet results = statement.executeQuery()) {
                results.next();
                long total = results.getLong("total");
                return results.wasNull() ? OptionalLong.empty() : OptionalLong.of(total);
            }
        }
    }

    /** Report 29: Total population of a country (by Code or Name). */
    public OptionalLong countryPopulation(String countryCodeOrName) throws SQLException {
        String sql = "SELECT SUM(Population) AS total FROM country WHERE Code = ? OR Name = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            ReportParameters.country(statement, 1, countryCodeOrName);
            ReportParameters.country(statement, 2, countryCodeOrName);
            try (ResultSet results = statement.executeQuery()) {
                results.next();
                long total = results.getLong("total");
                return results.wasNull() ? OptionalLong.empty() : OptionalLong.of(total);
            }
        }
    }

    /** Report 30: Total population of a district. */
    public OptionalLong districtPopulation(String district) throws SQLException {
        String sql = "SELECT SUM(Population) AS total FROM city WHERE District = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            ReportParameters.district(statement, 1, district);
            try (ResultSet results = statement.executeQuery()) {
                results.next();
                long total = results.getLong("total");
                return results.wasNull() ? OptionalLong.empty() : OptionalLong.of(total);
            }
        }
    }

    /** Report 31a: Total population of a city by ID (used by PopulationRepositoryIT). */
    public OptionalLong cityPopulation(int cityId) throws SQLException {
        if (cityId <= 0) {
            throw new IllegalArgumentException("City ID must be greater than zero");
        }
        String sql = "SELECT Population FROM city WHERE ID = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cityId);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return OptionalLong.empty();
                }
                long population = results.getLong("Population");
                return results.wasNull() ? OptionalLong.empty() : OptionalLong.of(population);
            }
        }
    }
    /** Report 31b: Total population of a city by Name (used by ReportMenu). */
    public OptionalLong cityPopulation(String cityInput) throws SQLException {
    if (cityInput == null || cityInput.isBlank()) {
        throw new IllegalArgumentException("City name must not be blank");
    }

    String[] parts = cityInput.split(",", -1);

    if (parts.length > 2) {
        throw new IllegalArgumentException(
                "Use CityName or CityName, CountryCode");
    }

    String cityName = parts[0].trim();

    if (cityName.isEmpty()) {
        throw new IllegalArgumentException("City name must not be blank");
    }

    String countryCode = parts.length == 2 ? parts[1].trim() : null;

    if (parts.length == 2 && countryCode.isEmpty()) {
        throw new IllegalArgumentException("Country code must not be blank");
    }

    String sql = countryCode == null
            ? "SELECT Population FROM city WHERE Name = ?"
            : "SELECT Population FROM city WHERE Name = ? AND CountryCode = ?";

    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setString(1, cityName);

        if (countryCode != null) {
            statement.setString(2, countryCode);
        }

        try (ResultSet results = statement.executeQuery()) {
            if (!results.next()) {
                return OptionalLong.empty();
            }

            long population = results.getLong("Population");

            if (results.wasNull()) {
                return OptionalLong.empty();
            }

            if (results.next()) {
                throw new IllegalArgumentException(
                        "Multiple cities match '" + cityInput
                        + "'. Specify a unique city ID.");
            }

            return OptionalLong.of(population);
        }
    }
}
}