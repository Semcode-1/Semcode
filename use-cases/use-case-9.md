# Use Case 9: Top N Cities

| | |
|---|---|
| **Requirements covered** | R12, R13, R14, R15, R16 |
| **Reports (menu options)** | 12, 13, 14, 15, 16 |
| **User story** | #31 |
| **Primary actor** | City Planner |
| **Scope** | Population reporting system |
| **Level** | Primary task |
| **Schedule** | Release 1.0 |

## Goal in Context

As a city planner I want to request the top N populated cities in the world, a continent, a region, a country or a district so that I can focus on the largest urban centres in the area I am studying.

## Reports in This Use Case

| Requirement | Report | Input | Implemented by |
|---|---|---|---|
| R12 | The top N populated cities in the world where N is provided by the user | N | `CityRepository.mostPopulous()` |
| R13 | The top N populated cities in a continent where N is provided by the user | continent, N | `CityRepository.mostPopulousByContinent()` |
| R14 | The top N populated cities in a region where N is provided by the user | region, N | `CityRepository.mostPopulousByRegion()` |
| R15 | The top N populated cities in a country where N is provided by the user | country name or code, N | `CityRepository.mostPopulousByCountry()` |
| R16 | The top N populated cities in a district where N is provided by the user | district, N | `CityRepository.mostPopulousByDistrict()` |

## Preconditions

- The World database is running and reachable by the application.
- The `country`, `city` and `countrylanguage` tables are loaded.
- The city planner knows the name of the area to report on.
- N is a whole number greater than zero.

## Success End Condition

The city planner is shown a city report that matches the figures held in the database.

## Failed End Condition

No report is produced and the city planner is told why (invalid input, no matching records, or the database is unavailable).

## Trigger

The city planner selects one of reports 12–16 from the menu, or passes the report number on the command line.

## Main Success Scenario

1. The city planner selects the report.
2. The system asks for the area where the report needs one (world, continent, region, country or district); the city planner enters it.
3. The system asks for N; the city planner enters a whole number greater than zero.
4. The system validates the input.
5. The system queries the World database using a parameterised statement.
6. The system orders the rows from the largest population to the smallest and keeps the first N.
7. The system displays the report with the columns: Name, Country, District, Population.

## Extensions

- **Blank area name** – the system rejects the input with a message and no query is run.
- **Area not found** – the system reports that no records are available.
- **N is zero, negative or not a number** – the system rejects the input with a message and no query is run.
- **N is larger than the number of rows available** – the system shows every available row.
- **Database unavailable** – the system retries the connection, then reports the failure without exposing credentials.

## Acceptance Criteria

- [ ] The report shows exactly these columns, in this order: Name, Country, District, Population.
- [ ] Rows are ordered by population, largest first; rows with equal populations appear in a stable order.
- [ ] Every row belongs to the area requested and no row from the area is missing before the top N is taken.
- [ ] The report contains N rows, or every available row when fewer than N exist.
- [ ] A country can be given either as its full name (`United Kingdom`) or its three-letter code (`GBR`); both return the same rows.
- [ ] Area names and N are bound as statement parameters; input is never concatenated into SQL.

## Example

```bash
docker compose run --rm app "12" "" "5"   # Report 12
docker compose run --rm app "13" "Asia" "5"   # Report 13
docker compose run --rm app "14" "Western Europe" "5"   # Report 14
docker compose run --rm app "15" "United Kingdom" "5"   # Report 15
docker compose run --rm app "16" "England" "5"   # Report 16
```
