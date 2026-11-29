# Semcode – Population Reporting System

[![Master Build](https://github.com/Semcode-1/Semcode/actions/workflows/build.yml/badge.svg?branch=master)](https://github.com/Semcode-1/Semcode/actions/workflows/build.yml)
[![Develop Build](https://github.com/Semcode-1/Semcode/actions/workflows/build.yml/badge.svg?branch=develop)](https://github.com/Semcode-1/Semcode/actions/workflows/build.yml)
[![Test Coverage](https://github.com/Semcode-1/Semcode/raw/master/.github/badges/jacoco.svg)](https://github.com/Semcode-1/Semcode/actions/workflows/build.yml)
[![Latest Release](https://img.shields.io/github/v/release/Semcode-1/Semcode)](https://github.com/Semcode-1/Semcode/releases/latest)
[![License](https://img.shields.io/github/license/Semcode-1/Semcode)](https://github.com/Semcode-1/Semcode/blob/master/LICENSE)


## Project Overview

Semcode is a collaborative DevOps coursework project for SET09803. The project develops a Population Reporting System using the MySQL World database. It demonstrates software development, version control, continuous integration, containerisation, documentation and release management.

## Repository Structure

- `.github/workflows/` – GitHub Actions workflows for continuous integration.
- `docs/` – Project documentation and supporting evidence.
- `src/main/java/` – Java application source code.
- `src/test/java/` – JUnit 5 unit and database integration test suites.
- `use-cases/` – Use-case documentation and diagrams.
- `world-db/` – Database resources and SQL initialisation scripts.
- `Dockerfile` – Docker image configuration.
- `docker-compose.yml` – Multi-container orchestration for the Java app and MySQL World database.
- `pom.xml` – Maven project configuration.

## Branching Strategy and Gitflow

The project follows a Gitflow-inspired branching strategy:

- **master** – Main branch containing the approved project version and releases.
- **develop** – Integration branch for ongoing development.
- **feature/*** – Branches used to develop individual features before merging into develop.
- **release/*** – Branches used to prepare and verify a release before merging into master.
- **hotfix/*** – Branches intended for urgent fixes to the released version.

### Development Workflow

1. Create a feature branch from `develop`.
2. Complete and commit the feature changes.
3. Open a pull request into `develop`.
4. Review and integrate the changes.
5. Prepare a release branch when the project is ready.
6. Merge the approved release into `master`.
7. Publish the release with a version tag.

## Build and Run (Local Docker & Maven Setup)

### Prerequisites

- Docker Desktop / Docker Engine with Docker Compose v2
- Java Development Kit (JDK) 17 *(optional if running via Docker)*
- Apache Maven 3.9 or later *(optional if running via Docker)*

### 1. Run the Full Docker Environment (Recommended)

Build and start both the MySQL World database container and the Java reporting application together:

```bash
docker compose up --build --abort-on-container-exit --exit-code-from app
```

### 2. Run the Interactive 32-Report Menu in Docker

Launch the application interactively so any team member can choose from reports `1`–`32` at the prompt:

```bash
docker compose run --rm app
```

### 3. Run a Specific Report Directly via Docker Compose

Pass `REPORT_NUMBER` (`1`–`32`), optional `FILTER_VALUE`, and optional `TOP_N` environment variables:

```bash
# Example: Report 15 (Top 5 populated cities in the United Kingdom)
REPORT_NUMBER=15 FILTER_VALUE="United Kingdom" TOP_N=5 docker compose up --no-build --abort-on-container-exit --exit-code-from app
```

*(PowerShell equivalent:)*
```powershell
$env:REPORT_NUMBER="15"; $env:FILTER_VALUE="United Kingdom"; $env:TOP_N="5"; docker compose up --no-build --abort-on-container-exit --exit-code-from app
```

### 4. Stop and Clean Up Docker Containers

```bash
docker compose down --volumes --remove-orphans
```

### 5. Build and Run Locally Without Docker (Maven & Java)

Build the executable JAR and run all unit (`*Test`) and integration (`*IT`) tests:

```bash
mvn --batch-mode --no-transfer-progress clean verify
```

Run the packaged JAR directly (requires `DB_URL`, `DB_USER`, and `DB_PASSWORD` environment variables):

```bash
java -jar target/semcode.jar
```

Build a standalone Docker image:

```bash
docker build --tag semcode:local .
```

## Continuous Integration – GitHub Actions

The project uses GitHub Actions to automate the build, testing, and deployment verification process.

The workflow is named **Java and Docker CI** and is located at:

`.github/workflows/build.yml`

The workflow includes:

- Checking out the repository.
- Setting up Java 17.
- Starting and health-checking the MySQL World database container.
- Running the Maven verification build (`mvn clean verify` including JUnit 5 unit and integration tests).
- Running the packaged Java application against MySQL.
- Supporting on-demand report generation via `workflow_dispatch` inputs (`report_number`, `filter_value`, `top_n`).
- Building the Docker image and verifying containerised execution via Docker Compose.
- Saving the build artifact and test reports for 14 days.

### Testing

The Maven verification process checks that the project compiles and passes both unit tests (`AppTest`, `PopulationReportTest`, `ReportParametersTest`) and live database integration tests (`AppIT`, `PopulationRepositoryIT`).

`AppIntegrationTest` also runs every report through the existing selector, checks
the interactive menu and validates error handling. `LanguageRepositoryIT` checks
all five language totals and world percentages using independent calculations from
the raw MySQL data, including rounding, non-official languages and large totals.
These integration tests run during `mvn clean verify`, after the database is ready;
`mvn test` runs the unit tests only.

JaCoCo 0.8.13 collects both test phases into `target/site/jacoco/index.html`.
The build requires at least **80% line coverage and 70% branch coverage**, without
excluding production classes. GitHub Actions saves the HTML, XML and CSV reports
and generated badges in the **jacoco-coverage-report** artifact, and uploads the
combined XML report to Codecov using GitHub OIDC authentication. The same workflow
applies on `develop` and `master` once this change is merged into each branch.

### Verify Report 32

The interactive menu is unchanged: select **32** for the five-language report.
To run it directly from the project directory:

```bash
REPORT_NUMBER=32 TOP_N=5 docker compose up --build --abort-on-container-exit --exit-code-from app
mkdir -p target
docker compose logs --no-color --no-log-prefix app > target/report-32-compose.txt
./scripts/verify-language-report.sh target/report-32-compose.txt
```

The check compares all five rows, speaker totals, percentages and order with the
historical World dataset. It prints `PASS` only when the output matches. CI runs
this check against both the packaged JAR and the Compose application, and stores
the output in **report-execution-evidence**. A menu-only run does not pass.
Other manual workflow selections remain available through the existing report,
filter and Top N inputs.

## Releases

The project has published the following releases:

| Version | Release Date |
|---|---|
| [v1.0.0](https://github.com/Semcode-1/Semcode/releases/tag/v1.0.0) | 13 October 2026 |
| [v1.1.0](https://github.com/Semcode-1/Semcode/releases/tag/v1.1.0) | 14 October 2026 |
| [v1.2.0](https://github.com/Semcode-1/Semcode/releases/tag/v1.2.0) | 26 November 2026 |

See the [GitHub Releases page](https://github.com/Semcode-1/Semcode/releases) for release details.

## Team Collaboration & Sprint 4 Burndown

The project uses GitHub Issues, Pull Requests, and project boards to track sprint tasks, code reviews, and team contributions.

### Sprint 4 Burndown & Deployment Demo Tracking

| Sprint Milestone | Planned Story Points | Remaining Story Points | Status |
|---|---|---|---|
| Sprint 4 Kickoff (Backlog Refinement) | 34 | 34 | Completed |
| Country & City Reports (Reports 1–16) | 12 | 22 | Completed |
| Capital & Population Breakdowns (Reports 17–31) | 10 | 12 | Completed |
| Language Report & Interactive Menu (Report 32 + CLI) | 6 | 6 | Completed |
| Integration Testing, Docker Compose & README Docs | 6 | 0 | Completed |

## Documentation Maintenance

This README provides an overview of the project, its repository structure, branching strategy, local Docker and Maven setup instructions, continuous integration workflow, sprint tracking, and releases. It should be updated when significant project features, workflows, or release information change.

## Coursework and Functional Requirements

The system requirements are based on the **32 functional requirements** specified for the coursework.

- **Requirements Implemented:** 32 / 32 (**100%**)
- **Verification Method:** Automated JUnit 5 integration tests (`AppIT`, `PopulationRepositoryIT`) and interactive/CLI execution via Docker Compose.

| Requirement ID | Requirement Name | Met (Yes/No) | Evidence |
|---|---|---|---|
| 1 | All countries in the world organised by largest population to smallest | Yes | `CountryRepository.allByPopulation()` / Menu Option `1` |
| 2 | All countries in a continent organised by largest population to smallest | Yes | `CountryRepository.allByContinent()` / Menu Option `2` |
| 3 | All countries in a region organised by largest population to smallest | Yes | `CountryRepository.allByRegion()` / Menu Option `3` |
| 4 | Top N populated countries in the world where N is provided by the user | Yes | `CountryRepository.mostPopulous()` / Menu Option `4` |
| 5 | Top N populated countries in a continent where N is provided by the user | Yes | `CountryRepository.mostPopulousByContinent()` / Menu Option `5` |
| 6 | Top N populated countries in a region where N is provided by the user | Yes | `CountryRepository.mostPopulousByRegion()` / Menu Option `6` |
| 7 | All cities in the world organised by largest population to smallest | Yes | `CityRepository.allByPopulation()` / Menu Option `7` |
| 8 | All cities in a continent organised by largest population to smallest | Yes | `CityRepository.allByContinent()` / Menu Option `8` |
| 9 | All cities in a region organised by largest population to smallest | Yes | `CityRepository.allByRegion()` / Menu Option `9` |
| 10 | All cities in a country organised by largest population to smallest | Yes | `CityRepository.allByCountry()` / Menu Option `10` |
| 11 | All cities in a district organised by largest population to smallest | Yes | `CityRepository.allByDistrict()` / Menu Option `11` |
| 12 | Top N populated cities in the world where N is provided by the user | Yes | `CityRepository.mostPopulous()` / Menu Option `12` |
| 13 | Top N populated cities in a continent where N is provided by the user | Yes | `CityRepository.mostPopulousByContinent()` / Menu Option `13` |
| 14 | Top N populated cities in a region where N is provided by the user | Yes | `CityRepository.mostPopulousByRegion()` / Menu Option `14` |
| 15 | Top N populated cities in a country where N is provided by the user | Yes | `CityRepository.mostPopulousByCountry()` / Menu Option `15` |
| 16 | Top N populated cities in a district where N is provided by the user | Yes | `CityRepository.mostPopulousByDistrict()` / Menu Option `16` |
| 17 | All capital cities in the world organised by largest population to smallest | Yes | CapitalCityRepository.allByPopulation() / Menu Option 17 |
| 18 | All capital cities in a continent organised by largest population to smallest | Yes | CapitalCityRepository.allByContinent() / Menu Option 18 |
| 19 | All capital cities in a region organised by largest population to smallest | Yes | CapitalCityRepository.allByRegion() / Menu Option 19 |
| 20 | Top N populated capital cities in the world where N is provided by the user | Yes | CapitalCityRepository.mostPopulous() / Menu Option 20 |
| 21 | Top N populated capital cities in a continent where N is provided by the user | Yes | CapitalCityRepository.mostPopulousByContinent() / Menu Option 21 |
| 22 | Top N populated capital cities in a region where N is provided by the user | Yes | CapitalCityRepository.mostPopulousByRegion() / Menu Option 22 |
| 23 | Population breakdown per continent (total, in cities with %, not in cities with %) | Yes | PopulationRepository.breakdownByContinent() / Menu Option 23 |
| 24 | Population breakdown per region (total, in cities with %, not in cities with %) | Yes | PopulationRepository.breakdownByRegion() / Menu Option 24 |
| 25 | Population breakdown per country (total, in cities with %, not in cities with %) | Yes | PopulationRepository.breakdownByCountry() / Menu Option 25 |
| 26 | The population of the world | Yes | PopulationRepository.worldPopulation() / Menu Option 26 |
| 27 | The population of a continent | Yes | PopulationRepository.continentPopulation() / Menu Option 27 |
| 28 | The population of a region | Yes | PopulationRepository.regionPopulation() / Menu Option 28 |
| 29 | The population of a country | Yes | PopulationRepository.countryPopulation() / Menu Option 29 |
| 30 | The population of a district | Yes | PopulationRepository.districtPopulation() / Menu Option 30 |
| 31 | The population of a city | Yes | PopulationRepository.cityPopulation() / Menu Option 31 |
| 32 | Number of speakers for Chinese, English, Hindi, Spanish, and Arabic (ordered descending with % of world population) | Yes | LanguageRepository.majorLanguages() / Menu Option 32 |
