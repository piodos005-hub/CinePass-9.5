package com.cinepass.util;

/** Helpers for printing aligned console tables. */
public final class TableUtil {

    private TableUtil() {
    }

    /** Builds a horizontal border such as +----+------+ for the given column widths. */
    public static String line(int... widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : widths) {
            sb.append("-".repeat(w + 2)).append("+");
        }
        return sb.toString();
    }

    /** Trims text to at most max characters so it fits a table column. */
    public static String cut(String text, int max) {
        return text.length() > max ? text.substring(0, max) : text;
    }
}
