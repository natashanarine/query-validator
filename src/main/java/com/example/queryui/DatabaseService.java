package com.example.queryui;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// talks to the mysql db over jdbc, returns text for the results box
public final class DatabaseService {

    // validate -> run -> return output text
    // throws IllegalArgumentException for bad queries, SQLException if the db call fails
    // (App catches both and shows them in the results box)
    public String execute(String rawInput) throws SQLException {
        // rejected queries stop here, before connecting
        QueryValidator.ValidatedQuery query = QueryValidator.validate(rawInput);
        long startTime = System.nanoTime();

        // auto closes connection + statement, even if the query fails.
        // a new connection per query keeps it simple and survives dropped connections
        try (Connection connection = openConnection();
             Statement statement = connection.createStatement()) {

            String body;
            if (query.type() == QueryValidator.QueryType.SELECT) {
                // executeQuery returns rows
                try (ResultSet resultSet = statement.executeQuery(query.sql())) {
                    body = ResultFormatter.format(resultSet);
                }
            } else {
                // update/delete just give a row count (executeUpdate returns it)
                int affected = statement.executeUpdate(query.sql());
                body = affected + (affected == 1 ? " row" : " rows") + " affected.";
            }

            long elapsedMs = (System.nanoTime() - startTime) / 1_000_000;
            return "Query type: " + query.type() + "\n"
                    + body + "\n"
                    + "Execution time: " + elapsedMs + " ms";
        }
    }

    // wrap connection errors w/ a hint about what to check.
    // keeps the original state, code and cause so the real error still shows
    private Connection openConnection() throws SQLException {
        try {
            return DriverManager.getConnection(DbConfig.jdbcUrl(), DbConfig.USERNAME, DbConfig.PASSWORD);
        } catch (SQLException e) {
            throw new SQLException(
                    "Could not connect to the database. Check the host, database, username and password "
                            + "in db.properties, and that your network can reach the Azure MySQL server.\n"
                            + e.getMessage(),
                    e.getSQLState(),
                    e.getErrorCode(),
                    e);
        }
    }
}
