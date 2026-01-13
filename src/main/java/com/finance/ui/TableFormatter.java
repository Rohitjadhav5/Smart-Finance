package com.finance.ui;

import com.finance.model.Transaction;
import com.finance.util.CurrencyFormatter;
import com.finance.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility for formatting tables in console.
 * Demonstrates: String formatting, table rendering
 */
public class TableFormatter {
    private final List<String> headers;
    private final List<Integer> columnWidths;
    private final List<List<String>> rows;
    private final CurrencyFormatter currencyFormatter;

    public TableFormatter(String... headers) {
        this.headers = new ArrayList<>(List.of(headers));
        this.columnWidths = new ArrayList<>();
        this.rows = new ArrayList<>();
        this.currencyFormatter = CurrencyFormatter.getInstance();

        // Initialize column widths based on headers
        for (String header : headers) {
            columnWidths.add(header.length());
        }
    }

    public void addRow(String... values) {
        List<String> row = new ArrayList<>();
        for (int i = 0; i < values.length && i < headers.size(); i++) {
            String value = values[i] != null ? values[i] : "";
            row.add(value);
            // Update column width if needed
            if (value.length() > columnWidths.get(i)) {
                columnWidths.set(i, Math.min(value.length(), 30));
            }
        }
        // Pad with empty values if needed
        while (row.size() < headers.size()) {
            row.add("");
        }
        rows.add(row);
    }

    public void addTransaction(Transaction t, int index) {
        String type = t.getType().isIncome()
                ? ConsoleColors.success("INCOME")
                : ConsoleColors.error("EXPENSE");
        String amount = t.getType().isIncome()
                ? ConsoleColors.income(currencyFormatter.format(t.getAmount()))
                : ConsoleColors.expense(currencyFormatter.format(t.getAmount()));
        String category = t.getCategory() != null
                ? t.getCategory().getDisplayName()
                : "N/A";

        addRow(
                String.valueOf(index),
                DateUtils.getRelativeDescription(t.getTransactionDate()),
                type,
                category,
                amount,
                truncate(t.getDescription(), 20));
    }

    public String render() {
        StringBuilder sb = new StringBuilder();

        // Calculate total width
        int totalWidth = columnWidths.stream().mapToInt(w -> w + 3).sum() + 1;
        String separator = "─".repeat(totalWidth);

        // Top border
        sb.append("┌").append(separator).append("┐\n");

        // Headers
        sb.append("│");
        for (int i = 0; i < headers.size(); i++) {
            sb.append(" ").append(padRight(ConsoleColors.header(headers.get(i)),
                    columnWidths.get(i))).append(" │");
        }
        sb.append("\n");

        // Header separator
        sb.append("├").append(separator).append("┤\n");

        // Rows
        if (rows.isEmpty()) {
            String emptyMsg = "No data available";
            int padding = (totalWidth - emptyMsg.length()) / 2;
            sb.append("│").append(" ".repeat(padding)).append(emptyMsg)
                    .append(" ".repeat(totalWidth - padding - emptyMsg.length())).append("│\n");
        } else {
            for (List<String> row : rows) {
                sb.append("│");
                for (int i = 0; i < row.size(); i++) {
                    sb.append(" ").append(padRight(row.get(i), columnWidths.get(i))).append(" │");
                }
                sb.append("\n");
            }
        }

        // Bottom border
        sb.append("└").append(separator).append("┘\n");

        return sb.toString();
    }

    public String renderSimple() {
        StringBuilder sb = new StringBuilder();

        // Headers
        for (int i = 0; i < headers.size(); i++) {
            sb.append(padRight(headers.get(i), columnWidths.get(i) + 2));
        }
        sb.append("\n");

        // Separator
        sb.append("-".repeat(columnWidths.stream().mapToInt(w -> w + 2).sum())).append("\n");

        // Rows
        for (List<String> row : rows) {
            for (int i = 0; i < row.size(); i++) {
                sb.append(padRight(row.get(i), columnWidths.get(i) + 2));
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    private String padRight(String str, int length) {
        if (str == null)
            str = "";
        // Account for ANSI codes in length calculation
        int visibleLength = str.replaceAll("\u001B\\[[;\\d]*m", "").length();
        int padding = length - visibleLength;
        return str + " ".repeat(Math.max(0, padding));
    }

    private String truncate(String str, int maxLength) {
        if (str == null)
            return "";
        return str.length() > maxLength ? str.substring(0, maxLength - 2) + ".." : str;
    }

    public void clear() {
        rows.clear();
    }

    public int getRowCount() {
        return rows.size();
    }

    /**
     * Create a simple key-value display
     */
    public static String keyValue(String key, String value) {
        return String.format("  %-20s: %s", key, value);
    }

    /**
     * Create a progress bar
     */
    public static String progressBar(double percentage, int width) {
        int filled = (int) (percentage / 100.0 * width);
        int empty = width - filled;

        String bar = "█".repeat(Math.max(0, Math.min(filled, width))) +
                "░".repeat(Math.max(0, Math.min(empty, width)));

        String color = percentage > 100 ? ConsoleColors.RED
                : percentage > 80 ? ConsoleColors.YELLOW
                        : ConsoleColors.GREEN;

        return color + bar + ConsoleColors.RESET + String.format(" %.1f%%", percentage);
    }
}
