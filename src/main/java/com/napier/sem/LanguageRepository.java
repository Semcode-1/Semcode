package com.napier.sem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Executes major language speaker report (Report 32) against the World database. */
public class LanguageRepository {

    private final Connection connection;

    public LanguageRepository(Connection connection) {
        this.connection = connection;
    }

    /** Report 32: Speakers of Chinese, English, Hindi, Spanish, and Arabic ordered greatest to smallest. */
    public List<LanguageReport> majorLanguages() throws SQLException {
        String sql = """
                SELECT cl.Language,
                       ROUND(SUM(c.Population * cl.Percentage / 100.0)) AS Speakers,
                       (SUM(c.Population * cl.Percentage / 100.0) /
                        (SELECT SUM(Population) FROM country)) * 100.0 AS WorldPercentage
                FROM countrylanguage cl
                JOIN country c ON c.Code = cl.CountryCode
                WHERE cl.Language IN ('Chinese', 'English', 'Hindi', 'Spanish', 'Arabic')
                GROUP BY cl.Language
                ORDER BY Speakers DESC, cl.Language ASC
                """;

        List<LanguageReport> languages = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                languages.add(new LanguageReport(
                        results.getString("Language"),
                        results.getLong("Speakers"),
                        results.getDouble("WorldPercentage")
                ));
            }
        }
        return languages;
    }
}
