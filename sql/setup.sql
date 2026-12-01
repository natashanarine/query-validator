-- Run this once in MySQL to create sample data, e.g.:
--   ~/tools/mysql/bin/mysql --defaults-file=$HOME/tools/mysql/my.cnf -uroot -p < sql/setup.sql

-- the database is called dbo so queries like SELECT * FROM dbo.Students work
CREATE DATABASE IF NOT EXISTS dbo;

CREATE TABLE dbo.Students (
    StudentId INT          PRIMARY KEY,
    FullName  VARCHAR(100) NOT NULL,
    Major     VARCHAR(100),
    GPA       DECIMAL(3,2)
);

INSERT INTO dbo.Students (StudentId, FullName, Major, GPA) VALUES
    (1, 'Alex Rivera', 'Computer Information Systems', 3.90),
    (2, 'Jordan Lee',  'Marketing',                    3.70),
    (3, 'Sam Patel',   'Finance',                      3.20);
