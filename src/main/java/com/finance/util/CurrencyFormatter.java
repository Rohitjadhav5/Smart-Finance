package com.finance.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

/**
 * Utility for formatting currency values.
 * Demonstrates: Internationalization, NumberFormat, singleton utility
 */
public class CurrencyFormatter {
    private static final Locale DEFAULT_LOCALE = new Locale("en", "IN");
    private static final Currency DEFAULT_CURRENCY = Currency.getInstance("INR");
    private static final String CURRENCY_SYMBOL = "₹";

    private final NumberFormat currencyFormat;
    private final NumberFormat numberFormat;

    private static volatile CurrencyFormatter instance;

    private CurrencyFormatter() {
        this.currencyFormat = NumberFormat.getCurrencyInstance(DEFAULT_LOCALE);
        this.currencyFormat.setCurrency(DEFAULT_CURRENCY);
        this.numberFormat = NumberFormat.getNumberInstance(DEFAULT_LOCALE);
        this.numberFormat.setMinimumFractionDigits(2);
        this.numberFormat.setMaximumFractionDigits(2);
    }

    public static CurrencyFormatter getInstance() {
        if (instance == null) {
            synchronized (CurrencyFormatter.class) {
                if (instance == null) {
                    instance = new CurrencyFormatter();
                }
            }
        }
        return instance;
    }

    /**
     * Format amount with currency symbol
     */
    public String format(BigDecimal amount) {
        if (amount == null) {
            return CURRENCY_SYMBOL + "0.00";
        }
        return CURRENCY_SYMBOL + numberFormat.format(amount);
    }

    /**
     * Format with sign for display
     */
    public String formatWithSign(BigDecimal amount, boolean isExpense) {
        String sign = isExpense ? "- " : "+ ";
        return sign + format(amount.abs());
    }

    /**
     * Format compact amount (K, L, Cr)
     */
    public String formatCompact(BigDecimal amount) {
        if (amount == null) {
            return CURRENCY_SYMBOL + "0";
        }

        BigDecimal abs = amount.abs();
        String sign = amount.compareTo(BigDecimal.ZERO) < 0 ? "-" : "";

        if (abs.compareTo(BigDecimal.valueOf(10000000)) >= 0) {
            // Crores
            return sign + CURRENCY_SYMBOL +
                    numberFormat.format(abs.divide(BigDecimal.valueOf(10000000), 2, java.math.RoundingMode.HALF_UP))
                    + " Cr";
        } else if (abs.compareTo(BigDecimal.valueOf(100000)) >= 0) {
            // Lakhs
            return sign + CURRENCY_SYMBOL +
                    numberFormat.format(abs.divide(BigDecimal.valueOf(100000), 2, java.math.RoundingMode.HALF_UP))
                    + " L";
        } else if (abs.compareTo(BigDecimal.valueOf(1000)) >= 0) {
            // Thousands
            return sign + CURRENCY_SYMBOL +
                    numberFormat.format(abs.divide(BigDecimal.valueOf(1000), 2, java.math.RoundingMode.HALF_UP)) + " K";
        }

        return sign + format(abs);
    }

    /**
     * Format percentage
     */
    public String formatPercentage(double percentage) {
        return String.format("%.1f%%", percentage);
    }

    /**
     * Parse currency string to BigDecimal
     */
    public BigDecimal parse(String amountStr) {
        if (amountStr == null || amountStr.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }

        String cleaned = amountStr
                .replace(CURRENCY_SYMBOL, "")
                .replace(",", "")
                .replace(" ", "")
                .trim();

        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    public String getCurrencySymbol() {
        return CURRENCY_SYMBOL;
    }
}
