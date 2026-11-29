package com.napier.sem;

import java.io.PrintStream;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        if (args.length > 0) {
            int exitCode = run(args, System.getenv(), System.out, System.err);
            if (exitCode != 0) {
                System.exit(exitCode);
            }
            return;
        }

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== SEMCODE REPORTS =====");
            System.out.println("1. All capital cities worldwide");
            System.out.println("2. Capital cities by continent");
            System.out.println("3. Capital cities by region");
            System.out.println("4. Top N capital cities worldwide");
            System.out.println("5. Top N capital cities by continent");
            System.out.println("6. Top N capital cities by region");
            System.out.println("7. Top N countries by population");
            System.out.println("0. Exit");
            System.out.print("Choose a report: ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                System.out.println("Exiting Semcode.");
                break;
            }

            try {
                switch (choice) {
                    case "1":
                        CapitalCityReports.allWorld();
                        break;
                    case "2":
                        System.out.print("Enter continent: ");
                        CapitalCityReports.byContinent(scanner.nextLine().trim());
                        break;
                    case "3":
                        System.out.print("Enter region: ");
                        CapitalCityReports.byRegion(scanner.nextLine().trim());
                        break;
                    case "4":
                        System.out.print("Enter number of cities: ");
                        CapitalCityReports.topNWorld(
                                Integer.parseInt(scanner.nextLine().trim()));
                        break;
                    case "5":
                        System.out.print("Enter continent: ");
                        String continent = scanner.nextLine().trim();
                        System.out.print("Enter number of cities: ");
                        int continentLimit =
                                Integer.parseInt(scanner.nextLine().trim());
                        CapitalCityReports.topNByContinent(continent, continentLimit);
                        break;
                    case "6":
                        System.out.print("Enter region: ");
                        String region = scanner.nextLine().trim();
                        System.out.print("Enter number of cities: ");
                        int regionLimit =
                                Integer.parseInt(scanner.nextLine().trim());
                        CapitalCityReports.topNByRegion(region, regionLimit);
                        break;
                    case "7":
                        System.out.print("Enter number of countries: ");
                        String limit = scanner.nextLine().trim();
                        int result = run(new String[]{limit}, System.getenv(),
                                System.out, System.err);
                        if (result != 0) {
                            System.out.println("Country report could not be completed.");
                        }
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }

        scanner.close();
    }

    static int run(String[] args, Map<String, String> environment,
                   PrintStream out, PrintStream err) {
        try {
            int limit = parseLimit(args);
            String url = required(environment, "DB_URL");
            String user = required(environment, "DB_USER");
            String password = required(environment, "DB_PASSWORD");

            try (var connection = DriverManager.getConnection(url, user, password)) {
                var countries = new CountryRepository(connection).mostPopulous(limit);

                if (countries.isEmpty()) {
                    throw new SQLException("The country report returned no rows");
                }

                out.println("Successfully connected to the World database");
                out.println("Top " + limit + " countries by population:");
                out.println("Code | Name | Continent | Region | Population | Capital");

                for (Country country : countries) {
                    out.printf("%s | %s | %s | %s | %d | %s%n",
                            country.code(), country.name(), country.continent(),
                            country.region(), country.population(),
                            country.capital() == null ? "N/A" : country.capital());
                }
            }
            return 0;
        } catch (IllegalArgumentException exception) {
            err.println("Configuration error: " + exception.getMessage());
            return 1;
        } catch (SQLException exception) {
            err.println("Database report failed (SQL state "
                    + exception.getSQLState()
                    + "). Check database readiness, credentials and the World schema.");
            return 1;
        }
    }

    static int parseLimit(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException(
                    "Usage: java -jar semcode.jar [positive number of countries]");
        }

        try {
            int limit = args.length == 0 ? 5 : Integer.parseInt(args[0]);
            if (limit > 0) {
                return limit;
            }
        } catch (NumberFormatException ignored) {
            // Invalid report sizes receive the same helpful message below.
        }

        throw new IllegalArgumentException(
                "The number of countries must be a positive integer");
    }

    private static String required(Map<String, String> environment, String name) {
        String value = environment.get(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    name + " must be configured; run with Docker Compose");
        }
        return value;
    }
}
