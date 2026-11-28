package com.napier.sem;

import java.io.PrintStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;

/* Runs a country population report using database settings supplied by Compose. */
public class App {

    private static final int MAX_CONNECTION_ATTEMPTS = 10;
    private static final long RETRY_DELAY_MS = 3000;

    public static void main(String[] args) {
        int exitCode = run(args, System.getenv(), System.out, System.err);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    static int run(String[] args, Map<String, String> environment,
                   PrintStream out, PrintStream err) {

        try {
            int limit = parseLimit(args);

            String url = required(environment, "DB_URL");
            String user = required(environment, "DB_USER");
            String password = required(environment, "DB_PASSWORD");

            Connection connection = null;

            try {
                connection = connect(url, user, password, err);

                var countries =
                        new CountryRepository(connection).mostPopulous(limit);

                if (countries.isEmpty()) {
                    throw new SQLException(
                            "The country report returned no rows"
                    );
                }

                out.println("Successfully connected to the World database");
                out.println("Top " + limit + " countries by population:");
                out.println(
                        "Code | Name | Continent | Region | Population | Capital"
                );

                for (Country country : countries) {
                    out.printf(
                            "%s | %s | %s | %s | %d | %s%n",
                            country.code(),
                            country.name(),
                            country.continent(),
                            country.region(),
                            country.population(),
                            country.capital() == null
                                    ? "N/A" : country.capital()
                    );
                }

            } finally {
                disconnect(connection, err);
            }

            return 0;

        } catch (IllegalArgumentException exception) {
            err.println("Configuration error: "
                    + exception.getMessage());
            return 1;

        } catch (SQLException exception) {
            // Do not expose credentials or connection URLs in CI logs.
            err.println(
                    "Database report failed (SQL state "
                            + exception.getSQLState()
                            + "). Check database readiness, credentials and the World schema."
            );
            return 1;
        }
    }

    /*
      Connects to MySQL, retrying temporary connection failures.
     */
    static Connection connect(
            String url,
            String user,
            String password,
            PrintStream err
    ) throws SQLException {

        for (int attempt = 1;
             attempt <= MAX_CONNECTION_ATTEMPTS;
             attempt++) {

            try {
                Connection connection =
                        DriverManager.getConnection(
                                url, user, password
                        );

                err.println(
                        "Database connection established on attempt "
                                + attempt
                );

                return connection;

            } catch (SQLException exception) {

                String sqlState = exception.getSQLState();

                // SQLState class 08 represents connection failures.
                boolean connectionFailure =
                        sqlState != null
                                && sqlState.startsWith("08");

                if (!connectionFailure
                        || attempt == MAX_CONNECTION_ATTEMPTS) {
                    throw exception;
                }

                err.println(
                        "MySQL connection attempt "
                                + attempt
                                + " failed. Retrying..."
                );

                try {
                    Thread.sleep(RETRY_DELAY_MS);

                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();

                    throw new SQLException(
                            "Interrupted while waiting for MySQL",
                            interrupted
                    );
                }
            }
        }

        throw new SQLException("Unable to connect to MySQL");
    }

    /**
     * Safely closes an existing database connection.
     */
    static void disconnect(
            Connection connection,
            PrintStream err
    ) throws SQLException {

        if (connection != null && !connection.isClosed()) {
            connection.close();
            err.println("Database connection closed successfully");
        }
    }

    static int parseLimit(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException(
                    "Usage: java -jar semcode.jar [positive number of countries]"
            );
        }

        try {
            int limit = args.length == 0
                    ? 5 : Integer.parseInt(args[0]);

            if (limit > 0) {
                return limit;
            }

        } catch (NumberFormatException ignored) {
            // Invalid report sizes receive the message below.
        }

        throw new IllegalArgumentException(
                "The number of countries must be a positive integer"
        );
    }

    private static String required(
            Map<String, String> environment,
            String name
    ) {
        String value = environment.get(name);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    name + " must be configured; run with Docker Compose"
            );
        }

        return value;
    }
}
