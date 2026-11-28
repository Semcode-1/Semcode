package com.napier.sem;

/** One city report row (Reports 7–16). */
public record City(String name, String countryCode, String country, String district, long population) {
}
