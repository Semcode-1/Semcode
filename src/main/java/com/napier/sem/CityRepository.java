
package com.napier.sem;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Executes city reports against the World database. */
public class CityRepository {

    private final Connection connection;

    public CityRepository(Connection connection) {
        this.connection = connection;
    }

    /** Returns the N most populous cities in a country. */
    public List<City> mostPopulousByCountry(
            String countryCode, int limit) throws SQLException {

        String sql = """
                SELECT ID, Name, CountryCode, District, Population
                FROM city
                WHERE CountryCode = ?
                ORDER BY Population DESC, ID ASC
                LIMIT ?
                """;

        List<City> cities = new ArrayList<>();

        try (var statement = connection.prepareStatement(sql)) {

            ReportParameters.country(statement, 1, countryCode);
            ReportParameters.limit(statement, 2, limit);

            try (var results = statement.executeQuery()) {

                while (results.next()) {
                    cities.add(new City(
                            results.getInt("ID"),
                            results.getString("Name"),
                            results.getString("CountryCode"),
                            results.getString("District"),
                            results.getLong("Population")
                    ));
                }
            }
        }

        return cities;
    }

    /** Returns the N most populous cities in a district. */
    public List<City> mostPopulousByDistrict(
            String district, int limit) throws SQLException {

        String sql = """
                SELECT ID, Name, CountryCode, District, Population
                FROM city
                WHERE District = ?
                ORDER BY Population DESC, ID ASC
                LIMIT ?
                """;

        List<City> cities = new ArrayList<>();

        try (var statement = connection.prepareStatement(sql)) {

            ReportParameters.district(statement, 1, district);
            ReportParameters.limit(statement, 2, limit);

            try (var results = statement.executeQuery()) {

                while (results.next()) {
                    cities.add(new City(
                            results.getInt("ID"),
                            results.getString("Name"),
                            results.getString("CountryCode"),
                            results.getString("District"),
                            results.getLong("Population")
                    ));
                }
            }
        }

        return cities;
    }
}
