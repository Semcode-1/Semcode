# Use Case 2: Countries by Continent or Region

| | |
|---|---|
| **Requirements covered** | R2, R3 |
| **Reports (menu options)** | 2, 3 |
| **User story** | #29 |
| **Primary actor** | Policy Analyst |
| **Scope** | Population reporting system |
| **Level** | Primary task |
| **Schedule** | Release 1.0 |

## Goal in Context

As a policy analyst I want to view all countries in a continent or region organised by population size so that I can compare population distribution across different areas.

## Reports in This Use Case

| Requirement | Report | Input | Implemented by |
|---|---|---|---|
| R2 | All the countries in a continent organised by largest population to smallest | continent | `CountryRepository.allByContinent()` |
| R3 | All the countries in a region organised by largest population to smallest | region | `CountryRepository.allByRegion()` |

## Preconditions

- The World database is running and reachable by the application.
- The `country`, `city` and `countrylanguage` tables are loaded.
- The policy analyst knows the name of the area to report on.

## Success End Condition

The policy analyst is shown a country report that matches the figures held in the database.

## Failed End Condition

No report is produced and the policy analyst is told why (invalid input, no matching records, or the database is unavailable).

## Trigger

The policy analyst selects one of reports 2–3 from the menu, or passes the report number on the command line.

## Main Success Scenario

1. The policy analyst selects the report.
2. The system asks for the area where the report needs one (continent or region); the policy analyst enters it.
3. The system validates the input.
4. The system queries the World database using a parameterised statement.
5. The system orders the rows from the largest population to the smallest.
6. The system displays the report with the columns: Code, Name, Continent, Region, Population, Capital.

## Extensions

- **Blank area name** – the system rejects the input with a message and no query is run.
- **Area not found** – the system reports that no records are available.
- **Database unavailable** – the system retries the connection, then reports the failure without exposing credentials.

## Acceptance Criteria

- [ ] The report shows exactly these columns, in this order: Code, Name, Continent, Region, Population, Capital.
- [ ] Rows are ordered by population, largest first; rows with equal populations appear in a stable order.
- [ ] Every row belongs to the area requested and no row from the area is missing.
- [ ] The Capital column shows the capital city's name, or `N/A` when the country has none.
- [ ] Area names and N are bound as statement parameters; input is never concatenated into SQL.

## Example

```bash
docker compose run --rm app "2" "Asia" "5"   # Report 2
docker compose run --rm app "3" "Caribbean" "5"   # Report 3
```
