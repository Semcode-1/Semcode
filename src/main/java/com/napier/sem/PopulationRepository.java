
package com.napier.sem;

import java.util.Optional;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.OptionalLong;

public class PopulationRepository {

    private final Connection connection;

    public PopulationRepository(Connection connection) {
        this.connection = connection;
    }

    // Report 26: World population
    public long worldPopulation() throws SQLException {

        String sql = """
                SELECT COALESCE(SUM(Population), 0) AS total
                FROM country
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {

            results.next();
            return results.getLong("total");
        }
    }

    // Report 27: Continent population
    public OptionalLong continentPopulation(
            String continent) throws SQLException {

        String sql = """
                SELECT SUM(Population) AS total
                FROM country
                WHERE Continent = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            ReportParameters.continent(statement, 1, continent);

            try (ResultSet results = statement.executeQuery()) {
                results.next();

                long total = results.getLong("total");

                return results.wasNull()
                        ? OptionalLong.empty()
                        : OptionalLong.of(total);
            }
        }
    }

    // Report 28: Region population
    public OptionalLong regionPopulation(
            String region) throws SQLException {

        String sql = """
                SELECT SUM(Population) AS total
                FROM country
                WHERE Region = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            ReportParameters.region(statement, 1, region);

            try (ResultSet results = statement.executeQuery()) {
                results.next();

                long total = results.getLong("total");

                return results.wasNull()
                        ? OptionalLong.empty()
                        : OptionalLong.of(total);
            }
        }
    }

    // Report 29: Country population
    public OptionalLong countryPopulation(
            String countryCode) throws SQLException {

        String sql = """
                SELECT Population
                FROM country
                WHERE Code = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            ReportParameters.country(statement, 1, countryCode);

            try (ResultSet results = statement.executeQuery()) {

                if (!results.next()) {
                    return OptionalLong.empty();
                }

                long population = results.getLong("Population");

                return results.wasNull()
                        ? OptionalLong.empty()
                        : OptionalLong.of(population);
            }
        }
    }

    // Report 30: District population
    public OptionalLong districtPopulation(
            String district) throws SQLException {

        String sql = """
                SELECT SUM(Population) AS total
                FROM city
                WHERE District = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            ReportParameters.district(statement, 1, district);

            try (ResultSet results = statement.executeQuery()) {
                results.next();

                long total = results.getLong("total");

                return results.wasNull()
                        ? OptionalLong.empty()
                        : OptionalLong.of(total);
            }
        }
    }

    // Report 31: City population
    public OptionalLong cityPopulation(
            int cityId) throws SQLException {

        if (cityId <= 0) {
            throw new IllegalArgumentException(
                    "City ID must be greater than zero");
        }

        String sql = """
                SELECT Population
                FROM city
                WHERE ID = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, cityId);

            try (ResultSet results = statement.executeQuery()) {

                if (!results.next()) {
                    return OptionalLong.empty();
                }

                long population = results.getLong("Population");

                return results.wasNull()
                        ? OptionalLong.empty()
                        : OptionalLong.of(population);
            }
        }
    }

    // Report 23: City vs non-city population by continent
    public Optional<PopulationReport> continentBreakdown(
            String continent) throws SQLException {

        String sql = """
                SELECT
                    c.Continent AS name,
                    SUM(COALESCE(c.Population, 0)) AS total_population,
                    SUM(COALESCE(ct.city_population, 0)) AS city_population
                FROM country c
                LEFT JOIN (
                    SELECT
                        CountryCode,
                        SUM(Population) AS city_population
                    FROM city
                    GROUP BY CountryCode
                ) ct ON c.Code = ct.CountryCode
                WHERE c.Continent = ?
                GROUP BY c.Continent
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            ReportParameters.continent(statement, 1, continent);

            try (ResultSet results = statement.executeQuery()) {

                if (!results.next()) {
                    return Optional.empty();
                }

                return Optional.of(PopulationReport.create(
                        results.getString("name"),
                        results.getLong("total_population"),
                        results.getLong("city_population")
                ));
            }
        }
    }


    // Report 24: City vs non-city population by region
    public Optional<PopulationReport> regionBreakdown(
            String region) throws SQLException {

        String sql = """
                SELECT
                    c.Region AS name,
                    SUM(COALESCE(c.Population, 0)) AS total_population,
                    SUM(COALESCE(ct.city_population, 0)) AS city_population
                FROM country c
                LEFT JOIN (
                    SELECT CountryCode,
                           SUM(Population) AS city_population
                    FROM city
                    GROUP BY CountryCode
                ) ct ON c.Code = ct.CountryCode
                WHERE c.Region = ?
                GROUP BY c.Region
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            ReportParameters.region(statement, 1, region);

            try (ResultSet results = statement.executeQuery()) {

                if (!results.next()) {
                    return Optional.empty();
                }

                return Optional.of(PopulationReport.create(
                        results.getString("name"),
                        results.getLong("total_population"),
                        results.getLong("city_population")
                ));
            }
        }
    }


    // Report 25: City vs non-city population by country
    public Optional<PopulationReport> countryBreakdown(
            String countryCode) throws SQLException {

        String sql = """
                SELECT
                    c.Name AS name,
                    COALESCE(c.Population, 0) AS total_population,
                    COALESCE(ct.city_population, 0) AS city_population
                FROM country c
                LEFT JOIN (
                    SELECT CountryCode,
                           SUM(Population) AS city_population
                    FROM city
                    GROUP BY CountryCode
                ) ct ON c.Code = ct.CountryCode
                WHERE c.Code = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            ReportParameters.country(statement, 1, countryCode);

            try (ResultSet results = statement.executeQuery()) {

                if (!results.next()) {
                    return Optional.empty();
                }

                return Optional.of(PopulationReport.create(
                        results.getString("name"),
                        results.getLong("total_population"),
                        results.getLong("city_population")
                ));
            }
        }
    }


}
