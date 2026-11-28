
package com.napier.sem;

/** Represents a city in the World database. */
public record City(
        int id,
        String name,
        String countryCode,
        String district,
        long population
) {
}
