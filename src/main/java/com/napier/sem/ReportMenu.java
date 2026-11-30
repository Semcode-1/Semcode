package com.napier.sem;

import java.io.PrintStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.OptionalLong;
import java.util.Scanner;

/** Routes interactive menu choices and direct report requests across all 32 reports. */
public class ReportMenu {

    private final CountryRepository countryRepo;
    private final CityRepository cityRepo;
    private final CapitalCityRepository capitalRepo;
    private final PopulationRepository populationRepo;
    private final LanguageRepository languageRepo;
    private final PrintStream out;

    public ReportMenu(Connection connection, PrintStream out) {
        this.countryRepo = new CountryRepository(connection);
        this.cityRepo = new CityRepository(connection);
        this.capitalRepo = new CapitalCityRepository(connection);
        this.populationRepo = new PopulationRepository(connection);
        this.languageRepo = new LanguageRepository(connection);
        this.out = out;
    }

    public void runInteractive(Scanner scanner) throws SQLException {
        while (true) {
            printMenu();
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();
            if ("0".equals(input)) {
                out.println("Exiting World Reporting System.");
                break;
            }

            int option;
            try {
                option = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                out.println("Invalid selection. Please enter a number from 0 to 32.");
                continue;
            }

            if (option < 1 || option > 32) {
                out.println("Invalid selection. Please enter a number from 0 to 32.");
                continue;
            }

            try {
                executeInteractiveReport(option, scanner);
            } catch (IllegalArgumentException e) {
                out.println("Input error: " + e.getMessage());
            }
        }
    }

    private void executeInteractiveReport(int option, Scanner scanner) throws SQLException {
        String filter = null;
        int limit = 0;

        // Prompt for filter name when required
        switch (option) {
            case 2, 5, 8, 13, 18, 21, 27 ->
                    filter = promptText(scanner, "Enter Continent (e.g., Asia, Europe): ");
            case 3, 6, 9, 14, 19, 22, 28 ->
                    filter = promptText(scanner, "Enter Region (e.g., Caribbean, Western Europe): ");
            case 10, 15, 29 ->
                    filter = promptText(scanner, "Enter Country name or code (e.g., China, GBR): ");
            case 11, 16, 30 ->
                    filter = promptText(scanner, "Enter District name (e.g., California, England): ");
            case 31 ->
                    filter = promptText(scanner,
                            "Enter City name or City, CountryCode (e.g., London, GBR): ");
            default -> { }
        }

        // Prompt for N when required
        switch (option) {
            case 4, 5, 6, 12, 13, 14, 15, 16, 20, 21, 22 ->
                    limit = promptPositiveInt(scanner);
            default -> { }
        }

        runReport(option, filter, limit);
    }

    public void runReport(int option, String filter, int limit) throws SQLException {
        switch (option) {
            // Country Reports (1-6)
            case 1 -> printCountries("All countries in the world by population:", countryRepo.allByPopulation());
            case 2 -> printCountries("All countries in " + filter + " by population:", countryRepo.allByContinent(filter));
            case 3 -> printCountries("All countries in " + filter + " by population:", countryRepo.allByRegion(filter));
            case 4 -> printCountries("Top " + limit + " countries by population:", countryRepo.mostPopulous(limit));
            case 5 -> printCountries("Top " + limit + " countries in " + filter + " by population:", countryRepo.mostPopulousByContinent(filter, limit));
            case 6 -> printCountries("Top " + limit + " countries in " + filter + " by population:", countryRepo.mostPopulousByRegion(filter, limit));

            // City Reports (7-16)
            case 7 -> printCities("All cities in the world by population:", cityRepo.allByPopulation());
            case 8 -> printCities("All cities in " + filter + " by population:", cityRepo.allByContinent(filter));
            case 9 -> printCities("All cities in " + filter + " by population:", cityRepo.allByRegion(filter));
            case 10 -> printCities("All cities in " + filter + " by population:", cityRepo.allByCountry(filter));
            case 11 -> printCities("All cities in district " + filter + " by population:", cityRepo.allByDistrict(filter));
            case 12 -> printCities("Top " + limit + " cities in the world by population:", cityRepo.mostPopulous(limit));
            case 13 -> printCities("Top " + limit + " cities in " + filter + " by population:", cityRepo.mostPopulousByContinent(filter, limit));
            case 14 -> printCities("Top " + limit + " cities in " + filter + " by population:", cityRepo.mostPopulousByRegion(filter, limit));
            case 15 -> printCities("Top " + limit + " cities in " + filter + " by population:", cityRepo.mostPopulousByCountry(filter, limit));
            case 16 -> printCities("Top " + limit + " cities in district " + filter + " by population:", cityRepo.mostPopulousByDistrict(filter, limit));

            // Capital City Reports (17-22)
            case 17 -> printCapitalCities("All capital cities in the world by population:", capitalRepo.allByPopulation());
            case 18 -> printCapitalCities("All capital cities in " + filter + " by population:", capitalRepo.allByContinent(filter));
            case 19 -> printCapitalCities("All capital cities in " + filter + " by population:", capitalRepo.allByRegion(filter));
            case 20 -> printCapitalCities("Top " + limit + " capital cities in the world by population:", capitalRepo.mostPopulous(limit));
            case 21 -> printCapitalCities("Top " + limit + " capital cities in " + filter + " by population:", capitalRepo.mostPopulousByContinent(filter, limit));
            case 22 -> printCapitalCities("Top " + limit + " capital cities in " + filter + " by population:", capitalRepo.mostPopulousByRegion(filter, limit));

            // Urban vs. Non-Urban Breakdowns (23-25)
            case 23 -> printBreakdowns("Population breakdown by Continent:", populationRepo.breakdownByContinent());
            case 24 -> printBreakdowns("Population breakdown by Region:", populationRepo.breakdownByRegion());
            case 25 -> printBreakdowns("Population breakdown by Country:", populationRepo.breakdownByCountry());

            // Single Population Figures (26-31)
            case 26 -> out.printf("World Population: %d%n", populationRepo.worldPopulation());
            case 27 -> printOptionalPopulation("Continent (" + filter + ")", populationRepo.continentPopulation(filter));
            case 28 -> printOptionalPopulation("Region (" + filter + ")", populationRepo.regionPopulation(filter));
            case 29 -> printOptionalPopulation("Country (" + filter + ")", populationRepo.countryPopulation(filter));
            case 30 -> printOptionalPopulation("District (" + filter + ")", populationRepo.districtPopulation(filter));
            case 31 -> printOptionalPopulation("City (" + filter + ")", populationRepo.cityPopulation(filter));

            // Language Report (32)
            case 32 -> printLanguages(languageRepo.majorLanguages());

            default -> throw new IllegalArgumentException("Unknown report number: " + option);
        }
    }

    private void printCountries(String title, List<Country> countries) throws SQLException {
        if (countries.isEmpty()) {
            throw new SQLException("The country report returned no rows");
        }
        out.println(title);
        out.println("Code | Name | Continent | Region | Population | Capital");
        for (Country country : countries) {
            out.printf("%s | %s | %s | %s | %d | %s%n",
                    country.code(), country.name(), country.continent(),
                    country.region(), country.population(),
                    country.capital() == null ? "N/A" : country.capital());
        }
    }

    private void printCities(String title, List<City> cities) throws SQLException {
        if (cities.isEmpty()) {
            throw new SQLException("The city report returned no rows");
        }
        out.println(title);
        out.println("Name | Country | District | Population");
        for (City city : cities) {
            out.printf("%s | %s | %s | %d%n",
                    city.name(), city.country(), city.district(), city.population());
        }
    }

    private void printCapitalCities(String title, List<CapitalCity> capitals) {
        out.println(title);
        out.println("Name | Country | Population");

        if (capitals.isEmpty()) {
            out.println("No matching capital cities found.");
            return;
        }

        for (CapitalCity capital : capitals) {
            out.printf("%s | %s | %d%n",
                    capital.name(), capital.country(), capital.population());
        }
    }

    private void printBreakdowns(String title, List<PopulationBreakdown> rows) throws SQLException {
        if (rows.isEmpty()) {
            throw new SQLException("The population breakdown report returned no rows");
        }
        out.println(title);
        out.println("Name | Total Population | In Cities | In Cities (%) | Not In Cities | Not In Cities (%)");
        for (PopulationBreakdown row : rows) {
            out.printf("%s | %d | %d | %.2f%% | %d | %.2f%%%n",
                    row.name(), row.totalPopulation(), row.cityPopulation(),
                    row.cityPercentage(), row.nonCityPopulation(), row.nonCityPercentage());
        }
    }
    private void printLanguages(List<LanguageReport> languages) throws SQLException {
        if (languages.isEmpty()) {
            throw new SQLException("The language report returned no rows");
        }
        out.println("Major Languages Report:");
        out.println("Language | Speakers | % of World Population");
        for (LanguageReport lang : languages) {
            out.printf("%s | %d | %.2f%%%n", lang.language(), lang.speakers(), lang.worldPercentage());
        }
    }
    private void printOptionalPopulation(String label, OptionalLong population) {
        if (population.isPresent()) {
            out.printf("Population of %s: %d%n", label, population.getAsLong());
        } else {
            out.printf("No population record found for %s%n", label);
        }
    }
    private String promptText(Scanner scanner, String prompt) {
        out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new IllegalArgumentException("Missing input for prompt: " + prompt);
        }
        String value = scanner.nextLine().trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Input cannot be blank");
        }
        return value;
    }
    private int promptPositiveInt(Scanner scanner) {
        String raw = promptText(scanner, "Enter N (number of top results): ");
        try {
            int val = Integer.parseInt(raw);
            if (val > 0) {
                return val;
            }
        } catch (NumberFormatException ignored) {
        }
        throw new IllegalArgumentException("Value must be a positive integer");
    }
    private void printMenu() {
        out.println("\n================ WORLD POPULATION REPORTS ================");
        out.println("COUNTRY REPORTS:");
        out.println("  1. All countries in the world (largest to smallest)");
        out.println("  2. All countries in a continent");
        out.println("  3. All countries in a region");
        out.println("  4. Top N populated countries in the world");
        out.println("  5. Top N populated countries in a continent");
        out.println("  6. Top N populated countries in a region");
        out.println("CITY REPORTS:");
        out.println("  7. All cities in the world (largest to smallest)");
        out.println("  8. All cities in a continent");
        out.println("  9. All cities in a region");
        out.println(" 10. All cities in a country");
        out.println(" 11. All cities in a district");
        out.println(" 12. Top N populated cities in the world");
        out.println(" 13. Top N populated cities in a continent");
        out.println(" 14. Top N populated cities in a region");
        out.println(" 15. Top N populated cities in a country");
        out.println(" 16. Top N populated cities in a district");
        out.println("CAPITAL CITY REPORTS:");
        out.println(" 17. All capital cities in the world (largest to smallest)");
        out.println(" 18. All capital cities in a continent");
        out.println(" 19. All capital cities in a region");
        out.println(" 20. Top N populated capital cities in the world");
        out.println(" 21. Top N populated capital cities in a continent");
        out.println(" 22. Top N populated capital cities in a region");
        out.println("URBAN VS. NON-URBAN POPULATION BREAKDOWN:");
        out.println(" 23. Population breakdown per continent");
        out.println(" 24. Population breakdown per region");
        out.println(" 25. Population breakdown per country");
        out.println("ACCESSIBLE POPULATION FIGURES:");
        out.println(" 26. Population of the world");
        out.println(" 27. Population of a continent");
        out.println(" 28. Population of a region");
        out.println(" 29. Population of a country");
        out.println(" 30. Population of a district");
        out.println(" 31. Population of a city");
        out.println("LANGUAGE REPORT:");
        out.println(" 32. Speakers of Chinese, English, Hindi, Spanish, and Arabic");
        out.println("----------------------------------------------------------");
        out.println("  0. Exit");
        out.print("Enter report number (0-32): ");
    }
}
