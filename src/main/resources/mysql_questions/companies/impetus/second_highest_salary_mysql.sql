/*
===============================================================================
SQL INTERVIEW QUESTION: Find the Second-Highest Salary
Database: MySQL 8.0+
===============================================================================

QUESTION
--------
Given an employees table, write SQL queries to find the second-highest
DISTINCT salary.

IMPORTANT
---------
- "Second-highest" means the second DISTINCT salary, not the second row.
- Duplicate salaries must not change the result.
- If fewer than two distinct salaries exist, approaches using scalar
  subqueries/window functions may return NULL or no row, depending on method.
- The sample data intentionally contains a duplicate salary.

TABLE SCHEMA
------------
employees
---------
employee_id  INT            PRIMARY KEY
name         VARCHAR(100)
salary       DECIMAL(10,2)
department   VARCHAR(50)

EXPECTED RESULT
---------------
second_highest_salary
---------------------
75000.00

===============================================================================
SETUP: DROP, CREATE, AND INSERT SAMPLE DATA
===============================================================================
*/

DROP TABLE IF EXISTS employees;

CREATE TABLE employees (
    employee_id INT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    salary      DECIMAL(10, 2) NOT NULL,
    department  VARCHAR(50)
);

INSERT INTO employees (employee_id, name, salary, department) VALUES
(1, 'Rahul', 50000.00, 'IT'),
(2, 'Priya', 75000.00, 'HR'),
(3, 'Amit', 60000.00, 'IT'),
(4, 'Neha', 90000.00, 'Finance'),
(5, 'Rohan', 75000.00, 'IT'),
(6, 'Sneha', 60000.00, 'HR'),
(7, 'Karan', 85000.00, 'Finance');

-- Verify the sample data.
SELECT * FROM employees ORDER BY salary DESC;

/*
Expected distinct salaries in descending order:
90000.00
85000.00
75000.00
60000.00
50000.00

Therefore, the second-highest DISTINCT salary in this sample is 85000.00.

NOTE: The earlier illustrative sample had 75000.00 as the second-highest.
This expanded setup includes 85000.00 to demonstrate the ranking clearly.
*/


/*
===============================================================================
APPROACH 1: ORDER BY + DISTINCT + LIMIT/OFFSET
===============================================================================
Concept:
1. Remove duplicate salaries using DISTINCT.
2. Sort salaries in descending order.
3. Skip the highest salary and return the next one.

MySQL-specific and concise.
Returns one row, or no rows if there are fewer than two distinct salaries.
*/

SELECT DISTINCT salary AS second_highest_salary
FROM employees
ORDER BY salary DESC
LIMIT 1 OFFSET 1;


/*
===============================================================================
APPROACH 2: MAX() WITH A SUBQUERY
===============================================================================
Concept:
1. Find the maximum salary.
2. Exclude that maximum salary.
3. Find the maximum salary among the remaining rows.

Duplicates of the highest salary are all excluded.
Returns NULL if no lower salary exists.
*/

SELECT MAX(salary) AS second_highest_salary
FROM employees
WHERE salary < (
    SELECT MAX(salary)
    FROM employees
);


/*
===============================================================================
APPROACH 3: DISTINCT + NOT IN
===============================================================================
Concept:
Find the maximum salary that is not in the set containing the highest salary.
DISTINCT makes the intent explicit, although MAX itself returns one value.
*/

SELECT MAX(DISTINCT salary) AS second_highest_salary
FROM employees
WHERE salary NOT IN (
    SELECT MAX(salary)
    FROM employees
);


/*
===============================================================================
APPROACH 4: DENSE_RANK() WINDOW FUNCTION (RECOMMENDED FOR RANKING)
===============================================================================
Concept:
DENSE_RANK assigns the same rank to duplicate salaries and does not leave
gaps in the ranking.

Rank 1 = highest distinct salary
Rank 2 = second-highest distinct salary

Requires MySQL 8.0+.
*/

WITH salary_ranking AS (
    SELECT
        salary,
        DENSE_RANK() OVER (ORDER BY salary DESC) AS salary_rank
    FROM employees
)
SELECT DISTINCT salary AS second_highest_salary
FROM salary_ranking
WHERE salary_rank = 2;


/*
===============================================================================
APPROACH 5: CORRELATED SUBQUERY WITH COUNT(DISTINCT)
===============================================================================
Concept:
For each distinct salary, count how many distinct salaries are greater.
The second-highest salary has exactly one distinct salary greater than it.

This is a useful way to demonstrate correlated subqueries.
*/

SELECT DISTINCT e1.salary AS second_highest_salary
FROM employees e1
WHERE (
    SELECT COUNT(DISTINCT e2.salary)
    FROM employees e2
    WHERE e2.salary > e1.salary
) = 1;


/*
===============================================================================
APPROACH 6: ROW_NUMBER() OVER (ORDER BY DISTINCT SALARIES)
===============================================================================
Concept:
First create a list of distinct salaries, then number those rows.
The second row is the second-highest distinct salary.

Requires MySQL 8.0+.
The DISTINCT step is essential; applying ROW_NUMBER directly to employees
would treat duplicate salaries as separate rows.
*/

WITH distinct_salaries AS (
    SELECT DISTINCT salary
    FROM employees
),
numbered_salaries AS (
    SELECT
        salary,
        ROW_NUMBER() OVER (ORDER BY salary DESC) AS row_num
    FROM distinct_salaries
)
SELECT salary AS second_highest_salary
FROM numbered_salaries
WHERE row_num = 2;


/*
===============================================================================
APPROACH 7: SUBQUERY WITH ORDER BY + LIMIT
===============================================================================
Concept:
Get the highest distinct salary first, then select the greatest salary
strictly below it.

This is another readable LIMIT-based solution.
*/

SELECT MAX(salary) AS second_highest_salary
FROM employees
WHERE salary < (
    SELECT salary
    FROM employees
    ORDER BY salary DESC
    LIMIT 1
);


/*
===============================================================================
INTERVIEW FOLLOW-UP: SECOND-HIGHEST SALARY PER DEPARTMENT
===============================================================================
This is a common extension of the question.
DENSE_RANK ranks salaries independently inside each department.
*/

WITH department_salary_ranking AS (
    SELECT
        department,
        salary,
        DENSE_RANK() OVER (
            PARTITION BY department
            ORDER BY salary DESC
        ) AS salary_rank
    FROM employees
)
SELECT DISTINCT
    department,
    salary AS second_highest_salary
FROM department_salary_ranking
WHERE salary_rank = 2
ORDER BY department;


/*
===============================================================================
QUICK COMPARISON
===============================================================================

Approach                         MySQL support       Key idea
-------------------------------  ------------------  --------------------------
1. DISTINCT + LIMIT/OFFSET       All common versions Sort and skip first row
2. MAX() + subquery              All common versions Maximum below maximum
3. MAX() + NOT IN                All common versions Exclude highest salary
4. DENSE_RANK()                  MySQL 8.0+          Rank distinct values
5. Correlated COUNT(DISTINCT)    All common versions Count greater salaries
6. ROW_NUMBER() on DISTINCT     MySQL 8.0+          Number distinct values
7. MAX() + LIMIT subquery        All common versions Maximum below top salary

INTERVIEW TIP
-------------
For a short MySQL interview answer, use Approach 1 or Approach 2.
For ranking problems such as second-highest salary per department, prefer
DENSE_RANK() with PARTITION BY.

===============================================================================
