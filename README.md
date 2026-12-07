# JavaFX Database Query UI

A JavaFX desktop app that runs SELECT, UPDATE and DELETE queries against a MySQL database using JDBC.

![The query window showing results from the flights table](docs/screenshot.png)

## Database

The app connects to the class Azure Database for MySQL server, `cis3270db.mysql.database.azure.com`, and uses the team 2 database, `group2`. That database has two tables:

- `flights`: flight number, origin and destination city, departure and arrival times, capacity, passengers and price
- `users`: customer accounts (name, address, login, email and security question)

An earlier version used a MySQL server running on this computer, because my own Azure subscription wouldn't let me create a database and Google Cloud SQL kept blocking my changing IP address. The class Azure server replaces that.

## Project layout

```
query-validator/
├── pom.xml                      Maven build file (JavaFX, MySQL driver, run plugin)
├── db.properties.example        Template for db.properties (holds the DB password, not in git)
├── docs/screenshot.png          Screenshot used in this README
└── src/main/
    ├── java/com/example/queryui/
    │   ├── App.java             JavaFX UI: input field, Execute button, results area
    │   ├── DbConfig.java        Connection details (Azure host, port, database, login; read from db.properties)
    │   ├── DatabaseService.java JDBC: opens the connection and runs the query
    │   ├── QueryValidator.java  Allows only SELECT, UPDATE, DELETE; one statement at a time
    │   └── ResultFormatter.java Turns a ResultSet into a text table
    └── resources/com/example/queryui/
        └── styles.css           Colors, fonts and rounded corners for the window
```

## Requirements

- JDK 17 or newer
- Maven 3.9 (installed at `~/tools/apache-maven-3.9.9`)
- Internet access to `cis3270db.mysql.database.azure.com` on port 3306

## Set up the connection

The app reads its connection details from `db.properties` in the project folder, which git ignores. Copy `db.properties.example` to `db.properties` and put in the password:

```properties
host=cis3270db.mysql.database.azure.com
port=3306
username=dbooker8
password=the-real-password
database=group2
```

The connection uses SSL (`sslMode=REQUIRED`), which Azure requires.

## Run it

From the project folder:

```bash
~/tools/apache-maven-3.9.9/bin/mvn javafx:run
```

## Try these queries

```sql
SELECT * FROM flights
SELECT flight_number, destination_city, price FROM flights WHERE destination_city = 'Paris'
UPDATE flights SET price = 475.00 WHERE flight_number = 'NY-101'
```

To see the error handling:

- `DROP TABLE flights` is rejected by the validator before it reaches the database.
- `SELECT * FROM flight` (misspelled table) shows the database error from MySQL.

## Be careful with UPDATE and DELETE

- `group2` holds the team's real project data, and the server is shared with the other groups. There is no sample copy to restore from, so always use a `WHERE` clause and change one row at a time.
- The `dbooker8` login can change every database on the server, not just `group2`. A query like `DELETE FROM group3.flights` would run, so only query `group2`.

## How the requirements are met

| Requirement | Where it is done |
|---|---|
| TextField for the query, TextArea for results, Execute button | `App.start()` |
| Labels: "SQL Query Input", "Query Results" | `App.start()` |
| Only SELECT, UPDATE, DELETE | `QueryValidator.validate()` |
| SELECT shows the data | `ResultFormatter.format()` |
| UPDATE and DELETE show rows affected | `DatabaseService.execute()` |
| JDBC connection to MySQL | `DatabaseService.openConnection()` and `DbConfig.jdbcUrl()` |
| Connection details stored in the app | `DbConfig.java` and `db.properties` |
| Errors shown in the TextArea | `App.describeError()` and the `SQLException` wrapping in `DatabaseService` |
| Responsive UI | Queries run on a background `Task` in `App.runQuery()` |

## Troubleshooting

- **"Access denied for user 'dbooker8'"**: `db.properties` is missing or has the wrong password. Run the app from the project folder so it finds the file.
- **"Could not connect to the database" or a timeout**: the network can't reach the Azure server, or the server's firewall is blocking your IP address. Check your internet connection, or ask the instructor to allow your IP.
- **"No database selected"**: `database=group2` is missing from `db.properties`.

## Notes and limitations

- The validator takes the first word of the query as its type. It also rejects any semicolon in the middle of the query, which means a semicolon inside a string literal is rejected too.
- The app runs the SQL you type exactly as written. That is the purpose of the assignment, but it means the query should only be used by people you trust.
- SELECT results are capped at 500 rows.
- Keep the database password out of any public repository.
