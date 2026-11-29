# Bug Triage Report: Capital City Reports 17–22

## 1. Purpose

This document records the independent bug triage and database verification
for Capital City Reports 17–22 in the Semcode application.

**Scope:** Reports 17, 18, 19, 20, 21 and 22 only.

Reports 23–24 and unrelated application issues are outside this triage.

## 2. Test Environment

- Repository: Semcode-1/Semcode
- Branch: develop
- Database: MySQL 8.0
- Database name: world
- Tables examined: country and city
- Countries: 239
- Cities: 4,079

## 3. Verification Results

| Report | Description | Verification | Result |
|---|---|---|---|
| 17 | All capital cities worldwide | Checked capital-city join and records without a recorded capital | PASS |
| 18 | Capital cities by continent | Verified Europe (46) and Asia (51) | PASS |
| 19 | Capital cities by region | Verified Caribbean (24) and Western Europe (9) | PASS |
| 20 | Top N capital cities worldwide | Verified top five query returns five records in population order | PASS |
| 21 | Top N capital cities by continent | Verified top five European capitals query returns five records | PASS |
| 22 | Top N capital cities by region | Verified top five Caribbean capitals query returns five records | PASS |

## 4. Detailed Findings

### Report 17 — All Capital Cities Worldwide

The capital-city query returned 232 records.

The country table contains 239 records. Seven countries or territories have
Capital set to NULL:

- Antarctica
- French Southern Territories
- Bouvet Island
- Heard Island and McDonald Islands
- British Indian Ocean Territory
- South Georgia and the South Sandwich Islands
- United States Minor Outlying Islands

The INNER JOIN excludes these seven records because they have no recorded
capital. The result of 232 is therefore consistent with the database data.
No defect was identified.

### Report 18 — Capital Cities by Continent

The continent filter returned:

- Europe: 46 capital cities
- Asia: 51 capital cities

These counts matched the grouped database query. No defect was identified.

### Report 19 — Capital Cities by Region

The region filter returned:

- Caribbean: 24 capital cities
- Western Europe: 9 capital cities

These counts matched the grouped database query. No defect was identified.

### Reports 20–22 — Top N Capital Cities

The three top-five queries each returned exactly five records.

The queries use population in descending order and city name in ascending
order as a tie-breaker.

No defect was identified in the tested queries.

## 5. Input Validation

The implementation calls validateLimit(limit) in Reports 20, 21 and 22.

The validation rejects values less than or equal to zero by throwing
IllegalArgumentException.

The existing CapitalCityReportsTest unit tests cover invalid limits.

## 6. Unit Test Results

The existing Maven test run on develop completed successfully:

- CapitalCityReportsTest: 24 tests passed
- AppTest: 4 tests passed
- Total: 28 tests passed
- Failures: 0
- Errors: 0

## 7. Triage Outcome

No confirmed defects were identified in Reports 17–22 during this triage.

The six SQL query patterns were executed directly against the MySQL database.
The relevant continent and region filters, top-five limits, and invalid-limit
validation were checked.

All six reports were also tested individually through the application's
interactive menu:

- Report 17: All 232 capital cities worldwide displayed successfully.
- Report 18: Europe returned 46 capital cities.
- Report 19: Caribbean returned 24 capital cities.
- Report 20: Top 5 worldwide capital cities displayed successfully.
- Report 21: Top 5 European capital cities displayed successfully.
- Report 22: Top 5 Caribbean capital cities displayed successfully.

The interactive tests confirmed the displayed records, population ordering,
and return to the main menu without application errors. Lowercase continent
and region inputs were also accepted. Invalid spelling or unmatched input
returned no records, as expected.

## 8. Conclusion

Reports 17–22 passed the database checks performed during this triage.
The existing unit tests also passed.

No speculative code changes or unrelated bug fixes were made.

**Final triage status: No confirmed bugs found in Reports 17–22.**
