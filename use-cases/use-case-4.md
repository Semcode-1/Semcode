# Use Case 4: Cities by Area

| | |
|---|---|
| **Requirements covered** | R7, R8, R9, R10, R11 |
| **Reports (menu options)** | 7, 8, 9, 10, 11 |
| **User story** | #31 |
| **Primary actor** | City Planner |
| **Scope** | Population reporting system |
| **Level** | Primary task |
| **Schedule** | Release 1.0 |

## Goal in Context

As a city planner I want to view all cities in the world, a continent, a region, a country or a district organised by population size so that I can understand urban density.

## Reports in This Use Case

| Requirement | Report | Input | Implemented by |
|---|---|---|---|
| R7 | All the cities in the world organised by largest population to smallest | none | `CityRepository.allByPopulation()` |
| R8 | All the cities in a continent organised by largest population to smallest | continent | `CityRepository.allByContinent()` |
| R9 | All the cities in a region organised by largest population to smallest | region | `CityRepository.allByRegion()` |
| R10 | All the cities in a country organised by largest population to smallest | country name or code | `CityRepository.allByCountry()` |
| R11 | All the cities in a district organised by largest population to smallest | district | `CityRepository.allByDistrict()` |

## Preconditions

- The World database is running and reachable by the application.
- The `country`, `city` and `countrylanguage` tables are loaded.
- The city planner knows the name of the area to report on.

## Success End Condition

The city planner is shown a city report that matches the figures held in the database.

## Failed End Condition

No report is produced and the city planner is told why (invalid input, no matching records, or the database is unavailable).

## Trigger

The city planner selects one of reports 7–11 from the menu, or passes the report number on the command line.

## Main Success Scenario

1. The city planner selects the report.
2. The system asks for the area where the report needs one (world, continent, region, country or district); the city planner enters it.
3. The system validates the input.
4. The system queries the World database using a parameterised statement.
5. The system orders the rows from the largest population to the smallest.
6. The system displays the report with the columns: Name, Country, District, Population.

## Extensions

- **Blank area name** – the system rejects the input with a message and no query is run.
- **Area not found** – the system reports that no records are available.
- **Database unavailable** – the system retries the connection, then reports the failure without exposing credentials.

## Acceptance Criteria

- [ ] The report shows exactly these columns, in this order: Name, Country, District, Population.
- [ ] Rows are ordered by population, largest first; rows with equal populations appear in a stable order.
- [ ] Every row belongs to the area requested and no row from the area is missing.
- [ ] A country can be given either as its full name (`United Kingdom`) or its three-letter code (`GBR`); both return the same rows.
- [ ] Area names and N are bound as statement parameters; input is never concatenated into SQL.

## Example

```bash
docker compose run --rm app "7" "" "5"   # Report 7
docker compose run --rm app "8" "Africa" "5"   # Report 8
docker compose run --rm app "9" "Caribbean" "5"   # Report 9
docker compose run --rm app "10" "United Kingdom" "5"   # Report 10
docker compose run --rm app "11" "California" "5"   # Report 11
```
