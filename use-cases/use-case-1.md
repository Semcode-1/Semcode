# Use Case 1: Countries by Population

| | |
|---|---|
| **Requirements covered** | R1 |
| **Reports (menu options)** | 1 |
| **User story** | #28 |
| **Primary actor** | Researcher |
| **Scope** | Population reporting system |
| **Level** | Primary task |
| **Schedule** | Release 1.0 |

## Goal in Context

As a researcher I want to view all countries in the world organised by population size so that I can identify the most and least populated nations.

## Reports in This Use Case

| Requirement | Report | Input | Implemented by |
|---|---|---|---|
| R1 | All the countries in the world organised by largest population to smallest | none | `CountryRepository.allByPopulation()` |

## Preconditions

- The World database is running and reachable by the application.
- The `country`, `city` and `countrylanguage` tables are loaded.

## Success End Condition

The researcher is shown a country report that matches the figures held in the database.

## Failed End Condition

No report is produced and the researcher is told why (invalid input, no matching records, or the database is unavailable).

## Trigger

The researcher selects one of reports 1 from the menu, or passes the report number on the command line.

## Main Success Scenario

1. The researcher selects the report.
2. The system validates the input.
3. The system queries the World database using a parameterised statement.
4. The system orders the rows from the largest population to the smallest.
5. The system displays the report with the columns: Code, Name, Continent, Region, Population, Capital.

## Extensions

- **Database unavailable** – the system retries the connection, then reports the failure without exposing credentials.
- **No data returned** – the system reports that no records are available.

## Acceptance Criteria

- [ ] The report shows exactly these columns, in this order: Code, Name, Continent, Region, Population, Capital.
- [ ] Rows are ordered by population, largest first; rows with equal populations appear in a stable order.
- [ ] Every country in the database appears exactly once.
- [ ] The Capital column shows the capital city's name, or `N/A` when the country has none.
- [ ] Area names and N are bound as statement parameters; input is never concatenated into SQL.

## Example

```bash
docker compose run --rm app "1" "" "5"   # Report 1
```
