# Setup Guide

How to get Semcode running on your own machine, from a fresh clone to a printed report.

## 1. What you need

| Tool | Version | Needed for |
|---|---|---|
| Git | any recent | cloning the repository |
| Docker Engine or Docker Desktop, with Docker Compose v2 | 24 or later | running the database and the application |
| JDK (Temurin) | 17 | only if you build or run outside Docker |
| Apache Maven | 3.9 or later | only if you build or run outside Docker |

Docker alone is enough to run every report. Java and Maven are only needed to build and test on the host.

## 2. Get the code

```bash
git clone https://github.com/Semcode-1/Semcode.git
cd Semcode
git switch develop
```

`master` holds the released version; `develop` holds the latest integrated work.

## 3. Run with Docker (recommended)

Build both images, start MySQL, wait for the World database to load, and run the application once:

```bash
docker compose up --build --abort-on-container-exit --exit-code-from app
```

`scripts/run.sh` runs the same command. The first start takes about a minute while MySQL imports `world-db/world.sql`.

### Choose a report interactively

```bash
docker compose run --rm app
```

Enter a report number from 1 to 32 at the prompt, then the area name or N if the report asks for one.

### Run one report directly

Set `REPORT_NUMBER` (1–32), and `FILTER_VALUE` and `TOP_N` where the report needs them:

```bash
# Report 15: the top 5 cities in the United Kingdom
REPORT_NUMBER=15 FILTER_VALUE="United Kingdom" TOP_N=5 \
  docker compose up --no-build --abort-on-container-exit --exit-code-from app
```

PowerShell:

```powershell
$env:REPORT_NUMBER="15"; $env:FILTER_VALUE="United Kingdom"; $env:TOP_N="5"
docker compose up --no-build --abort-on-container-exit --exit-code-from app
```

| Reports | `FILTER_VALUE` | `TOP_N` |
|---|---|---|
| 1, 7, 17, 23–26, 32 | not used | not used |
| 2, 8, 18, 27 | continent, e.g. `Europe` | not used |
| 3, 9, 19, 28 | region, e.g. `Caribbean` | not used |
| 10, 29 | country name or code, e.g. `United Kingdom` or `GBR` | not used |
| 11, 30 | district, e.g. `England` | not used |
| 31 | city, e.g. `Edinburgh` | not used |
| 4, 12, 20 | not used | N |
| 5, 13, 21 | continent | N |
| 6, 14, 22 | region | N |
| 15 | country name or code | N |
| 16 | district | N |

For a report that uses neither a filter nor N (1, 7, 17, 23–26, 32), still set `TOP_N` to any number, for example `REPORT_NUMBER=7 TOP_N=5`. With `REPORT_NUMBER` alone the application currently treats the value as N for Report 4 (tracked with issue #118).

### Stop and clean up

```bash
docker compose down --volumes --remove-orphans
```

`--volumes` deletes the database volume, so the next start re-imports a clean World database.

## 4. Run without Docker (Maven and Java)

The application still needs a MySQL World database. The simplest way is to start only the database container, which is published on `127.0.0.1:3307`:

```bash
docker compose up --build --detach --wait mysql
```

Tell the application where the database is:

```bash
export DB_URL='jdbc:mysql://127.0.0.1:3307/world?allowPublicKeyRetrieval=true&useSSL=false'
export DB_USER=semuser
export DB_PASSWORD=sempass
```

Build, test and run:

```bash
mvn --batch-mode --no-transfer-progress clean verify
java -jar target/semcode.jar                      # interactive menu
java -jar target/semcode.jar 15 "United Kingdom" 5   # one report
```

## 5. Configuration

| Variable | Used by | Default | Purpose |
|---|---|---|---|
| `DB_URL` | application | set by Compose | JDBC URL of the World database |
| `DB_USER` | application | `semuser` | database user |
| `DB_PASSWORD` | application, MySQL | `sempass` | password for `semuser` |
| `MYSQL_ROOT_PASSWORD` | MySQL | `rootpass` | MySQL root password |
| `REPORT_NUMBER`, `FILTER_VALUE`, `TOP_N` | Compose | empty | report to run directly |
| `SEMCODE_IMAGE` | Compose | `semcode:local` | application image to run |

The defaults are for local development only. Set your own `DB_PASSWORD` and `MYSQL_ROOT_PASSWORD` anywhere the database is reachable by others.

## 6. Troubleshooting

| Symptom | Cause and fix |
|---|---|
| `port is already allocated` for 3307 | Another program uses the port. Stop it, or run `docker compose down` in the other copy of the project. |
| `MySQL connection attempt N failed. Retrying...` repeated, then exit | MySQL is not ready or the credentials are wrong. The application retries 10 times, 3 seconds apart. Check `docker compose logs mysql`. |
| `Access denied for user 'semuser'` after changing `DB_PASSWORD` | The old password is stored in the database volume. Run `docker compose down --volumes` and start again. |
| `Configuration error: … must not be empty` | The chosen report needs a `FILTER_VALUE` (see the table above). |
| `DB_URL must be configured` | The application or the tests were started outside Compose without the database settings. Export the three `DB_*` variables from section 4 first. |
| `Database report failed (SQL state null)` | The report found no rows, usually because the area name is misspelt. Check the `FILTER_VALUE`. |
| Report shows old code after a change | Add `--build` to the `docker compose up` command. |

See also the [Deployment Guide](DEPLOYMENT_GUIDE.md) and the [Testing Guide](TESTING_GUIDE.md).
