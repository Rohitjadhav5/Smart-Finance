package com.finance.util;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

/**
 * Utility for date operations.
 * Demonstrates: Date/Time API, parsing, formatting
 */
public class DateUtils {
    private static final DateTimeFormatter DEFAULT_DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MMM yyyy");

    private static final List<DateTimeFormatter> PARSERS = Arrays.asList(
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("d-M-yyyy"),
            DateTimeFormatter.ofPattern("d/M/yyyy"));

    private DateUtils() {
        // Utility class
    }

    /**
     * Format date for display
     */
    public static String format(LocalDate date) {
        return date != null ? date.format(DISPLAY_FORMAT) : "";
    }

    /**
     * Format date with custom pattern
     */
    public static String format(LocalDate date, String pattern) {
        return date != null ? date.format(DateTimeFormatter.ofPattern(pattern)) : "";
    }

    /**
     * Format YearMonth for display
     */
    public static String formatMonth(YearMonth yearMonth) {
        return yearMonth != null ? yearMonth.format(MONTH_FORMAT) : "";
    }

    /**
     * Parse date from string (tries multiple formats)
     */
    public static LocalDate parse(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }

        String cleaned = dateStr.trim();

        for (DateTimeFormatter parser : PARSERS) {
            try {
                return LocalDate.parse(cleaned, parser);
            } catch (DateTimeParseException ignored) {
                // Try next format
            }
        }

        return null;
    }

    /**
     * Parse or return today's date
     */
    public static LocalDate parseOrToday(String dateStr) {
        LocalDate parsed = parse(dateStr);
        return parsed != null ? parsed : LocalDate.now();
    }

    /**
     * Get current YearMonth
     */
    public static YearMonth currentMonth() {
        return YearMonth.now();
    }

    /**
     * Get previous month
     */
    public static YearMonth previousMonth() {
        return YearMonth.now().minusMonths(1);
    }

    /**
     * Get list of last N months
     */
    public static List<YearMonth> getLastMonths(int count) {
        YearMonth current = YearMonth.now();
        YearMonth[] months = new YearMonth[count];
        for (int i = 0; i < count; i++) {
            months[i] = current.minusMonths(i);
        }
        return Arrays.asList(months);
    }

    /**
     * Check if date is in current month
     */
    public static boolean isCurrentMonth(LocalDate date) {
        if (date == null)
            return false;
        YearMonth dateMonth = YearMonth.from(date);
        return dateMonth.equals(YearMonth.now());
    }

    /**
     * Check if date is in given month
     */
    public static boolean isInMonth(LocalDate date, YearMonth month) {
        if (date == null || month == null)
            return false;
        return YearMonth.from(date).equals(month);
    }

    /**
     * Get first day of month
     */
    public static LocalDate firstDayOfMonth(YearMonth yearMonth) {
        return yearMonth.atDay(1);
    }

    /**
     * Get last day of month
     */
    public static LocalDate lastDayOfMonth(YearMonth yearMonth) {
        return yearMonth.atEndOfMonth();
    }

    /**
     * Get number of days remaining in current month
     */
    public static int daysRemainingInMonth() {
        LocalDate today = LocalDate.now();
        return today.lengthOfMonth() - today.getDayOfMonth();
    }

    /**
     * Get relative date description
     */
    public static String getRelativeDescription(LocalDate date) {
        if (date == null)
            return "";

        LocalDate today = LocalDate.now();
        long daysDiff = java.time.temporal.ChronoUnit.DAYS.between(date, today);

        if (daysDiff == 0)
            return "Today";
        if (daysDiff == 1)
            return "Yesterday";
        if (daysDiff == -1)
            return "Tomorrow";
        if (daysDiff > 0 && daysDiff <= 7)
            return daysDiff + " days ago";
        if (daysDiff < 0 && daysDiff >= -7)
            return "In " + (-daysDiff) + " days";

        return format(date);
    }
}
