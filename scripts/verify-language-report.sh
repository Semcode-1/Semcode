#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
report=${1:-target/report-32-compose.txt}
grep -Fxq 'Major Languages Report:' "$report"
grep -Fxq 'Language | Speakers | % of World Population' "$report"
actual=$(mktemp)
trap 'rm -f "$actual"' EXIT HUP INT TERM
# Compare all data rows with the historical World dataset, including their order.
awk '/ \| / && $0 != "Language | Speakers | % of World Population"' "$report" > "$actual"
diff -u src/test/resources/reports/languages.txt "$actual"
echo 'PASS: Report 32 returned all five languages with the expected totals, percentages and order.'
