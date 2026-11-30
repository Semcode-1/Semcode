# Use Case 8: Language Speakers

| | |
|---|---|
| **Requirements covered** | R32 |
| **Reports (menu options)** | 32 |
| **User story** | #35 |
| **Primary actor** | Linguist |
| **Scope** | Population reporting system |
| **Level** | Primary task |
| **Schedule** | Release 1.0 |

## Goal in Context

As a linguist I want to know how many people speak Chinese, English, Hindi, Spanish and Arabic, including their percentage of the world population, so that I can assess language prevalence globally.

## Reports in This Use Case

| Requirement | Report | Input | Implemented by |
|---|---|---|---|
| R32 | The number of people who speak Chinese, English, Hindi, Spanish and Arabic, from greatest to smallest, including the percentage of the world population | none | `LanguageRepository.majorLanguages()` |

## Preconditions

- The World database is running and reachable by the application.
- The `country`, `city` and `countrylanguage` tables are loaded.

## Success End Condition

The linguist is shown the language report that matches the figures held in the database.

## Failed End Condition

No report is produced and the linguist is told why (invalid input, no matching records, or the database is unavailable).

## Trigger

The linguist selects one of reports 32 from the menu, or passes the report number on the command line.

## Main Success Scenario

1. The linguist selects the report.
2. The system validates the input.
3. The system queries the World database using a parameterised statement.
4. The system calculates each language's share of the world population.
5. The system displays the report with the columns: Language, Speakers, % of World Population.

## Extensions

- **Database unavailable** – the system retries the connection, then reports the failure without exposing credentials.
- **No data returned** – the system reports that no records are available.

## Acceptance Criteria

- [ ] The report shows exactly these columns, in this order: Language, Speakers, % of World Population.
- [ ] Exactly five rows are shown: Chinese, English, Hindi, Spanish and Arabic.
- [ ] Rows are ordered from the greatest number of speakers to the smallest.
- [ ] Each percentage is the number of speakers divided by the world population, to two decimal places.
- [ ] Area names and N are bound as statement parameters; input is never concatenated into SQL.

## Example

```bash
docker compose run --rm app "32" "" "5"   # Report 32
```
