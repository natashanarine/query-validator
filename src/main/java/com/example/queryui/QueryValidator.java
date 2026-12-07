package com.example.queryui;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// makes sure input is one SELECT/UPDATE/DELETE before it hits the db
public final class QueryValidator {

    public enum QueryType { SELECT, UPDATE, DELETE }

    // sql has the trailing ; stripped
    public record ValidatedQuery(QueryType type, String sql) { }

    // first word of the query
    private static final Pattern LEADING_KEYWORD = Pattern.compile("^([A-Za-z]+)");
    // INTO as a whole word, any case
    private static final Pattern INTO_KEYWORD = Pattern.compile("\\bINTO\\b", Pattern.CASE_INSENSITIVE);

    // only static methods, so no objects needed
    private QueryValidator() {
    }

    // throws IllegalArgumentException w/ a message if the query isn't allowed
    public static ValidatedQuery validate(String rawInput) {
        if (rawInput == null || rawInput.isBlank()) {
            throw new IllegalArgumentException("The query is empty. Type a SELECT, UPDATE or DELETE statement.");
        }

        // one trailing ; is ok, anything else = multiple statements.
        // stops things like "SELECT * FROM flights; DROP TABLE flights"
        String sql = rawInput.strip();
        if (sql.endsWith(";")) {
            sql = sql.substring(0, sql.length() - 1).strip();
        }
        if (sql.contains(";")) {
            throw new IllegalArgumentException("Only one statement is allowed at a time. Remove the extra semicolon(s).");
        }

        // first word = query type (upper-cased so "select" works too)
        Matcher matcher = LEADING_KEYWORD.matcher(sql);
        String keyword = matcher.find() ? matcher.group(1).toUpperCase(Locale.ROOT) : "";

        QueryType type = switch (keyword) {
            case "SELECT" -> QueryType.SELECT;
            case "UPDATE" -> QueryType.UPDATE;
            case "DELETE" -> QueryType.DELETE;
            default -> throw new IllegalArgumentException(
                    "Unsupported query" + (keyword.isEmpty() ? "" : " '" + keyword + "'")
                            + ". Only SELECT, UPDATE and DELETE are allowed.");
        };

        // block SELECT INTO - it starts with SELECT but writes data instead of just reading it
        if (type == QueryType.SELECT && INTO_KEYWORD.matcher(sql).find()) {
            throw new IllegalArgumentException("SELECT ... INTO is not allowed because it creates a new table.");
        }

        return new ValidatedQuery(type, sql);
    }
}
