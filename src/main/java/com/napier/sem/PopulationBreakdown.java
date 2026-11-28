package com.napier.sem;

/** Urban vs. non-urban population breakdown row (Reports 23–25). */
public record PopulationBreakdown(
        String name,
        long totalPopulation,
        long cityPopulation,
        double cityPercentage,
        long nonCityPopulation,
        double nonCityPercentage
) {
    public static PopulationBreakdown create(String name, long totalPopulation, long cityPopulation) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be empty");
        }
        if (totalPopulation < 0 || cityPopulation < 0) {
            throw new IllegalArgumentException("Population values must not be negative");
        }

        // Clamp city population to total population to handle real-world dataset anomalies (e.g., Gibraltar).
        long boundedCityPopulation = Math.min(cityPopulation, totalPopulation);
        long nonCityPopulation = totalPopulation - boundedCityPopulation;
        double cityPercentage = totalPopulation > 0 ? (boundedCityPopulation * 100.0) / totalPopulation : 0.0;
        double nonCityPercentage = totalPopulation > 0 ? (nonCityPopulation * 100.0) / totalPopulation : 0.0;

        return new PopulationBreakdown(
                name.trim(),
                totalPopulation,
                boundedCityPopulation,
                cityPercentage,
                nonCityPopulation,
                nonCityPercentage
        );
    }
}
