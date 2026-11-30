# Use Case 10: Top N Capital Cities

| | |
|---|---|
| **Requirements covered** | R20, R21, R22 |
| **Reports (menu options)** | 20, 21, 22 |
| **User story** | #32 |
| **Primary actor** | Demographer |
| **Scope** | Population reporting system |
| **Level** | Primary task |
| **Schedule** | Release 1.0 |

## Goal in Context

As a demographer I want to request the top N populated capital cities in the world, a continent or a region so that I can compare the largest political centres.

## Reports in This Use Case

| Requirement | Report | Input | Implemented by |
|---|---|---|---|
| R20 | The top N populated capital cities in the world where N is provided by the user | N | `CapitalCityRepository.mostPopulous()` |
| R21 | The top N populated capital cities in a continent where N is provided by the user | continent, N | `CapitalCityRepository.mostPopulousByContinent()` |
| R22 | The top N populated capital cities in a region where N is provided by the user | region, N | `CapitalCityRepository.mostPopulousByRegion()` |

## Preconditions

- The World database is running and reachable by the application.
- The `country`, `city` and `countrylanguage` tables are loaded.
- The demographer knows the name of the area to report on.
- N is a whole number greater than zero.

## Success End Condition

The demographer is shown a capital city report that matches the figures held in the database.

## Failed End Condition

No report is produced and the demographer is told why (invalid input, no matching records, or the database is unavailable).

## Trigger

The demographer selects one of reports 20–22 from the menu, or passes the report number on the command line.

## Main Success Scenario

1. The demographer selects the report.
2. The system asks for the area where the report needs one (world, continent or region); the demographer enters it.
3. The system asks for N; the demographer enters a whole number greater than zero.
4. The system validates the input.
5. The system queries the World database using a parameterised statement.
6. The system orders the rows from the largest population to the smallest and keeps the first N.
7. The system displays the report with the columns: Name, Country, Population.

## Extensions

- **Blank area name** – the system rejects the input with a message and no query is run.
- **Area not found** – the system reports that no records are available.
- **N is zero, negative or not a number** – the system rejects the input with a message and no query is run.
- **N is larger than the number of rows available** – the system shows every available row.
- **Database unavailable** – the system retries the connection, then reports the failure without exposing credentials.

## Acceptance Criteria

- [ ] The report shows exactly these columns, in this order: Name, Country, Population.
- [ ] Rows are ordered by population, largest first; rows with equal populations appear in a stable order.
- [ ] Every row belongs to the area requested and no row from the area is missing before the top N is taken.
- [ ] The report contains N rows, or every available row when fewer than N exist.
- [ ] Only cities that are the capital of a country are listed; countries without a capital do not appear.
- [ ] Area names and N are bound as statement parameters; input is never concatenated into SQL.

## Example

```bash
docker compose run --rm app "20" "" "5"   # Report 20
docker compose run --rm app "21" "Asia" "5"   # Report 21
docker compose run --rm app "22" "Western Europe" "5"   # Report 22
```
