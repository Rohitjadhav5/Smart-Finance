package com.finance.service;

import com.finance.dao.TransactionDAO;
import com.finance.model.ExpenseSummary;
import com.finance.model.Transaction;
import com.finance.model.TransactionType;
import com.finance.util.CurrencyFormatter;
import com.finance.util.DateUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for generating financial reports and analytics.
 * Demonstrates: Data aggregation, stream operations, report generation
 */
public class ReportService {
    private final TransactionDAO transactionDAO;
    private final CurrencyFormatter currencyFormatter;

    public ReportService() {
        this.transactionDAO = new TransactionDAO();
        this.currencyFormatter = CurrencyFormatter.getInstance();
    }

    /**
     * Generate monthly expense summary
     */
    public ExpenseSummary getMonthlySummary(Long userId, YearMonth month) {
        List<Transaction> transactions = transactionDAO.findByUserIdAndMonth(userId, month);
        ExpenseSummary summary = new ExpenseSummary(month);

        for (Transaction t : transactions) {
            summary.addTransaction(t);
        }

        return summary;
    }

    /**
     * Generate yearly summary
     */
    public YearlySummary getYearlySummary(Long userId, int year) {
        List<ExpenseSummary> monthlySummaries = new ArrayList<>();

        for (int month = 1; month <= 12; month++) {
            YearMonth ym = YearMonth.of(year, month);
            if (ym.isAfter(YearMonth.now())) {
                break;
            }
            monthlySummaries.add(getMonthlySummary(userId, ym));
        }

        return new YearlySummary(year, monthlySummaries);
    }

    /**
     * Get category-wise expense breakdown for a period
     */
    public Map<String, CategoryStats> getCategoryBreakdown(Long userId, YearMonth month) {
        List<Transaction> transactions = transactionDAO.findByUserIdAndMonth(userId, month);
        Map<String, CategoryStats> breakdown = new LinkedHashMap<>();

        BigDecimal totalExpense = BigDecimal.ZERO;

        // First pass: calculate totals
        Map<String, BigDecimal> categoryTotals = new LinkedHashMap<>();
        Map<String, Integer> categoryCounts = new LinkedHashMap<>();

        for (Transaction t : transactions) {
            if (t.getType() == TransactionType.EXPENSE) {
                String categoryName = t.getCategory() != null ? t.getCategory().getName() : "Uncategorized";
                categoryTotals.merge(categoryName, t.getAmount(), BigDecimal::add);
                categoryCounts.merge(categoryName, 1, Integer::sum);
                totalExpense = totalExpense.add(t.getAmount());
            }
        }

        // Second pass: create stats with percentages
        final BigDecimal finalTotal = totalExpense;
        categoryTotals.forEach((category, amount) -> {
            double percentage = finalTotal.compareTo(BigDecimal.ZERO) > 0
                    ? amount.divide(finalTotal, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue()
                    : 0;
            breakdown.put(category, new CategoryStats(category, amount,
                    categoryCounts.get(category), percentage));
        });

        // Sort by amount descending
        return breakdown.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().getAmount().compareTo(e1.getValue().getAmount()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (e1, e2) -> e1, LinkedHashMap::new));
    }

    /**
     * Get spending trend over months
     */
    public List<MonthlyTrend> getSpendingTrend(Long userId, int months) {
        List<MonthlyTrend> trends = new ArrayList<>();
        YearMonth currentMonth = YearMonth.now();

        BigDecimal previousExpense = null;

        for (int i = months - 1; i >= 0; i--) {
            YearMonth month = currentMonth.minusMonths(i);
            BigDecimal income = transactionDAO.getTotalIncome(userId, month);
            BigDecimal expense = transactionDAO.getTotalExpense(userId, month);

            double changePercent = 0;
            if (previousExpense != null && previousExpense.compareTo(BigDecimal.ZERO) > 0) {
                changePercent = expense.subtract(previousExpense)
                        .divide(previousExpense, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .doubleValue();
            }

            trends.add(new MonthlyTrend(month, income, expense, changePercent));
            previousExpense = expense;
        }

        return trends;
    }

    /**
     * Generate ASCII bar chart for category breakdown
     */
    public String generateCategoryChart(Map<String, CategoryStats> breakdown, int maxWidth) {
        StringBuilder chart = new StringBuilder();

        if (breakdown.isEmpty()) {
            return "No expense data available";
        }

        BigDecimal maxAmount = breakdown.values().stream()
                .map(CategoryStats::getAmount)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ONE);

        for (Map.Entry<String, CategoryStats> entry : breakdown.entrySet()) {
            CategoryStats stats = entry.getValue();
            int barLength = maxAmount.compareTo(BigDecimal.ZERO) > 0
                    ? stats.getAmount().multiply(BigDecimal.valueOf(maxWidth))
                            .divide(maxAmount, 0, RoundingMode.HALF_UP).intValue()
                    : 0;

            String bar = "█".repeat(Math.max(1, barLength));
            chart.append(String.format("%-15s %s %s (%.1f%%)\n",
                    truncate(stats.getCategoryName(), 14),
                    bar,
                    currencyFormatter.format(stats.getAmount()),
                    stats.getPercentage()));
        }

        return chart.toString();
    }

    /**
     * Get top expense categories
     */
    public List<CategoryStats> getTopExpenseCategories(Long userId, YearMonth month, int limit) {
        Map<String, CategoryStats> breakdown = getCategoryBreakdown(userId, month);
        return breakdown.values().stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Calculate average daily spending for a month
     */
    public BigDecimal getAverageDailySpending(Long userId, YearMonth month) {
        BigDecimal totalExpense = transactionDAO.getTotalExpense(userId, month);
        int daysInMonth = month.lengthOfMonth();

        // If current month, use days elapsed
        if (month.equals(YearMonth.now())) {
            daysInMonth = java.time.LocalDate.now().getDayOfMonth();
        }

        if (daysInMonth == 0) {
            return BigDecimal.ZERO;
        }

        return totalExpense.divide(BigDecimal.valueOf(daysInMonth), 2, RoundingMode.HALF_UP);
    }

    /**
     * Get income vs expense comparison
     */
    public IncomeExpenseComparison getIncomeExpenseComparison(Long userId, YearMonth month) {
        BigDecimal income = transactionDAO.getTotalIncome(userId, month);
        BigDecimal expense = transactionDAO.getTotalExpense(userId, month);
        return new IncomeExpenseComparison(month, income, expense);
    }

    private String truncate(String str, int maxLength) {
        if (str == null)
            return "";
        return str.length() > maxLength ? str.substring(0, maxLength - 2) + ".." : str;
    }

    // Inner classes for report data

    public static class CategoryStats {
        private final String categoryName;
        private final BigDecimal amount;
        private final int transactionCount;
        private final double percentage;

        public CategoryStats(String categoryName, BigDecimal amount, int count, double percentage) {
            this.categoryName = categoryName;
            this.amount = amount;
            this.transactionCount = count;
            this.percentage = percentage;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public int getTransactionCount() {
            return transactionCount;
        }

        public double getPercentage() {
            return percentage;
        }
    }

    public static class MonthlyTrend {
        private final YearMonth month;
        private final BigDecimal income;
        private final BigDecimal expense;
        private final double changePercent;

        public MonthlyTrend(YearMonth month, BigDecimal income, BigDecimal expense, double changePercent) {
            this.month = month;
            this.income = income;
            this.expense = expense;
            this.changePercent = changePercent;
        }

        public YearMonth getMonth() {
            return month;
        }

        public BigDecimal getIncome() {
            return income;
        }

        public BigDecimal getExpense() {
            return expense;
        }

        public double getChangePercent() {
            return changePercent;
        }

        public BigDecimal getBalance() {
            return income.subtract(expense);
        }

        public String getMonthDisplay() {
            return DateUtils.formatMonth(month);
        }
    }

    public static class IncomeExpenseComparison {
        private final YearMonth month;
        private final BigDecimal income;
        private final BigDecimal expense;

        public IncomeExpenseComparison(YearMonth month, BigDecimal income, BigDecimal expense) {
            this.month = month;
            this.income = income;
            this.expense = expense;
        }

        public YearMonth getMonth() {
            return month;
        }

        public BigDecimal getIncome() {
            return income;
        }

        public BigDecimal getExpense() {
            return expense;
        }

        public BigDecimal getBalance() {
            return income.subtract(expense);
        }

        public double getSavingsRate() {
            if (income.compareTo(BigDecimal.ZERO) == 0)
                return 0;
            return getBalance().divide(income, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)).doubleValue();
        }

        public boolean isPositive() {
            return getBalance().compareTo(BigDecimal.ZERO) >= 0;
        }
    }

    public static class YearlySummary {
        private final int year;
        private final List<ExpenseSummary> monthlySummaries;

        public YearlySummary(int year, List<ExpenseSummary> monthlySummaries) {
            this.year = year;
            this.monthlySummaries = monthlySummaries;
        }

        public int getYear() {
            return year;
        }

        public List<ExpenseSummary> getMonthlySummaries() {
            return monthlySummaries;
        }

        public BigDecimal getTotalIncome() {
            return monthlySummaries.stream()
                    .map(ExpenseSummary::getTotalIncome)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        public BigDecimal getTotalExpense() {
            return monthlySummaries.stream()
                    .map(ExpenseSummary::getTotalExpense)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        public BigDecimal getNetSavings() {
            return getTotalIncome().subtract(getTotalExpense());
        }

        public BigDecimal getAverageMonthlyExpense() {
            if (monthlySummaries.isEmpty())
                return BigDecimal.ZERO;
            return getTotalExpense().divide(
                    BigDecimal.valueOf(monthlySummaries.size()), 2, RoundingMode.HALF_UP);
        }

        public int getTotalTransactions() {
            return monthlySummaries.stream()
                    .mapToInt(ExpenseSummary::getTransactionCount)
                    .sum();
        }
    }
}
