# Requirement Traceability Matrix

This matrix traces each of the 32 functional requirements from its user story and use case, through the code that implements it, to the automated tests and screenshot that verify it.

- **Use case** links to the specification in [`use-cases/`](../use-cases/README.md).
- **Implementation** is the repository method in `src/main/java/com/napier/sem/`; the menu option number equals the requirement ID.
- **Automated tests** are in `src/test/java/com/napier/sem/` (`*Test` = unit, `*IT` = integration against MySQL).
- **Evidence** is the output screenshot in [`docs/Evidence/`](Evidence/).

| ID | Requirement | User story | Use case | Implementation | Automated tests | Evidence |
|---|---|---|---|---|---|---|
| R1 | All the countries in the world organised by largest population to smallest | #28 | [UC1](../use-cases/use-case-1.md) | `CountryRepository.allByPopulation()` | `CountryRepositoryTest.allByPopulationMapsRowsAndHandlesNullCapital` | [report-1.png](Evidence/report-1.png) |
| R2 | All the countries in a continent organised by largest population to smallest | #29 | [UC2](../use-cases/use-case-2.md) | `CountryRepository.allByContinent()` | `CountryRepositoryTest.allByContinentMapsFilteredRows` | [report-2.png](Evidence/report-2.png) |
| R3 | All the countries in a region organised by largest population to smallest | #29 | [UC2](../use-cases/use-case-2.md) | `CountryRepository.allByRegion()` | `CountryRepositoryTest.allByRegionMapsFilteredRows` | [report-3.png](Evidence/report-3.png) |
| R4 | The top N populated countries in the world where N is provided by the user | #30 | [UC3](../use-cases/use-case-3.md) | `CountryRepository.mostPopulous()` | `CountryRepositoryTest.mostPopulousTopNMethodsReturnExpectedRows`<br>`AppIT.countryReportReturnsCorrectPopulationOrderAndCapital`<br>`AppIT.applicationPrintsDatabaseReport` | [report-4.png](Evidence/report-4.png) |
| R5 | The top N populated countries in a continent where N is provided by the user | #30 | [UC3](../use-cases/use-case-3.md) | `CountryRepository.mostPopulousByContinent()` | `CountryRepositoryTest.mostPopulousTopNMethodsReturnExpectedRows`<br>`AppIT.continentReportReturnsOnlyAsianCountries` | [report-5.png](Evidence/report-5.png) |
| R6 | The top N populated countries in a region where N is provided by the user | #30 | [UC3](../use-cases/use-case-3.md) | `CountryRepository.mostPopulousByRegion()` | `CountryRepositoryTest.mostPopulousTopNMethodsReturnExpectedRows`<br>`AppIT.regionReportReturnsOnlyEasternAsianCountries` | [report-6.png](Evidence/report-6.png) |
| R7 | All the cities in the world organised by largest population to smallest | #31 | [UC4](../use-cases/use-case-4.md) | `CityRepository.allByPopulation()` | None | [report-7.png](Evidence/report-7.png) |
| R8 | All the cities in a continent organised by largest population to smallest | #31 | [UC4](../use-cases/use-case-4.md) | `CityRepository.allByContinent()` | None | [report-8.png](Evidence/report-8.png) |
| R9 | All the cities in a region organised by largest population to smallest | #31 | [UC4](../use-cases/use-case-4.md) | `CityRepository.allByRegion()` | None | [report-9.png](Evidence/report-9.png) |
| R10 | All the cities in a country organised by largest population to smallest | #31 | [UC4](../use-cases/use-case-4.md) | `CityRepository.allByCountry()` | None | [report-10.png](Evidence/report-10.png) |
| R11 | All the cities in a district organised by largest population to smallest | #31 | [UC4](../use-cases/use-case-4.md) | `CityRepository.allByDistrict()` | None | [report-11.png](Evidence/report-11.png) |
| R12 | The top N populated cities in the world where N is provided by the user | #31 | [UC9](../use-cases/use-case-9.md) | `CityRepository.mostPopulous()` | None | [report-12.png](Evidence/report-12.png) |
| R13 | The top N populated cities in a continent where N is provided by the user | #31 | [UC9](../use-cases/use-case-9.md) | `CityRepository.mostPopulousByContinent()` | None | [report-13.png](Evidence/report-13.png) |
| R14 | The top N populated cities in a region where N is provided by the user | #31 | [UC9](../use-cases/use-case-9.md) | `CityRepository.mostPopulousByRegion()` | None | [report-14.png](Evidence/report-14.png) |
| R15 | The top N populated cities in a country where N is provided by the user | #31 | [UC9](../use-cases/use-case-9.md) | `CityRepository.mostPopulousByCountry()` | `AppIT.cityReportFiltersByCountry` | [report-15.png](Evidence/report-15.png) |
| R16 | The top N populated cities in a district where N is provided by the user | #31 | [UC9](../use-cases/use-case-9.md) | `CityRepository.mostPopulousByDistrict()` | `AppIT.cityReportFiltersByDistrict` | [report-16.png](Evidence/report-16.png) |
| R17 | All the capital cities in the world organised by largest population to smallest | #32 | [UC5](../use-cases/use-case-5.md) | `CapitalCityRepository.allByPopulation()` | None | [report-17.png](Evidence/report-17.png) |
| R18 | All the capital cities in a continent organised by largest population to smallest | #32 | [UC5](../use-cases/use-case-5.md) | `CapitalCityRepository.allByContinent()` | `AppIT.capitalCityReportsReturnOrderedCapitals` | [report-18.png](Evidence/report-18.png) |
| R19 | All the capital cities in a region organised by largest population to smallest | #32 | [UC5](../use-cases/use-case-5.md) | `CapitalCityRepository.allByRegion()` | None | [report-19.png](Evidence/report-19.png) |
| R20 | The top N populated capital cities in the world where N is provided by the user | #32 | [UC10](../use-cases/use-case-10.md) | `CapitalCityRepository.mostPopulous()` | `AppIT.capitalCityReportsReturnOrderedCapitals` | [report-20.png](Evidence/report-20.png) |
| R21 | The top N populated capital cities in a continent where N is provided by the user | #32 | [UC10](../use-cases/use-case-10.md) | `CapitalCityRepository.mostPopulousByContinent()` | None | [report-21.png](Evidence/report-21.png) |
| R22 | The top N populated capital cities in a region where N is provided by the user | #32 | [UC10](../use-cases/use-case-10.md) | `CapitalCityRepository.mostPopulousByRegion()` | `AppIT.capitalCityReportsReturnOrderedCapitals` | [report-22.png](Evidence/report-22.png) |
| R23 | The population of people, people living in cities, and people not living in cities in each continent | #33 | [UC6](../use-cases/use-case-6.md) | `PopulationRepository.breakdownByContinent()` | `AppIT.populationBreakdownsAndTotalsReturnAccurateCounts`<br>`PopulationRepositoryIT.continentBreakdownReturnsCorrectPopulation` | [report-23.png](Evidence/report-23.png) |
| R24 | The population of people, people living in cities, and people not living in cities in each region | #33 | [UC6](../use-cases/use-case-6.md) | `PopulationRepository.breakdownByRegion()` | `AppIT.populationBreakdownsAndTotalsReturnAccurateCounts`<br>`PopulationRepositoryIT.regionBreakdownReturnsCorrectPopulation` | [report-24.png](Evidence/report-24.png) |
| R25 | The population of people, people living in cities, and people not living in cities in each country | #33 | [UC6](../use-cases/use-case-6.md) | `PopulationRepository.breakdownByCountry()` | `AppIT.populationBreakdownsAndTotalsReturnAccurateCounts`<br>`PopulationRepositoryIT.countryBreakdownReturnsCorrectPopulation` | [report-25.png](Evidence/report-25.png) |
| R26 | The population of the world | #34 | [UC7](../use-cases/use-case-7.md) | `PopulationRepository.worldPopulation()` | `PopulationRepositoryIT.worldPopulationExceedsIntegerRange`<br>`AppIT.populationBreakdownsAndTotalsReturnAccurateCounts` | [report-26.png](Evidence/report-26.png) |
| R27 | The population of a continent | #34 | [UC7](../use-cases/use-case-7.md) | `PopulationRepository.continentPopulation()` | `PopulationRepositoryIT.continentPopulationReturnsCorrectTotal`<br>`PopulationRepositoryIT.missingContinentReturnsEmpty` | [report-27.png](Evidence/report-27.png) |
| R28 | The population of a region | #34 | [UC7](../use-cases/use-case-7.md) | `PopulationRepository.regionPopulation()` | `PopulationRepositoryIT.regionPopulationReturnsCorrectTotal`<br>`PopulationRepositoryIT.missingRegionReturnsEmpty` | [report-28.png](Evidence/report-28.png) |
| R29 | The population of a country | #34 | [UC7](../use-cases/use-case-7.md) | `PopulationRepository.countryPopulation()` | `PopulationRepositoryIT.countryPopulationReturnsCorrectTotal`<br>`PopulationRepositoryIT.missingCountryReturnsEmpty` | [report-29.png](Evidence/report-29.png) |
| R30 | The population of a district | #34 | [UC7](../use-cases/use-case-7.md) | `PopulationRepository.districtPopulation()` | `PopulationRepositoryIT.districtPopulationReturnsCorrectTotal`<br>`PopulationRepositoryIT.missingDistrictReturnsEmpty` | [report-30.png](Evidence/report-30.png) |
| R31 | The population of a city | #34 | [UC7](../use-cases/use-case-7.md) | `PopulationRepository.cityPopulation()` | `PopulationRepositoryIT.cityPopulationReturnsCorrectTotal`<br>`PopulationRepositoryIT.missingCityReturnsEmpty` | [report-31.png](Evidence/report-31.png) |
| R32 | The number of people who speak Chinese, English, Hindi, Spanish and Arabic, from greatest to smallest, including the percentage of the world population | #35 | [UC8](../use-cases/use-case-8.md) | `LanguageRepository.majorLanguages()` | `AppIT.languageReportReturnsFiveMajorLanguagesOrderedDescending` | [report-32.png](Evidence/report-32.png) |

## Coverage Summary

| Measure | Count |
|---|---|
| Requirements | 32 |
| Traced to a use case | 32 |
| Implemented | 32 |
| With at least one automated test | 21 |
| With screenshot evidence | 32 |

## Known Gaps

- **No automated test calls the report method directly:** R7, R8, R9, R10, R11, R12, R13, R14, R17, R19, R21. These are covered by screenshot evidence only.
- **Shared parameter checks:** blank area names and non-positive N are tested once for all reports in `ReportParametersTest` and `AppTest`, not per requirement.
- **Manual output check:** the printed output of R1–R6 and R17–R22 was compared with figures calculated independently from the `country` and `city` tables for every continent and region and N = 1, 5, 10 and 500 (29 November 2026, `develop`); all 315 cases with data matched.
