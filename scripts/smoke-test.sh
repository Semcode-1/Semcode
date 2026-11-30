#!/bin/sh
# Runs scripts/smoke-test.sql against the Compose MySQL service and fails if any
# check fails. Start the database first:  docker compose up --build --detach --wait mysql
set -eu
cd "$(dirname "$0")/.."

output=$(docker compose exec -T mysql sh -c \
    'MYSQL_PWD="$MYSQL_PASSWORD" mysql --protocol=TCP -h127.0.0.1 -u"$MYSQL_USER" --default-character-set=utf8mb4 --table world' \
    < scripts/smoke-test.sql)

printf '%s\n' "$output"

total=$(printf '%s\n' "$output" | grep -c -E '\| (PASS|FAIL) +\|$' || true)
failed=$(printf '%s\n' "$output" | grep -c -E '\| FAIL +\|$' || true)

if [ "$total" -eq 0 ]; then
    echo "Smoke test produced no results" >&2
    exit 1
fi
if [ "$failed" -ne 0 ]; then
    echo "Smoke test FAILED: $failed of $total checks failed" >&2
    exit 1
fi
echo "Smoke test passed: $total of $total checks"
