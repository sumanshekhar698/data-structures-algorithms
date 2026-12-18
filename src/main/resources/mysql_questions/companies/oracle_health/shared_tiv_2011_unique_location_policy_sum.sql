/*
Problem: Policy Values

Table: INSURANCE
+----------+-------+------------------------------------+
| Column   | Type  | Description                        |
+----------+-------+------------------------------------+
| PID      | INT   | Policy ID (Primary Key)            |
| TIV_2011 | FLOAT | Total investment value in 2011     |
| TIV_2012 | FLOAT | Total investment value in 2012     |
| LAT      | FLOAT | Policy holder location latitude    |
| LON      | FLOAT | Policy holder location longitude   |
+----------+-------+------------------------------------+

Task:
Write a MySQL query to print the sum of all total investment values in 2012 (TIV_2012),
rounded to 2 decimal places, for all policyholders who meet BOTH of the following criteria:
  1. Have the same TIV_2011 value as one or more other policyholders.
  2. Are NOT located in the same city as any other policyholder
     (i.e., the (LAT, LON) attribute pair must be unique).

Sample Explanation:
- PID 1: TIV_2011 matches PID 4, location (LAT, LON) does not match any other row.  -> INCLUDED
- PID 2: TIV_2011 matches PID 5, location (LAT, LON) matches PID 3.                  -> EXCLUDED
- PID 3: TIV_2011 has no match.                                                      -> EXCLUDED
- PID 4: TIV_2011 matches PID 1, location (LAT, LON) does not match any other row.  -> INCLUDED
- PID 5: TIV_2011 matches PID 2, location (LAT, LON) does not match any other row.  -> INCLUDED

Expected Sample Output:
1711758.65  (1338076.34 + 369024.45 + 4657.86)
*/

-- 1. Destroy existing table if it exists
DROP TABLE IF EXISTS INSURANCE;

-- 2. Create table
CREATE TABLE INSURANCE (
                           PID INT PRIMARY KEY,
                           TIV_2011 DECIMAL(15, 2),
                           TIV_2012 DECIMAL(15, 2),
                           LAT DECIMAL(10, 6),
                           LON DECIMAL(10, 6)
);

-- 3. Insert sample data
INSERT INTO INSURANCE (PID, TIV_2011, TIV_2012, LAT, LON) VALUES
                                                              (1, 1449866.88, 1338076.34, 30.285000, -82.606300),
                                                              (2,    1849.32,    1987.47, 31.285000, -83.055400),
                                                              (3,    1812.32,  295022.71, 31.285000, -83.055400),
                                                              (4, 1449866.88,  369024.45, 31.285000, -81.723800),
                                                              (5,    1849.32,    4657.86, 32.285000, -80.123400);

-- 4. Solution Query
SELECT ROUND(SUM(TIV_2012), 2) AS TIV_2012
FROM INSURANCE
WHERE TIV_2011 IN (
    SELECT TIV_2011
    FROM INSURANCE
    GROUP BY TIV_2011
    HAVING COUNT(*) > 1
)
  AND (LAT, LON) IN (
    SELECT LAT, LON
    FROM INSURANCE
    GROUP BY LAT, LON
    HAVING COUNT(*) = 1
);


/*
Think of GROUP BY as bucketing, not deduplicating:
1. It groups rows that share the same (LAT, LON) into buckets.
2. It emits one output row per bucket, regardless of whether that bucket had 1 row or 50 rows.
3. COUNT(*) tells you how many rows fell into each bucket, so HAVING COUNT(*) = 1 is how you keep only the buckets that had no duplicates.
The one subtle edge case to watch out for is NULL: SQL treats NULLs as belonging to the same group in GROUP BY, so two rows with (31.285, NULL) would land in one bucket with COUNT(*) = 2.
*/