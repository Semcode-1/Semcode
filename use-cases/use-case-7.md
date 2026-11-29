# Use Case 7: Population Totals

| | |
|---|---|
| **Requirements covered** | R26, R27, R28, R29, R30, R31 |
| **Reports (menu options)** | 26, 27, 28, 29, 30, 31 |
| **User story** | #34 |
| **Primary actor** | Global Analyst |
| **Scope** | Population reporting system |
| **Level** | Primary task |
| **Schedule** | Release 1.0 |

## Goal in Context

As a global analyst I want to retrieve the population of the world, a continent, a region, a country, a district or a city so that I can produce accurate demographic reports.

## Reports in This Use Case

| Requirement | Report | Input | Implemented by |
|---|---|---|---|
| R26 | The population of the world | none | `PopulationRepository.worldPopulation()` |
| R27 | The population of a continent | continent | `PopulationRepository.continentPopulation()` |
| R28 | The population of a region | region | `PopulationRepository.regionPopulation()` |
| R29 | The population of a country | country name or code | `PopulationRepository.countryPopulation()` |
| R30 | The population of a district | district | `PopulationRepository.districtPopulation()` |
| R31 | The population of a city | city | `PopulationRepository.cityPopulation()` |

## Preconditions

- The World database is running and reachable by the application.
- The `country`, `city` and `countrylanguage` tables are loaded.
- The global analyst knows the name of the area to report on.

## Success End Condition

The global analyst is shown the requested population figure that matches the figures held in the database.

## Failed End Condition

No report is produced and the global analyst is told why (invalid input, no matching records, or the database is unavailable).

## Trigger

The global analyst selects one of reports 26–31 from the menu, or passes the report number on the command line.

## Main Success Scenario

1. The global analyst selects the report.
2. The system asks for the area where the report needs one (world, continent, region, country, district or city); the global analyst enters it.
3. The system validates the input.
4. The system queries the World database using a parameterised statement.
5. The system displays the labelled population figure.

## Extensions

- **Blank area name** – the system rejects the input with a message and no query is run.
- **Area not found** – the system reports that no records are available (`No population record found for …`).
- **Database unavailable** – the system retries the connection, then reports the failure without exposing credentials.

## Acceptance Criteria

- [ ] The figure equals the sum of the population of the countries in the area (world, continent, region, country) or of the cities in it (district, city).
- [ ] The world total is reported without overflow (it exceeds 2,147,483,647).
- [ ] A name that matches nothing produces `No population record found for …` rather than a figure of zero.
- [ ] Area names and N are bound as statement parameters; input is never concatenated into SQL.

## Example

```bash
docker compose run --rm app "26" "" "5"   # Report 26
docker compose run --rm app "27" "Asia" ""   # Report 27
docker compose run --rm app "28" "Caribbean" ""   # Report 28
docker compose run --rm app "29" "United Kingdom" ""   # Report 29
docker compose run --rm app "30" "California" ""   # Report 30
docker compose run --rm app "31" "Edinburgh" ""   # Report 31
```
