
package com.napier.sem;

public record PopulationReport(
        String name,
        long totalPopulation,
        long cityPopulation,
        long nonCityPopulation,
        double cityPercentage,
        double nonCityPercentage
) {

    public static PopulationReport create(
            String name,
            long totalPopulation,
            long cityPopulation) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Report name must not be empty");
        }

        if (totalPopulation < 0 || cityPopulation < 0) {
            throw new IllegalArgumentException(
                    "Population cannot be negative");
        }

        if (cityPopulation > totalPopulation) {
            throw new IllegalArgumentException(
                    "City population cannot exceed total population");
        }

        long nonCityPopulation =
                totalPopulation - cityPopulation;

        double cityPercentage = totalPopulation == 0
                ? 0.0
                : (double) cityPopulation / totalPopulation * 100;

        double nonCityPercentage = totalPopulation == 0
                ? 0.0
                : (double) nonCityPopulation / totalPopulation * 100;

        return new PopulationReport(
                name,
                totalPopulation,
                cityPopulation,
                nonCityPopulation,
                cityPercentage,
                nonCityPercentage
        );
    }
}
