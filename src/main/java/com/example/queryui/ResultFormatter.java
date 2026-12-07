package com.example.queryui;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// turns a ResultSet into a text table for the results box
public final class ResultFormatter {

    // cap rows so big tables don't freeze the window
    public static final int MAX_ROWS = 500;

    // longer values get cut off with ...
    private static final int MAX_COLUMN_WIDTH = 40;

    // only static methods, so no objects needed
    private ResultFormatter() {
    }

    public static String format(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int columnCount = meta.getColumnCount();

        // jdbc columns start at 1, arrays at 0 - hence c + 1.
        // getColumnLabel so aliases show (e.g. "COUNT(*) AS total" -> "total")
        String[] headers = new String[columnCount];
        for (int c = 0; c < columnCount; c++) {
            headers[c] = meta.getColumnLabel(c + 1);
        }

        // read rows, nulls show as "NULL".
        // all rows are read first because column widths depend on every value
        List<String[]> rows = new ArrayList<>();
        boolean truncated = false;
        while (rs.next()) {
            if (rows.size() == MAX_ROWS) {
                truncated = true;
                break;
            }
            String[] row = new String[columnCount];
            for (int c = 0; c < columnCount; c++) {
                Object value = rs.getObject(c + 1);
                row[c] = (value == null) ? "NULL" : value.toString();
            }
            rows.add(row);
        }

        // column width = longest value (up to the max)
        int[] widths = new int[columnCount];
        for (int c = 0; c < columnCount; c++) {
            widths[c] = Math.max(1, Math.min(headers[c].length(), MAX_COLUMN_WIDTH));
            for (String[] row : rows) {
                widths[c] = Math.max(widths[c], Math.min(row[c].length(), MAX_COLUMN_WIDTH));
            }
        }

        // header, separator line, then the rows
        StringBuilder out = new StringBuilder();
        appendLine(out, headers, widths);
        for (int c = 0; c < columnCount; c++) {
            out.append("-".repeat(widths[c] + 2));   // +2 for the space on each side of a cell
            if (c < columnCount - 1) {
                out.append('+');
            }
        }
        out.append('\n');
        for (String[] row : rows) {
            appendLine(out, row, widths);
        }

        out.append('\n').append(rows.size()).append(rows.size() == 1 ? " row" : " rows").append(" returned.");
        if (truncated) {
            out.append(" Showing only the first ").append(MAX_ROWS).append(" rows.");
        }
        return out.toString();
    }

    // one table line: " value | value | value "
    private static void appendLine(StringBuilder out, String[] cells, int[] widths) {
        for (int c = 0; c < cells.length; c++) {
            out.append(' ').append(fit(cells[c], widths[c])).append(' ');
            if (c < cells.length - 1) {
                out.append('|');
            }
        }
        out.append('\n');
    }

    // pad or cut to exactly width chars so the columns line up
    private static String fit(String text, int width) {
        String shown = (text.length() > width) ? text.substring(0, width - 3) + "..." : text;
        return shown + " ".repeat(width - shown.length());
    }
}
