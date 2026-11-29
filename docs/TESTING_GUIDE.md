# Testing Guide

How Semcode is tested, how to run the tests, and how to add new ones.

## 1. Levels of testing

| Level | What it proves | Where | Needs a database |
|---|---|---|---|
| Unit tests | Each class behaves correctly on its own: row mapping, SQL parameters, input validation, error handling | `src/test/java/com/napier/sem/*Test.java` | No |
| Integration tests | The reports return the right figures from the real World database | `src/test/java/com/napier/sem/*IT.java` | Yes |
| Smoke test | A deployed database is complete and consistent | `scripts/smoke-test.sh` | Yes |
| End-to-end run | The packaged JAR and the Docker image print a report and exit with code 0 | GitHub Actions workflow | Yes |
| Manual acceptance | Report output matches figures calculated independently from the dataset | [Requirement Traceability Matrix](REQUIREMENTS_TRACEABILITY.md) | Yes |

Maven decides which tests run when from the class name: Surefire runs `*Test` classes in the `test` phase, and Failsafe runs `*IT` classes in the `integration-test` and `verify` phases.

## 2. Test classes

| Class | Type | Covers |
|---|---|---|
| `AppTest` | Unit | Command-line arguments, missing configuration, exit codes |
| `ReportParametersTest` | Unit | Validation of continent, region, country, district, city and N |
| `CountryRepositoryTest` | Unit | Country reports 1–6 |
| `CityRepositoryTest` | Unit | City reports 7–16 |
| `CapitalCityRepositoryTest` | Unit | Capital city reports 17–22 |
| `PopulationReportTest` | Unit | Population breakdown calculations and percentages |
| `AppIT` | Integration | One or more reports from each group, run through the application |
| `CityRepositoryIT` | Integration | City reports 7–16 against figures from the dataset |
| `PopulationRepositoryIT` | Integration | Population reports 23–31 |

The unit tests replace the JDBC `Connection`, `PreparedStatement` and `ResultSet` with small test doubles, so they run in milliseconds and need no database. For each report they cover normal results, an empty result, invalid N (zero or negative) and blank or missing area names.

The [Requirement Traceability Matrix](REQUIREMENTS_TRACEABILITY.md) lists the tests for each of the 32 requirements.

## 3. Run the tests

### Everything (as CI does)

Start the database, point the tests at it, and run the full build:

```bash
docker compose up --build --detach --wait mysql

export DB_URL='jdbc:mysql://127.0.0.1:3307/world?allowPublicKeyRetrieval=true&useSSL=false'
export DB_USER=semuser
export DB_PASSWORD=sempass

mvn --batch-mode --no-transfer-progress clean verify
```

`BUILD SUCCESS` means every unit and integration test passed and `target/semcode.jar` was built.

### Unit tests only (no database)

```bash
mvn --batch-mode test
```

### One class or one test

```bash
mvn test -Dtest=CityRepositoryTest
mvn test -Dtest='CityRepositoryTest#rejectsZeroOrNegativeLimitsBeforeQueryingTheDatabase'
mvn verify -Dit.test=CityRepositoryIT      # all unit tests, then this one integration class
```

### Without Java or Maven installed

Run Maven in a container that shares the host network so it can reach the database on port 3307:

```bash
docker run --rm --network host \
  -e DB_URL='jdbc:mysql://127.0.0.1:3307/world?allowPublicKeyRetrieval=true&useSSL=false' \
  -e DB_USER=semuser -e DB_PASSWORD=sempass \
  -v "$PWD":/work -w /work maven:3.9-eclipse-temurin-17 \
  mvn --batch-mode --no-transfer-progress clean verify
```

### Smoke test

```bash
./scripts/smoke-test.sh
```

This prints 25 checks across the `country`, `city` and `countrylanguage` tables and exits non-zero if any fails. The [Deployment Guide](DEPLOYMENT_GUIDE.md#4-verify-the-deployment) shows the expected output.

### Clean up

```bash
docker compose down --volumes --remove-orphans
```

## 4. Read the results

| Output | Location |
|---|---|
| Unit test reports | `target/surefire-reports/` |
| Integration test reports | `target/failsafe-reports/` |
| CI results | **Actions → Java and Docker CI** on GitHub; the `semcode-test-reports` artifact holds both report folders for 14 days |

A failing assertion names the test and shows the expected and actual values, for example:

```text
CityRepositoryIT.report10ListsTheCitiesOfACountryByNameOrCode number of cities ==> expected: <81> but was: <0>
```

## 5. Continuous integration

Every push to `master`, `develop`, `release`, `release/**` or `feature/**`, and every pull request into `master`, `develop` or a release branch, runs the whole suite on GitHub Actions against a fresh MySQL container. A pull request should not be merged until the **Build JAR and Docker image** check passes.

## 6. Add a test

1. **Choose the level.** Logic that does not need real data (validation, mapping, argument handling) belongs in a `*Test` class. A check that the figures are right belongs in an `*IT` class.
2. **Name it for the behaviour**, for example `rejectsZeroOrNegativeLimits` or `report15ReturnsTheTopNCitiesInACountry`.
3. **For a report method, cover four cases:** normal results, an empty result, an invalid N, and a blank or missing area name.
4. **In integration tests, assert figures from the dataset** (row counts, totals, the first rows) worked out separately from the code under test, not copied from its output.
5. **Run `mvn clean verify`** before opening the pull request, and add the test to the traceability matrix.

## 7. Report a defect

Record a failed test or wrong report as a GitHub issue using the bug report template, then follow the [defect workflow](DEFECT_WORKFLOW.md).

See also the [Setup Guide](SETUP_GUIDE.md) and the [Deployment Guide](DEPLOYMENT_GUIDE.md).
