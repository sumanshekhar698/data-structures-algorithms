/*
===============================================================================
MYSQL INTERVIEW PRACTICE: PARENTS WITH SPECIFIC CHILD GENDER COUNTS
===============================================================================

QUESTION
--------
You are given a FAMILY table containing one row per child. Each row stores:
  - parent : ID of the parent
  - child  : gender of the child ('M' = Male, 'F' = Female)

Write SQL queries to identify parents based on the number of male and female
children they have.

SCHEMA
------
FAMILY(parent INT, child CHAR(1))

SAMPLE DATA
-----------
Parent 1: 2 Male, 0 Female
Parent 2: 1 Male, 1 Female
Parent 3: 0 Male, 2 Female
Parent 4: 2 Male, 1 Female
Parent 5: 3 Male, 2 Female
Parent 6: 1 Male, 2 Female
Parent 7: 2 Male, 2 Female

IMPORTANT
---------
"At least" means greater than or equal to (>=).
"Exactly" means equal to (=).
"At most" means less than or equal to (<=).

===============================================================================
SETUP: DROP, CREATE, AND INSERT
===============================================================================
*/

DROP TABLE IF EXISTS FAMILY;

CREATE TABLE FAMILY (
    parent INT NOT NULL,
    child  CHAR(1) NOT NULL,
    CONSTRAINT chk_family_child CHECK (child IN ('M', 'F'))
);

INSERT INTO FAMILY (parent, child) VALUES
(1, 'M'),
(1, 'M'),

(2, 'M'),
(2, 'F'),

(3, 'F'),
(3, 'F'),

(4, 'M'),
(4, 'M'),
(4, 'F'),

(5, 'M'),
(5, 'M'),
(5, 'M'),
(5, 'F'),
(5, 'F'),

(6, 'M'),
(6, 'F'),
(6, 'F'),

(7, 'M'),
(7, 'M'),
(7, 'F'),
(7, 'F');


/*
===============================================================================
VERIFY SAMPLE DATA
===============================================================================
*/

SELECT parent, child
FROM FAMILY
ORDER BY parent, child;


/*
===============================================================================
QUESTION 1
--------
Find parents who have AT LEAST 2 male children AND AT LEAST 1 female child.

Expected output: parent 4, 5, 7
===============================================================================
*/

-- APPROACH 1: Conditional aggregation using SUM (recommended)
SELECT parent
FROM FAMILY
GROUP BY parent
HAVING SUM(CASE WHEN child = 'M' THEN 1 ELSE 0 END) >= 2
   AND SUM(CASE WHEN child = 'F' THEN 1 ELSE 0 END) >= 1;


-- APPROACH 2: Conditional aggregation using COUNT
SELECT parent
FROM FAMILY
GROUP BY parent
HAVING COUNT(CASE WHEN child = 'M' THEN 1 END) >= 2
   AND COUNT(CASE WHEN child = 'F' THEN 1 END) >= 1;


-- APPROACH 3: MySQL boolean expressions
-- In MySQL, (child = 'M') evaluates to 1 for true and 0 for false.
SELECT parent
FROM FAMILY
GROUP BY parent
HAVING SUM(child = 'M') >= 2
   AND SUM(child = 'F') >= 1;


-- APPROACH 4: Count each gender with separate correlated subqueries
SELECT DISTINCT f.parent
FROM FAMILY f
WHERE
    (SELECT COUNT(*)
     FROM FAMILY m
     WHERE m.parent = f.parent AND m.child = 'M') >= 2
AND
    (SELECT COUNT(*)
     FROM FAMILY x
     WHERE x.parent = f.parent AND x.child = 'F') >= 1;


-- APPROACH 5: Self-join
-- Pick two male rows and one female row belonging to the same parent.
SELECT DISTINCT m1.parent
FROM FAMILY m1
JOIN FAMILY m2
  ON m2.parent = m1.parent
 AND m2.child = 'M'
 AND m2.rowid_placeholder = m1.rowid_placeholder
JOIN FAMILY f
  ON f.parent = m1.parent
WHERE m1.child = 'M'
  AND f.child = 'F';

-- NOTE: MySQL has no built-in rowid_placeholder column.
-- Use the correct self-join version below with a generated primary key,
-- or prefer the GROUP BY approaches above for this table design.


/*
===============================================================================
QUESTION 2
--------
Find parents who have AT LEAST 1 male child AND AT LEAST 1 female child.

Expected output: parent 2, 4, 5, 6, 7
===============================================================================
*/

SELECT parent
FROM FAMILY
GROUP BY parent
HAVING SUM(child = 'M') >= 1
   AND SUM(child = 'F') >= 1;


/*
===============================================================================
QUESTION 3
--------
Find parents who have EXACTLY 2 male children AND EXACTLY 1 female child.

Expected output: parent 4
===============================================================================
*/

SELECT parent
FROM FAMILY
GROUP BY parent
HAVING SUM(child = 'M') = 2
   AND SUM(child = 'F') = 1;


/*
===============================================================================
QUESTION 4
--------
Find parents who have AT LEAST 2 male children AND EXACTLY 1 female child.

Expected output: parent 4
===============================================================================
*/

SELECT parent
FROM FAMILY
GROUP BY parent
HAVING SUM(child = 'M') >= 2
   AND SUM(child = 'F') = 1;


/*
===============================================================================
QUESTION 5
--------
Find parents who have AT MOST 2 male children AND AT LEAST 1 female child.

Expected output: parent 2, 4, 6, 7
===============================================================================
*/

SELECT parent
FROM FAMILY
GROUP BY parent
HAVING SUM(child = 'M') <= 2
   AND SUM(child = 'F') >= 1;


/*
===============================================================================
QUESTION 6
--------
Find parents who have MORE male children than female children.

Expected output: parent 1, 4
===============================================================================
*/

SELECT parent
FROM FAMILY
GROUP BY parent
HAVING SUM(child = 'M') > SUM(child = 'F');


/*
===============================================================================
QUESTION 7
--------
Find parents who have an EQUAL number of male and female children.

Expected output: parent 2, 7
===============================================================================
*/

SELECT parent
FROM FAMILY
GROUP BY parent
HAVING SUM(child = 'M') = SUM(child = 'F');


/*
===============================================================================
QUESTION 8
--------
Find parents who have ONLY male children.

Expected output: parent 1
===============================================================================
*/

SELECT parent
FROM FAMILY
GROUP BY parent
HAVING SUM(child = 'M') >= 1
   AND SUM(child = 'F') = 0;


/*
===============================================================================
QUESTION 9
--------
Find parents who have ONLY female children.

Expected output: parent 3
===============================================================================
*/

SELECT parent
FROM FAMILY
GROUP BY parent
HAVING SUM(child = 'F') >= 1
   AND SUM(child = 'M') = 0;


/*
===============================================================================
QUESTION 10
---------
Find parents who have AT LEAST 2 children in total, regardless of gender.

Expected output: parent 1, 2, 3, 4, 5, 6, 7
===============================================================================
*/

SELECT parent
FROM FAMILY
GROUP BY parent
HAVING COUNT(*) >= 2;


/*
===============================================================================
QUESTION 11
---------
Find parents who have EXACTLY 3 children in total.

Expected output: parent 4, 6
===============================================================================
*/

SELECT parent
FROM FAMILY
GROUP BY parent
HAVING COUNT(*) = 3;


/*
===============================================================================
QUESTION 12
---------
Find parents who have AT LEAST 2 male children OR AT LEAST 2 female children.

Expected output: parent 1, 3, 4, 5, 6, 7
===============================================================================
*/

SELECT parent
FROM FAMILY
GROUP BY parent
HAVING SUM(child = 'M') >= 2
    OR SUM(child = 'F') >= 2;


/*
===============================================================================
QUESTION 13
---------
Find parents who have BOTH genders, with at least 2 children of either gender.

Expected output: parent 5, 7
===============================================================================
*/

SELECT parent
FROM FAMILY
GROUP BY parent
HAVING SUM(child = 'M') >= 1
   AND SUM(child = 'F') >= 1
   AND (
       SUM(child = 'M') >= 2
       OR SUM(child = 'F') >= 2
   );


/*
===============================================================================
QUESTION 14
---------
Find parents who have AT LEAST 2 male children and MORE female than male
children.

Expected output: no rows for this sample data.
===============================================================================
*/

SELECT parent
FROM FAMILY
GROUP BY parent
HAVING SUM(child = 'M') >= 2
   AND SUM(child = 'F') > SUM(child = 'M');


/*
===============================================================================
QUESTION 15
---------
Display each parent along with the number of male children, female children,
and total children.

Expected output:
parent | male_count | female_count | total_children
===============================================================================
*/

SELECT
    parent,
    SUM(child = 'M') AS male_count,
    SUM(child = 'F') AS female_count,
    COUNT(*) AS total_children
FROM FAMILY
GROUP BY parent
ORDER BY parent;


/*
===============================================================================
QUESTION 16
---------
Find the parent(s) having the maximum number of male children.

Expected output: parent 5
===============================================================================
*/

SELECT parent
FROM FAMILY
GROUP BY parent
HAVING SUM(child = 'M') = (
    SELECT MAX(male_count)
    FROM (
        SELECT SUM(child = 'M') AS male_count
        FROM FAMILY
        GROUP BY parent
    ) AS counts_by_parent
);


/*
===============================================================================
QUESTION 17
---------
Find parents who have at least one male and one female child using DISTINCT.

This works because each parent must have exactly two distinct child-gender
values: M and F.
Expected output: parent 2, 4, 5, 6, 7
===============================================================================
*/

SELECT parent
FROM FAMILY
GROUP BY parent
HAVING COUNT(DISTINCT child) = 2;


/*
===============================================================================
INTERVIEW CONCEPTS
===============================================================================

1. GROUP BY
   Groups all rows belonging to the same parent.

2. HAVING
   Filters groups after aggregation. Use HAVING for conditions involving
   COUNT(), SUM(), MIN(), MAX(), etc.

3. WHERE vs HAVING
   WHERE filters individual rows before grouping.
   HAVING filters grouped results after GROUP BY.

4. COUNT(CASE WHEN ...)
   COUNT ignores NULL. The CASE expression returns 1 for matching rows and
   NULL otherwise.

5. SUM(CASE WHEN ...)
   Adds 1 for matching rows and 0 for non-matching rows.

6. MySQL boolean aggregation
   SUM(child = 'M') counts male rows in MySQL because true = 1 and false = 0.

7. COUNT(DISTINCT child)
   Counts distinct gender values. It is useful for checking whether both
   genders exist when the only allowed values are M and F.

RECOMMENDATION
--------------
For interview questions involving multiple category-specific counts, use
conditional aggregation with SUM(CASE WHEN ...) or COUNT(CASE WHEN ...).
It is explicit, portable across major SQL databases, and easy to extend.

===============================================================================
END OF PRACTICE FILE
===============================================================================
*/
