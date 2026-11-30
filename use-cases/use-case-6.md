# Use Case 6: Population Breakdown

| | |
|---|---|
| **Requirements covered** | R23, R24, R25 |
| **Reports (menu options)** | 23, 24, 25 |
| **User story** | #33 |
| **Primary actor** | Statistician |
| **Scope** | Population reporting system |
| **Level** | Primary task |
| **Schedule** | Release 1.0 |

## Goal in Context

As a statistician I want to see the population living in cities and not living in cities for each continent, region and country so that I can measure urbanisation levels.

## Reports in This Use Case

| Requirement | Report | Input | Implemented by |
|---|---|---|---|
| R23 | The population of people, people living in cities, and people not living in cities in each continent | none | `PopulationRepository.breakdownByContinent()` |
| R24 | The population of people, people living in cities, and people not living in cities in each region | none | `PopulationRepository.breakdownByRegion()` |
| R25 | The population of people, people living in cities, and people not living in cities in each country | none | `PopulationRepository.breakdownByCountry()` |

## Preconditions

- The World database is running and reachable by the application.
- The `country`, `city` and `countrylanguage` tables are loaded.

## Success End Condition

The statistician is shown a population breakdown that matches the figures held in the database.

## Failed End Condition

No report is produced and the statistician is told why (invalid input, no matching records, or the database is unavailable).

## Trigger

The statistician selects one of reports 23–25 from the menu, or passes the report number on the command line.

## Main Success Scenario

1. The statistician selects the report.
2. The system validates the input.
3. The system queries the World database using a parameterised statement.
4. The system calculates the city and non-city populations and their percentages for each row.
5. The system displays the report with the columns: Name, Total Population, In Cities, In Cities (%), Not In Cities, Not In Cities (%).

## Extensions

- **Database unavailable** – the system retries the connection, then reports the failure without exposing credentials.
- **No data returned** – the system reports that no records are available.

## Acceptance Criteria

- [ ] The report shows exactly these columns, in this order: Name, Total Population, In Cities, In Cities (%), Not In Cities, Not In Cities (%).
- [ ] There is one row for every continent (R23), region (R24) or country (R25) in the database.
- [ ] In Cities + Not In Cities equals Total Population on every row.
- [ ] The two percentages are shown to two decimal places and add up to 100% (0.00% for both when the total population is zero).
- [ ] Totals larger than 2,147,483,647 are reported without overflow.
- [ ] Area names and N are bound as statement parameters; input is never concatenated into SQL.

## Example

```bash
docker compose run --rm app "23" "" "5"   # Report 23
docker compose run --rm app "24" "" "5"   # Report 24
docker compose run --rm app "25" "" "5"   # Report 25
```
