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
- `scripts/` – Helper scripts: `run.sh` starts the full environment and `smoke-test.sh` verifies a deployed database.
- `src/main/java/` – Java application source code.
- `src/test/java/` – JUnit 5 unit and database integration test suites.
- `use-cases/` – Use-case specifications for the 32 requirements.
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

This section is a quick start. The full instructions are in the guides:

- [Setup Guide](docs/SETUP_GUIDE.md) – install, configure and run on your own machine, with troubleshooting.
- [Deployment Guide](docs/DEPLOYMENT_GUIDE.md) – how the application is built, published, deployed and verified.
- [Testing Guide](docs/TESTING_GUIDE.md) – test levels, how to run them and how to add tests.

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

If a report needs an area and `FILTER_VALUE` is blank, the application uses a default instead of failing and says so in its log. Set an environment variable on the `app` service (or in the shell when running the JAR) to change a default:

| Reports | Area | Default | Environment variable |
|---|---|---|---|
| 2, 5, 8, 13, 18, 21, 27 | Continent | Europe | `DEFAULT_CONTINENT` |
| 3, 6, 9, 14, 19, 22, 28 | Region | Caribbean | `DEFAULT_REGION` |
| 10, 15, 29 | Country | United Kingdom | `DEFAULT_COUNTRY` |
| 11, 16, 30 | District | England | `DEFAULT_DISTRICT` |
| 31 | City | Edinburgh | `DEFAULT_CITY` |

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

The Maven verification process checks that the project compiles and passes both the unit tests (`AppTest`, `ReportParametersTest`, `CountryRepositoryTest`, `CityRepositoryTest`, `CapitalCityRepositoryTest`, `PopulationReportTest`) and the live database integration tests (`AppIT`, `CityRepositoryIT`, `PopulationRepositoryIT`). See the [Testing Guide](docs/TESTING_GUIDE.md).

A deployed database can be checked with `./scripts/smoke-test.sh`, which runs 25 integrity checks across the `country`, `city` and `countrylanguage` tables. The results are recorded in the [Deployment Guide](docs/DEPLOYMENT_GUIDE.md#4-verify-the-deployment).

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

## Releases
T
he project has published the following releases:

| Version | Release Date |
|---|---|
| [v1.0.0](https://github.com/Semcode-1/Semcode/releases/tag/v1.0.0) | 13 October 2026 |
| [v1.1.0](https://github.com/Semcode-1/Semcode/releases/tag/v1.1.0) | 14 October 2026 |
| [v1.2.0](https://github.com/Semcode-1/Semcode/releases/tag/v1.2.0) | 26 November 2026 |
| [v1.3.0](https://github.com/Semcode-1/Semcode/releases/tag/v1.3.0) | 29 November 2026 |
| [v1.4.0](https://github.com/Semcode-1/Semcode/releases/tag/V1.4.0) | 1 December 2026 |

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
- **Verification Method:** Automated JUnit 5 unit and integration tests (see the [Testing Guide](docs/TESTING_GUIDE.md)) and interactive/CLI execution via Docker Compose.
- **Use Cases:** [10 use-case specifications](use-cases/README.md) covering all 32 requirements, with acceptance criteria.
- **UML:** [use-case diagram](docs/UML/use-case-diagram.png), [class diagram](docs/UML/class-diagram.png) and [behavioural diagram](docs/UML/behavioural-diagram.png). The editable draw.io sources (`.drawio`) are alongside each image in `docs/UML/`.
- **Traceability:** the [Requirement Traceability Matrix](docs/REQUIREMENTS_TRACEABILITY.md) links each requirement to its user story, use case, code, tests and screenshot.
- **Screenshots:** each row below links to the report's output in `docs/Evidence/`. Reports 1–16 are terminal screenshots; reports 17–32 are images of the command and its captured output.

| Requirement ID | Requirement Name | Met (Yes/No) | Implementation | Screenshot |
|---|---|---|---|---|
| 1 | All the countries in the world organised by largest population to smallest | Yes | `CountryRepository.allByPopulation()` / Menu Option `1` | [Report 1](docs/Evidence/report-1.png) |
| 2 | All the countries in a continent organised by largest population to smallest | Yes | `CountryRepository.allByContinent()` / Menu Option `2` | [Report 2](docs/Evidence/report-2.png) |
| 3 | All the countries in a region organised by largest population to smallest | Yes | `CountryRepository.allByRegion()` / Menu Option `3` | [Report 3](docs/Evidence/report-3.png) |
| 4 | The top N populated countries in the world where N is provided by the user | Yes | `CountryRepository.mostPopulous()` / Menu Option `4` | [Report 4](docs/Evidence/report-4.png) |
| 5 | The top N populated countries in a continent where N is provided by the user | Yes | `CountryRepository.mostPopulousByContinent()` / Menu Option `5` | [Report 5](docs/Evidence/report-5.png) |
| 6 | The top N populated countries in a region where N is provided by the user | Yes | `CountryRepository.mostPopulousByRegion()` / Menu Option `6` | [Report 6](docs/Evidence/report-6.png) |
| 7 | All the cities in the world organised by largest population to smallest | Yes | `CityRepository.allByPopulation()` / Menu Option `7` | [Report 7](docs/Evidence/report-7.png) |
| 8 | All the cities in a continent organised by largest population to smallest | Yes | `CityRepository.allByContinent()` / Menu Option `8` | [Report 8](docs/Evidence/report-8.png) |
| 9 | All the cities in a region organised by largest population to smallest | Yes | `CityRepository.allByRegion()` / Menu Option `9` | [Report 9](docs/Evidence/report-9.png) |
| 10 | All the cities in a country organised by largest population to smallest | Yes | `CityRepository.allByCountry()` / Menu Option `10` | [Report 10](docs/Evidence/report-10.png) |
| 11 | All the cities in a district organised by largest population to smallest | Yes | `CityRepository.allByDistrict()` / Menu Option `11` | [Report 11](docs/Evidence/report-11.png) |
| 12 | The top N populated cities in the world where N is provided by the user | Yes | `CityRepository.mostPopulous()` / Menu Option `12` | [Report 12](docs/Evidence/report-12.png) |
| 13 | The top N populated cities in a continent where N is provided by the user | Yes | `CityRepository.mostPopulousByContinent()` / Menu Option `13` | [Report 13](docs/Evidence/report-13.png) |
| 14 | The top N populated cities in a region where N is provided by the user | Yes | `CityRepository.mostPopulousByRegion()` / Menu Option `14` | [Report 14](docs/Evidence/report-14.png) |
| 15 | The top N populated cities in a country where N is provided by the user | Yes | `CityRepository.mostPopulousByCountry()` / Menu Option `15` | [Report 15](docs/Evidence/report-15.png) |
| 16 | The top N populated cities in a district where N is provided by the user | Yes | `CityRepository.mostPopulousByDistrict()` / Menu Option `16` | [Report 16](docs/Evidence/report-16.png) |
| 17 | All the capital cities in the world organised by largest population to smallest | Yes | `CapitalCityRepository.allByPopulation()` / Menu Option `17` | [Report 17](docs/Evidence/report-17.png) |
| 18 | All the capital cities in a continent organised by largest population to smallest | Yes | `CapitalCityRepository.allByContinent()` / Menu Option `18` | [Report 18](docs/Evidence/report-18.png) |
| 19 | All the capital cities in a region organised by largest population to smallest | Yes | `CapitalCityRepository.allByRegion()` / Menu Option `19` | [Report 19](docs/Evidence/report-19.png) |
| 20 | The top N populated capital cities in the world where N is provided by the user | Yes | `CapitalCityRepository.mostPopulous()` / Menu Option `20` | [Report 20](docs/Evidence/report-20.png) |
| 21 | The top N populated capital cities in a continent where N is provided by the user | Yes | `CapitalCityRepository.mostPopulousByContinent()` / Menu Option `21` | [Report 21](docs/Evidence/report-21.png) |
| 22 | The top N populated capital cities in a region where N is provided by the user | Yes | `CapitalCityRepository.mostPopulousByRegion()` / Menu Option `22` | [Report 22](docs/Evidence/report-22.png) |
| 23 | The population of people, people living in cities, and people not living in cities in each continent | Yes | `PopulationRepository.breakdownByContinent()` / Menu Option `23` | [Report 23](docs/Evidence/report-23.png) |
| 24 | The population of people, people living in cities, and people not living in cities in each region | Yes | `PopulationRepository.breakdownByRegion()` / Menu Option `24` | [Report 24](docs/Evidence/report-24.png) |
| 25 | The population of people, people living in cities, and people not living in cities in each country | Yes | `PopulationRepository.breakdownByCountry()` / Menu Option `25` | [Report 25](docs/Evidence/report-25.png) |
| 26 | The population of the world | Yes | `PopulationRepository.worldPopulation()` / Menu Option `26` | [Report 26](docs/Evidence/report-26.png) |
| 27 | The population of a continent | Yes | `PopulationRepository.continentPopulation()` / Menu Option `27` | [Report 27](docs/Evidence/report-27.png) |
| 28 | The population of a region | Yes | `PopulationRepository.regionPopulation()` / Menu Option `28` | [Report 28](docs/Evidence/report-28.png) |
| 29 | The population of a country | Yes | `PopulationRepository.countryPopulation()` / Menu Option `29` | [Report 29](docs/Evidence/report-29.png) |
| 30 | The population of a district | Yes | `PopulationRepository.districtPopulation()` / Menu Option `30` | [Report 30](docs/Evidence/report-30.png) |
| 31 | The population of a city | Yes | `PopulationRepository.cityPopulation()` / Menu Option `31` | [Report 31](docs/Evidence/report-31.png) |
| 32 | The number of people who speak Chinese, English, Hindi, Spanish and Arabic, from greatest to smallest, including the percentage of the world population | Yes | `LanguageRepository.majorLanguages()` / Menu Option `32` | [Report 32](docs/Evidence/report-32.png) |
