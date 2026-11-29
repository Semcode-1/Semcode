# Deployment Guide

How Semcode is built, published and deployed, and how to verify a deployment.

## 1. What is deployed

| Part | Image | Built from | Notes |
|---|---|---|---|
| Application | `ghcr.io/semcode-1/semcode` | `Dockerfile` | Java 17 JRE running `semcode.jar` as a non-root user |
| Database | built locally by Compose | `world-db/Dockerfile` | MySQL 8.0; imports `world-db/world.sql` the first time its volume is created |

`docker-compose.yml` runs the two together. The application starts only after the database health check confirms that the World schema is loaded and `semuser` can query it. MySQL is published on `127.0.0.1:3307` only, so it is not reachable from other machines.

## 2. Automated deployment (GitHub Actions)

The workflow **Java and Docker CI** (`.github/workflows/build.yml`) has two jobs.

**Build JAR and Docker image** runs on every push to `master`, `develop`, `release`, `release/**` and `feature/**`, and on every pull request into `master`, `develop` or a release branch:

1. Starts the MySQL World database with Compose and waits for it to be healthy.
2. Runs `mvn clean verify` (unit and integration tests).
3. Runs the packaged JAR against MySQL.
4. Builds the application image and runs it with MySQL through Compose.
5. On a push to `develop` only, publishes the image to GitHub Container Registry as `ghcr.io/semcode-1/semcode:<commit SHA>` and `:latest`.
6. Saves `semcode.jar` and the test reports as artifacts for 14 days.

**Deploy Semcode with MySQL** runs after a successful build on a push to `develop`:

1. Pulls the image that the build job just published for that commit.
2. Builds the World database image.
3. Starts both with Compose under a unique project name and requires the application to exit with code 0.
4. Prints the logs and removes the containers and database volume.

So a merge into `develop` is deployed and verified without manual steps. A failed report fails the job.

### Run any report from GitHub

**Actions → Java and Docker CI → Run workflow**, then enter the report number (1–32), a filter value if the report needs one, and N for top-N reports.

## 3. Manual deployment

On any machine with Docker and Compose v2:

```bash
git clone https://github.com/Semcode-1/Semcode.git
cd Semcode

# Use the published image instead of building from source
export SEMCODE_IMAGE=ghcr.io/semcode-1/semcode:latest
export DB_PASSWORD='choose-a-password'
export MYSQL_ROOT_PASSWORD='choose-another-password'

docker compose pull app
docker compose build mysql
docker compose up --no-build --detach --wait mysql
```

To deploy from source instead, leave `SEMCODE_IMAGE` unset and run `docker compose up --build --detach --wait mysql`.

Pulling from GitHub Container Registry may need `docker login ghcr.io` with a GitHub token that has the `read:packages` scope.

## 4. Verify the deployment

### Smoke-test the dataset

`scripts/smoke-test.sh` runs the queries in `scripts/smoke-test.sql` against the deployed database. It checks that the `country`, `city` and `countrylanguage` tables are completely loaded, consistent with each other, and hold the expected figures. It exits with a non-zero code if any check fails.

```bash
./scripts/smoke-test.sh
```

Result on 29 November 2026 (MySQL 8.0.46, `utf8mb4`):

```text
+--------------------------------------------------------------+------------+------------+--------+
| Check                                                        | Expected   | Actual     | Result |
+--------------------------------------------------------------+------------+------------+--------+
| country: row count                                           |        239 |        239 | PASS   |
| city: row count                                              |       4079 |       4079 | PASS   |
| countrylanguage: row count                                   |        984 |        984 | PASS   |
| country: continents                                          |          7 |          7 | PASS   |
| country: regions                                             |         25 |         25 | PASS   |
| country: world population                                    | 6078749450 | 6078749450 | PASS   |
| country: negative populations                                |          0 |          0 | PASS   |
| country: blank code, name, continent or region               |          0 |          0 | PASS   |
| country: largest population is China (1,277,558,000)         |          1 |          1 | PASS   |
| country: capitals that are missing or in another country     |          0 |          0 | PASS   |
| country: countries with no capital (uninhabited territories) |          7 |          7 | PASS   |
| country: capital of GBR is London                            |          1 |          1 | PASS   |
| city: cities whose country does not exist                    |          0 |          0 | PASS   |
| city: zero or negative populations                           |          0 |          0 | PASS   |
| city: blank names                                            |          0 |          0 | PASS   |
| city: combined population                                    | 1429559884 | 1429559884 | PASS   |
| city: largest is Mumbai (Bombay) (10,500,000)                |          1 |          1 | PASS   |
| city: cities in the United Kingdom                           |         81 |         81 | PASS   |
| city: accented names are stored correctly (São Paulo)        |          1 |          1 | PASS   |
| countrylanguage: rows whose country does not exist           |          0 |          0 | PASS   |
| countrylanguage: distinct languages                          |        458 |        458 | PASS   |
| countrylanguage: percentages outside 0-100                   |          0 |          0 | PASS   |
| countrylanguage: IsOfficial values other than T or F         |          0 |          0 | PASS   |
| countrylanguage: the five Report 32 languages are present    |          5 |          5 | PASS   |
| countrylanguage: Chinese speakers worldwide                  | 1191843539 | 1191843539 | PASS   |
+--------------------------------------------------------------+------------+------------+--------+
Smoke test passed: 25 of 25 checks
```

### Known quirks of the dataset

These are properties of the World dataset itself, not deployment faults. The smoke test does not fail on them.

| Observation | Count | Effect on reports |
|---|---|---|
| Countries with a population of 0 (uninhabited territories such as Antarctica) | 7 | Listed last in country reports |
| Countries with no cities | 7 | Absent from city reports; 0 city population in Reports 23–25 |
| Countries with no language rows | 6 | None |
| Cities with an empty district | 4 | District column is blank |
| Countries whose cities total more than the country population (Gibraltar, Cocos (Keeling) Islands, Singapore) | 3 | City population exceeds the country total in Report 25; see issue #115 |
| Countries whose language percentages total more than 100 | 2 | None |

### Run sample reports

```bash
docker compose run --rm app 1 "" 5                            # countries of the world
docker compose run --rm app 15 "United Kingdom" 5             # top 5 UK cities
docker compose run --rm app 32 "" 5                           # language report
```

Each should print `Successfully connected to the World database`, a header row and data rows, and exit with code 0. Report 15 should begin:

```text
Top 5 cities in United Kingdom by population:
Name | Country | District | Population
London | United Kingdom | England | 7285000
Birmingham | United Kingdom | England | 1013000
Glasgow | United Kingdom | Scotland | 619680
```

### Check the containers

```bash
docker compose ps        # mysql should be "healthy"
docker compose logs mysql --tail 20
```

## 5. Update, roll back and remove

| Task | Command |
|---|---|
| Deploy a newer build | `docker compose pull app` (or add `--build` when deploying from source) |
| Roll back | set `SEMCODE_IMAGE=ghcr.io/semcode-1/semcode:<earlier commit SHA>` and run `docker compose pull app` |
| Reset the database to a clean import | `docker compose down --volumes` then start again |
| Remove everything | `docker compose down --volumes --remove-orphans` |

The database is read-only reference data, so removing its volume loses nothing; it is re-imported on the next start.

See also the [Setup Guide](SETUP_GUIDE.md) and the [Testing Guide](TESTING_GUIDE.md).
