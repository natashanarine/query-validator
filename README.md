# JavaFX Database Query UI

A JavaFX desktop app that runs SELECT, UPDATE and DELETE queries against a MySQL database using JDBC.

## Why MySQL instead of Azure SQL

This was meant to connect to an Azure SQL Database, but my Azure subscription wouldn't let me create a database. I tried Google Cloud SQL next, but my mobile carrier kept changing my IP address, so the Cloud SQL firewall kept blocking the connection. I switched to a MySQL server running locally. The JDBC code works the same way; only the driver and connection details in `DbConfig.java` changed.

## Project layout

```
javafx-query-ui/
├── pom.xml                      Maven build file (JavaFX, MySQL driver, run plugin)
├── db.properties.example        Template for db.properties (holds the DB password, not in git)
├── sql/setup.sql                Creates the dbo database and the Students sample table
└── src/main/java/com/example/queryui/
    ├── App.java                 JavaFX UI: input field, Execute button, results area
    ├── DbConfig.java            Connection details (host, port, database, login; password from db.properties)
    ├── DatabaseService.java     JDBC: opens the connection and runs the query
    ├── QueryValidator.java      Allows only SELECT, UPDATE, DELETE; one statement at a time
    └── ResultFormatter.java     Turns a ResultSet into a text table
```

## Requirements

- JDK 17 or newer
- Maven 3.9 (installed at `~/tools/apache-maven-3.9.9`)
- MySQL 8 (installed at `~/tools/mysql`, runs on `127.0.0.1:3307`, only reachable from this computer)

## Run it

1. **Start MySQL** (needed again after every restart):
   ```bash
   ~/tools/mysql/bin/mysqld --defaults-file=$HOME/tools/mysql/my.cnf &
   ```

2. **Start the app** from the project folder:
   ```bash
   ~/tools/apache-maven-3.9.9/bin/mvn javafx:run
   ```

To stop MySQL when you're done (asks for the root password):
```bash
~/tools/mysql/bin/mysqladmin --defaults-file=$HOME/tools/mysql/my.cnf -uroot -p shutdown
```

## Database setup

The database is already set up on this machine. To set it up again, or to restore the sample data after a DELETE, run `sql/setup.sql` as root (drop the `dbo` database first if it already exists):

```bash
~/tools/mysql/bin/mysql --defaults-file=$HOME/tools/mysql/my.cnf -uroot -p < sql/setup.sql
```

The root and app passwords are in `~/tools/mysql/passwords.txt`. The app logs in as `queryapp`, which can only SELECT, UPDATE and DELETE in the `dbo` database.

The app reads its password from `db.properties` in the project folder, which git ignores. To set it up, copy `db.properties.example` to `db.properties` and put in the `queryapp` password.

## Try these queries

```sql
SELECT * FROM dbo.Students
SELECT FullName, GPA FROM dbo.Students WHERE GPA >= 3.5
UPDATE dbo.Students SET GPA = 3.95 WHERE StudentId = 1
DELETE FROM dbo.Students WHERE StudentId = 3
```

To see the error handling:

- `DROP TABLE dbo.Students` is rejected by the validator before it reaches the database.
- `SELECT * FROM dbo.Studnets` (misspelled table) shows the database error from MySQL.

## How the requirements are met

| Requirement | Where it is done |
|---|---|
| TextField for the query, TextArea for results, Execute button | `App.start()` |
| Labels: "SQL Query Input", "Query Results" | `App.start()` |
| Only SELECT, UPDATE, DELETE | `QueryValidator.validate()` |
| SELECT shows the data | `ResultFormatter.format()` |
| UPDATE and DELETE show rows affected | `DatabaseService.execute()` |
| JDBC connection to MySQL | `DatabaseService.openConnection()` and `DbConfig.jdbcUrl()` |
| Connection details stored in the app | `DbConfig.java` |
| Errors shown in the TextArea | `App.describeError()` and the `SQLException` wrapping in `DatabaseService` |
| Responsive UI | Queries run on a background `Task` in `App.runQuery()` |

## Troubleshooting

- **"Could not connect to the database"**: MySQL isn't running. Start it (step 1 under Run it).
- **"Access denied for user 'queryapp'"**: `db.properties` is missing or has the wrong password. Run the app from the project folder.
- **"Table 'dbo.students' doesn't exist"**: the sample data is missing. Run `sql/setup.sql`.

## Notes and limitations

- The validator takes the first word of the query as its type. It also rejects any semicolon in the middle of the query, which means a semicolon inside a string literal is rejected too.
- The app runs the SQL you type exactly as written. That is the purpose of the assignment, but it means the query should only be used by people you trust.
- SELECT results are capped at 500 rows.
- Keep real passwords out of any public repository.
