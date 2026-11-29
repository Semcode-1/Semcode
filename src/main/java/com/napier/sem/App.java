package com.napier.sem;

import java.io.InputStream;
import java.io.PrintStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import java.util.Scanner;

/* Runs World population reports via CLI arguments, GitHub workflow inputs, or an interactive menu. */
public class App {

    private static final int MAX_CONNECTION_ATTEMPTS = 10;
    private static final long RETRY_DELAY_MS = 3000;

    public static void main(String[] args) {
        int exitCode = run(args, System.getenv(), System.in, System.out, System.err);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    /** Backwards-compatible overload used by AppTest and AppIT. */
    static int run(String[] args, Map<String, String> environment,
                   PrintStream out, PrintStream err) {
        return run(args, environment, System.in, out, err);
    }

    static int run(String[] args, Map<String, String> environment,
                   InputStream in, PrintStream out, PrintStream err) {

        try {
            // Validate CLI arguments up front before connecting to the database.
            Integer singleArgLimit = null;
            Integer directReportId = null;
            String directFilter = null;
            int directLimit = 5;

            if (args.length == 1) {
                singleArgLimit = parseLimit(args);
            } else if (args.length >= 2) {
                if (args.length > 3) {
                    throw new IllegalArgumentException(
                            "Usage: java -jar semcode.jar [<reportNumber> <filter> [limit]]"
                    );
                }
                directReportId = parsePositiveInt(args[0], "Report number");
                if (directReportId > 32) {
                    throw new IllegalArgumentException("Report number must be between 1 and 32");
                }
                directFilter = args[1].isBlank() ? null : args[1].trim();
                if (args.length == 3 && !args[2].isBlank()) {
                    directLimit = parsePositiveInt(args[2], "Top N limit");
                }
            }

            String url = required(environment, "DB_URL");
            String user = required(environment, "DB_USER");
            String password = required(environment, "DB_PASSWORD");

            Connection connection = null;

            try {
                connection = connect(url, user, password, err);
                out.println("Successfully connected to the World database");

                ReportMenu menu = new ReportMenu(connection, out);

                if (singleArgLimit != null) {
                    // Backwards-compatible mode (Docker Compose default & AppIT): runs Report 4.
                    menu.runReport(4, null, singleArgLimit);
                } else if (directReportId != null) {
                    // Direct report selection mode (for GitHub Actions workflow_dispatch or CLI).
                    menu.runReport(directReportId, directFilter, directLimit);
                } else {
                    // Interactive menu mode when launched with no arguments in IntelliJ.
                    menu.runInteractive(new Scanner(in));
                }

            } finally {
                disconnect(connection, err);
            }

            return 0;

        } catch (IllegalArgumentException exception) {
            err.println("Configuration error: " + exception.getMessage());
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
                        DriverManager.getConnection(url, user, password);

                err.println(
                        "Database connection established on attempt " + attempt
                );

                return connection;

            } catch (SQLException exception) {
                String sqlState = exception.getSQLState();
                boolean connectionFailure =
                        sqlState != null && sqlState.startsWith("08");

                if (!connectionFailure || attempt == MAX_CONNECTION_ATTEMPTS) {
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

    private static int parsePositiveInt(String raw, String fieldName) {
        try {
            int value = Integer.parseInt(raw.trim());
            if (value > 0) {
                return value;
            }
        } catch (NumberFormatException ignored) {
        }
        throw new IllegalArgumentException(fieldName + " must be a positive integer");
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
