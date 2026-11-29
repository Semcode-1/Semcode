# Use Case 3: Top N Countries

| | |
|---|---|
| **Requirements covered** | R4, R5, R6 |
| **Reports (menu options)** | 4, 5, 6 |
| **User story** | #30 |
| **Primary actor** | Researcher |
| **Scope** | Population reporting system |
| **Level** | Primary task |
| **Schedule** | Release 1.0 |

## Goal in Context

As a researcher I want to request the top N populated countries in the world, a continent or a region so that I can focus on the largest populations relevant to my study.

## Reports in This Use Case

| Requirement | Report | Input | Implemented by |
|---|---|---|---|
| R4 | The top N populated countries in the world where N is provided by the user | N | `CountryRepository.mostPopulous()` |
| R5 | The top N populated countries in a continent where N is provided by the user | continent, N | `CountryRepository.mostPopulousByContinent()` |
| R6 | The top N populated countries in a region where N is provided by the user | region, N | `CountryRepository.mostPopulousByRegion()` |

## Preconditions

- The World database is running and reachable by the application.
- The `country`, `city` and `countrylanguage` tables are loaded.
- The researcher knows the name of the area to report on.
- N is a whole number greater than zero.

## Success End Condition

The researcher is shown a country report that matches the figures held in the database.

## Failed End Condition

No report is produced and the researcher is told why (invalid input, no matching records, or the database is unavailable).

## Trigger

The researcher selects one of reports 4–6 from the menu, or passes the report number on the command line.

## Main Success Scenario

1. The researcher selects the report.
2. The system asks for the area where the report needs one (world, continent or region); the researcher enters it.
3. The system asks for N; the researcher enters a whole number greater than zero.
4. The system validates the input.
5. The system queries the World database using a parameterised statement.
6. The system orders the rows from the largest population to the smallest and keeps the first N.
7. The system displays the report with the columns: Code, Name, Continent, Region, Population, Capital.

## Extensions

- **Blank area name** – the system rejects the input with a message and no query is run.
- **Area not found** – the system reports that no records are available.
- **N is zero, negative or not a number** – the system rejects the input with a message and no query is run.
- **N is larger than the number of rows available** – the system shows every available row.
- **Database unavailable** – the system retries the connection, then reports the failure without exposing credentials.

## Acceptance Criteria

- [ ] The report shows exactly these columns, in this order: Code, Name, Continent, Region, Population, Capital.
- [ ] Rows are ordered by population, largest first; rows with equal populations appear in a stable order.
- [ ] Every row belongs to the area requested and no row from the area is missing before the top N is taken.
- [ ] The report contains N rows, or every available row when fewer than N exist.
- [ ] The Capital column shows the capital city's name, or `N/A` when the country has none.
- [ ] Area names and N are bound as statement parameters; input is never concatenated into SQL.

## Example

```bash
docker compose run --rm app "4" "" "5"   # Report 4
docker compose run --rm app "5" "Europe" "5"   # Report 5
docker compose run --rm app "6" "Eastern Asia" "5"   # Report 6
```
