# Use Case 5: Capital Cities

| | |
|---|---|
| **Requirements covered** | R17, R18, R19 |
| **Reports (menu options)** | 17, 18, 19 |
| **User story** | #32 |
| **Primary actor** | Demographer |
| **Scope** | Population reporting system |
| **Level** | Primary task |
| **Schedule** | Release 1.0 |

## Goal in Context

As a demographer I want to view all capital cities in the world, a continent or a region organised by population size so that I can analyse political centres.

## Reports in This Use Case

| Requirement | Report | Input | Implemented by |
|---|---|---|---|
| R17 | All the capital cities in the world organised by largest population to smallest | none | `CapitalCityRepository.allByPopulation()` |
| R18 | All the capital cities in a continent organised by largest population to smallest | continent | `CapitalCityRepository.allByContinent()` |
| R19 | All the capital cities in a region organised by largest population to smallest | region | `CapitalCityRepository.allByRegion()` |

## Preconditions

- The World database is running and reachable by the application.
- The `country`, `city` and `countrylanguage` tables are loaded.
- The demographer knows the name of the area to report on.

## Success End Condition

The demographer is shown a capital city report that matches the figures held in the database.

## Failed End Condition

No report is produced and the demographer is told why (invalid input, no matching records, or the database is unavailable).

## Trigger

The demographer selects one of reports 17–19 from the menu, or passes the report number on the command line.

## Main Success Scenario

1. The demographer selects the report.
2. The system asks for the area where the report needs one (world, continent or region); the demographer enters it.
3. The system validates the input.
4. The system queries the World database using a parameterised statement.
5. The system orders the rows from the largest population to the smallest.
6. The system displays the report with the columns: Name, Country, Population.

## Extensions

- **Blank area name** – the system rejects the input with a message and no query is run.
- **Area not found** – the system reports that no records are available.
- **Database unavailable** – the system retries the connection, then reports the failure without exposing credentials.

## Acceptance Criteria

- [ ] The report shows exactly these columns, in this order: Name, Country, Population.
- [ ] Rows are ordered by population, largest first; rows with equal populations appear in a stable order.
- [ ] Every row belongs to the area requested and no row from the area is missing.
- [ ] Only cities that are the capital of a country are listed; countries without a capital do not appear.
- [ ] Area names and N are bound as statement parameters; input is never concatenated into SQL.

## Example

```bash
docker compose run --rm app "17" "" "5"   # Report 17
docker compose run --rm app "18" "Europe" "5"   # Report 18
docker compose run --rm app "19" "Caribbean" "5"   # Report 19
```
