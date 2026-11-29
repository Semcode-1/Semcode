-- Smoke test for a deployed World database.
--
-- Each row checks one fact about the country, city and countrylanguage tables and
-- reports PASS or FAIL. Run it with scripts/smoke-test.sh, which exits non-zero if
-- any check fails. The expected figures are those of the standard MySQL world dataset.

SELECT check_name AS `Check`, expected AS `Expected`, actual AS `Actual`,
       IF(expected = actual, 'PASS', 'FAIL') AS `Result`
FROM (
    -- ---------- Tables are loaded completely ----------
    SELECT 1 AS seq, 'country: row count' AS check_name, 239 AS expected,
           (SELECT COUNT(*) FROM country) AS actual
    UNION ALL
    SELECT 2, 'city: row count', 4079, (SELECT COUNT(*) FROM city)
    UNION ALL
    SELECT 3, 'countrylanguage: row count', 984, (SELECT COUNT(*) FROM countrylanguage)

    -- ---------- country ----------
    UNION ALL
    SELECT 4, 'country: continents', 7, (SELECT COUNT(DISTINCT Continent) FROM country)
    UNION ALL
    SELECT 5, 'country: regions', 25, (SELECT COUNT(DISTINCT Region) FROM country)
    UNION ALL
    SELECT 6, 'country: world population', 6078749450, (SELECT SUM(Population) FROM country)
    UNION ALL
    SELECT 7, 'country: negative populations', 0,
           (SELECT COUNT(*) FROM country WHERE Population < 0)
    UNION ALL
    SELECT 8, 'country: blank code, name, continent or region', 0,
           (SELECT COUNT(*) FROM country
            WHERE TRIM(Code) = '' OR TRIM(Name) = '' OR TRIM(Continent) = '' OR TRIM(Region) = '')
    UNION ALL
    SELECT 9, 'country: largest population is China (1,277,558,000)', 1,
           (SELECT COUNT(*) FROM country
            WHERE Name = 'China' AND Population = 1277558000
              AND Population = (SELECT MAX(Population) FROM country))
    UNION ALL
    SELECT 10, 'country: capitals that are missing or in another country', 0,
           (SELECT COUNT(*) FROM country c
            LEFT JOIN city ci ON ci.ID = c.Capital
            WHERE c.Capital IS NOT NULL AND (ci.ID IS NULL OR ci.CountryCode <> c.Code))
    UNION ALL
    SELECT 11, 'country: countries with no capital (uninhabited territories)', 7,
           (SELECT COUNT(*) FROM country WHERE Capital IS NULL)
    UNION ALL
    SELECT 12, 'country: capital of GBR is London', 1,
           (SELECT COUNT(*) FROM country c
            JOIN city ci ON ci.ID = c.Capital
            WHERE c.Code = 'GBR' AND ci.Name = 'London')

    -- ---------- city ----------
    UNION ALL
    SELECT 13, 'city: cities whose country does not exist', 0,
           (SELECT COUNT(*) FROM city ci
            LEFT JOIN country c ON c.Code = ci.CountryCode
            WHERE c.Code IS NULL)
    UNION ALL
    SELECT 14, 'city: zero or negative populations', 0,
           (SELECT COUNT(*) FROM city WHERE Population <= 0)
    UNION ALL
    SELECT 15, 'city: blank names', 0, (SELECT COUNT(*) FROM city WHERE TRIM(Name) = '')
    UNION ALL
    SELECT 16, 'city: combined population', 1429559884, (SELECT SUM(Population) FROM city)
    UNION ALL
    SELECT 17, 'city: largest is Mumbai (Bombay) (10,500,000)', 1,
           (SELECT COUNT(*) FROM city
            WHERE Name = 'Mumbai (Bombay)' AND Population = 10500000
              AND Population = (SELECT MAX(Population) FROM city))
    UNION ALL
    SELECT 18, 'city: cities in the United Kingdom', 81,
           (SELECT COUNT(*) FROM city WHERE CountryCode = 'GBR')
    UNION ALL
    SELECT 19, 'city: accented names are stored correctly (São Paulo)', 1,
           (SELECT COUNT(*) FROM city
            WHERE HEX(Name) = '53C3A36F205061756C6F' AND CountryCode = 'BRA')

    -- ---------- countrylanguage ----------
    UNION ALL
    SELECT 20, 'countrylanguage: rows whose country does not exist', 0,
           (SELECT COUNT(*) FROM countrylanguage l
            LEFT JOIN country c ON c.Code = l.CountryCode
            WHERE c.Code IS NULL)
    UNION ALL
    SELECT 21, 'countrylanguage: distinct languages', 458,
           (SELECT COUNT(DISTINCT Language) FROM countrylanguage)
    UNION ALL
    SELECT 22, 'countrylanguage: percentages outside 0-100', 0,
           (SELECT COUNT(*) FROM countrylanguage WHERE Percentage < 0 OR Percentage > 100)
    UNION ALL
    SELECT 23, 'countrylanguage: IsOfficial values other than T or F', 0,
           (SELECT COUNT(*) FROM countrylanguage WHERE IsOfficial NOT IN ('T', 'F'))
    UNION ALL
    SELECT 24, 'countrylanguage: the five Report 32 languages are present', 5,
           (SELECT COUNT(DISTINCT Language) FROM countrylanguage
            WHERE Language IN ('Chinese', 'English', 'Hindi', 'Spanish', 'Arabic'))
    UNION ALL
    SELECT 25, 'countrylanguage: Chinese speakers worldwide', 1191843539,
           (SELECT ROUND(SUM(c.Population * l.Percentage / 100))
            FROM countrylanguage l
            JOIN country c ON c.Code = l.CountryCode
            WHERE l.Language = 'Chinese')
) AS checks
ORDER BY seq;
