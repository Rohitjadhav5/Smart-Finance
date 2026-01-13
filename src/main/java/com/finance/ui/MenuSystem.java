package com.finance.ui;

import com.finance.dao.CategoryDAO;
import com.finance.exception.FinanceException;
import com.finance.model.*;
import com.finance.service.*;
import com.finance.util.CurrencyFormatter;
import com.finance.util.DateUtils;
import com.finance.util.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static com.finance.ui.ConsoleColors.*;

/**
 * Main menu system for the console application.
 * Demonstrates: User interaction, menu-driven interface, input handling
 */
public class MenuSystem {
    private final Scanner scanner;
    private final UserService userService;
    private final TransactionService transactionService;
    private final BudgetService budgetService;
    private final PredictionService predictionService;
    private final ReportService reportService;
    private final CategoryDAO categoryDAO;
    private final CurrencyFormatter currencyFormatter;

    private boolean running = true;

    public MenuSystem() {
        this.scanner = new Scanner(System.in);
        this.userService = new UserService();
        this.transactionService = new TransactionService();
        this.budgetService = new BudgetService();
        this.predictionService = new PredictionService();
        this.reportService = new ReportService();
        this.categoryDAO = new CategoryDAO();
        this.currencyFormatter = CurrencyFormatter.getInstance();
    }

    public void start() {
        printWelcome();

        while (running) {
            if (!userService.isLoggedIn()) {
                showAuthMenu();
            } else {
                showMainMenu();
            }
        }

        printGoodbye();
    }

    private void printWelcome() {
        clearScreen();
        System.out.println(CYAN_BOLD);
        System.out.println("╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                               ║");
        System.out.println("║        💰 SMART PERSONAL FINANCE SYSTEM 💰                  ║");
        System.out.println("║                                                               ║");
        System.out.println("║        Track • Budget • Predict • Save                        ║");
        System.out.println("║                                                               ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝");
        System.out.println(RESET);
        System.out.println();
    }

    private void printGoodbye() {
        System.out.println("\n" + CYAN_BOLD + "Thank you for using Smart Finance! Goodbye! 👋" + RESET);
    }

    // ==================== Authentication Menu ====================

    private void showAuthMenu() {
        System.out.println(header("\n━━━━━━━━━━━━ Welcome ━━━━━━━━━━━━\n"));
        System.out.println(menu("  1. Login"));
        System.out.println(menu("  2. Register"));
        System.out.println(menu("  0. Exit"));
        System.out.println();

        int choice = readChoice(0, 2);

        switch (choice) {
            case 1 -> handleLogin();
            case 2 -> handleRegister();
            case 0 -> running = false;
        }
    }

    private void handleLogin() {
        System.out.println(header("\n━━━━━━━━━━━━ Login ━━━━━━━━━━━━\n"));

        System.out.print("Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        try {
            User user = userService.login(username, password);
            System.out.println(success("\n✓ Welcome back, " +
                    (user.getFullName() != null ? user.getFullName() : user.getUsername()) + "!"));
            pause();
        } catch (FinanceException e) {
            System.out.println(error("\n✗ " + e.getMessage()));
            pause();
        }
    }

    private void handleRegister() {
        System.out.println(header("\n━━━━━━━━━━━━ Register ━━━━━━━━━━━━\n"));

        System.out.print("Username (3-20 chars, alphanumeric): ");
        String username = scanner.nextLine().trim();

        System.out.print("Password (min 6 chars): ");
        String password = scanner.nextLine();

        System.out.print("Email (optional): ");
        String email = scanner.nextLine().trim();

        System.out.print("Full Name (optional): ");
        String fullName = scanner.nextLine().trim();

        try {
            User user = userService.register(username, password,
                    email.isEmpty() ? null : email,
                    fullName.isEmpty() ? null : fullName);
            System.out.println(success("\n✓ Account created successfully!"));
            System.out.println(info("You can now login with your credentials."));
            pause();
        } catch (FinanceException e) {
            System.out.println(error("\n✗ " + e.getMessage()));
            pause();
        }
    }

    // ==================== Main Menu ====================

    private void showMainMenu() {
        User user = userService.getCurrentUser();
        YearMonth currentMonth = YearMonth.now();

        clearScreen();
        System.out.println(header("━━━━━━━━━━━━ Smart Finance ━━━━━━━━━━━━"));
        System.out.println(info("Logged in as: " + user.getUsername() +
                " | " + DateUtils.formatMonth(currentMonth)));

        // Quick summary
        showQuickSummary(user.getId(), currentMonth);

        System.out.println(header("\n━━━━━━━━━━━━ Main Menu ━━━━━━━━━━━━\n"));
        System.out.println(menu("  1. 💸 Add Transaction"));
        System.out.println(menu("  2. 📋 View Transactions"));
        System.out.println(menu("  3. 📊 Reports & Analytics"));
        System.out.println(menu("  4. 💰 Budget Management"));
        System.out.println(menu("  5. 🔮 Expense Prediction"));
        System.out.println(menu("  6. ⚙️  Settings"));
        System.out.println(menu("  0. 🚪 Logout"));
        System.out.println();

        int choice = readChoice(0, 6);

        switch (choice) {
            case 1 -> showAddTransactionMenu();
            case 2 -> showTransactionsMenu();
            case 3 -> showReportsMenu();
            case 4 -> showBudgetMenu();
            case 5 -> showPredictionMenu();
            case 6 -> showSettingsMenu();
            case 0 -> {
                userService.logout();
                System.out.println(info("\nLogged out successfully."));
                pause();
            }
        }
    }

    private void showQuickSummary(Long userId, YearMonth month) {
        System.out.println();
        BigDecimal income = transactionService.getTotalIncome(userId, month);
        BigDecimal expense = transactionService.getTotalExpense(userId, month);
        BigDecimal balance = income.subtract(expense);

        System.out.println("┌─────────────────────────────────────────────────┐");
        System.out.printf("│  Income: %s%25s%s  │%n", GREEN, currencyFormatter.format(income), RESET);
        System.out.printf("│  Expense: %s%24s%s  │%n", RED, currencyFormatter.format(expense), RESET);
        System.out.printf("│  Balance: %s%24s%s  │%n",
                balance.compareTo(BigDecimal.ZERO) >= 0 ? GREEN : RED,
                currencyFormatter.format(balance), RESET);
        System.out.println("└─────────────────────────────────────────────────┘");
    }

    // ==================== Transaction Menu ====================

    private void showAddTransactionMenu() {
        System.out.println(header("\n━━━━━━━━━━━ Add Transaction ━━━━━━━━━━━\n"));
        System.out.println(menu("  1. Add Income"));
        System.out.println(menu("  2. Add Expense"));
        System.out.println(menu("  0. Back"));
        System.out.println();

        int choice = readChoice(0, 2);

        switch (choice) {
            case 1 -> addTransaction(TransactionType.INCOME);
            case 2 -> addTransaction(TransactionType.EXPENSE);
        }
    }

    private void addTransaction(TransactionType type) {
        Long userId = userService.getCurrentUser().getId();

        System.out.println(header("\n━━━ Add " + type.getDisplayName() + " ━━━\n"));

        // Show categories
        List<Category> categories = categoryDAO.findByType(type);
        System.out.println("Select Category:");
        for (int i = 0; i < categories.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, categories.get(i).getDisplayName());
        }
        System.out.println();

        int catChoice = readChoice(1, categories.size()) - 1;
        Category category = categories.get(catChoice);

        // Amount
        System.out.print("\nAmount (" + currencyFormatter.getCurrencySymbol() + "): ");
        String amountStr = scanner.nextLine().trim();
        BigDecimal amount = InputValidator.parseAmount(amountStr);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println(error("Invalid amount!"));
            pause();
            return;
        }

        // Description
        System.out.print("Description (optional): ");
        String description = scanner.nextLine().trim();

        // Date
        System.out.print("Date (dd-mm-yyyy, Enter for today): ");
        String dateStr = scanner.nextLine().trim();
        LocalDate date = dateStr.isEmpty() ? LocalDate.now() : DateUtils.parse(dateStr);

        if (date == null) {
            date = LocalDate.now();
        }

        try {
            Transaction transaction = transactionService.addTransaction(
                    userId, category.getId(), amount, type, description, date);

            System.out.println(success("\n✓ " + type.getDisplayName() + " added successfully!"));
            System.out.println(info("  Category: " + category.getDisplayName()));
            System.out.println(info("  Amount: " + currencyFormatter.format(amount)));
            System.out.println(info("  Date: " + DateUtils.format(date)));
        } catch (Exception e) {
            System.out.println(error("\n✗ Error: " + e.getMessage()));
        }

        pause();
    }

    private void showTransactionsMenu() {
        Long userId = userService.getCurrentUser().getId();

        System.out.println(header("\n━━━━━━━━━━━ Transactions ━━━━━━━━━━━\n"));
        System.out.println(menu("  1. Recent Transactions"));
        System.out.println(menu("  2. This Month"));
        System.out.println(menu("  3. Search"));
        System.out.println(menu("  0. Back"));
        System.out.println();

        int choice = readChoice(0, 3);

        switch (choice) {
            case 1 -> showRecentTransactions(userId);
            case 2 -> showMonthlyTransactions(userId, YearMonth.now());
            case 3 -> searchTransactions(userId);
        }
    }

    private void showRecentTransactions(Long userId) {
        List<Transaction> transactions = transactionService.getRecentTransactions(userId, 10);

        System.out.println(header("\n━━━━━━━━━━━ Recent Transactions ━━━━━━━━━━━\n"));

        TableFormatter table = new TableFormatter("#", "Date", "Type", "Category", "Amount", "Description");
        int index = 1;
        for (Transaction t : transactions) {
            table.addTransaction(t, index++);
        }
        System.out.println(table.render());

        pause();
    }

    private void showMonthlyTransactions(Long userId, YearMonth month) {
        List<Transaction> transactions = transactionService.getMonthlyTransactions(userId, month);

        System.out.println(header("\n━━━ Transactions for " + DateUtils.formatMonth(month) + " ━━━\n"));

        TableFormatter table = new TableFormatter("#", "Date", "Type", "Category", "Amount", "Description");
        int index = 1;
        for (Transaction t : transactions) {
            table.addTransaction(t, index++);
        }
        System.out.println(table.render());

        pause();
    }

    private void searchTransactions(Long userId) {
        System.out.print("\nSearch keyword: ");
        String keyword = scanner.nextLine().trim();

        if (keyword.isEmpty()) {
            return;
        }

        List<Transaction> transactions = transactionService.searchByDescription(userId, keyword);

        System.out.println(header("\n━━━ Search Results for '" + keyword + "' ━━━\n"));

        TableFormatter table = new TableFormatter("#", "Date", "Type", "Category", "Amount", "Description");
        int index = 1;
        for (Transaction t : transactions) {
            table.addTransaction(t, index++);
        }
        System.out.println(table.render());
        System.out.println(info("Found " + transactions.size() + " transactions."));

        pause();
    }

    // ==================== Reports Menu ====================

    private void showReportsMenu() {
        Long userId = userService.getCurrentUser().getId();

        System.out.println(header("\n━━━━━━━━━━━ Reports & Analytics ━━━━━━━━━━━\n"));
        System.out.println(menu("  1. Monthly Summary"));
        System.out.println(menu("  2. Category Breakdown"));
        System.out.println(menu("  3. Spending Trend"));
        System.out.println(menu("  4. Income vs Expense"));
        System.out.println(menu("  0. Back"));
        System.out.println();

        int choice = readChoice(0, 4);

        switch (choice) {
            case 1 -> showMonthlySummary(userId);
            case 2 -> showCategoryBreakdown(userId);
            case 3 -> showSpendingTrend(userId);
            case 4 -> showIncomeExpense(userId);
        }
    }

    private void showMonthlySummary(Long userId) {
        YearMonth month = YearMonth.now();
        ExpenseSummary summary = reportService.getMonthlySummary(userId, month);

        System.out.println(header("\n━━━ Monthly Summary: " + DateUtils.formatMonth(month) + " ━━━\n"));

        System.out.println(TableFormatter.keyValue("Total Income",
                ConsoleColors.income(currencyFormatter.format(summary.getTotalIncome()))));
        System.out.println(TableFormatter.keyValue("Total Expense",
                ConsoleColors.expense(currencyFormatter.format(summary.getTotalExpense()))));
        System.out.println(TableFormatter.keyValue("Net Savings",
                (summary.isProfitable() ? ConsoleColors.success("+") : ConsoleColors.error("-")) +
                        currencyFormatter.format(summary.getNetSavings().abs())));
        System.out.println(TableFormatter.keyValue("Savings Rate",
                String.format("%.1f%%", summary.getSavingsRate())));
        System.out.println(TableFormatter.keyValue("Transactions",
                String.valueOf(summary.getTransactionCount())));
        System.out.println(TableFormatter.keyValue("Top Category",
                summary.getTopExpenseCategory()));
        System.out.println(TableFormatter.keyValue("Daily Average",
                currencyFormatter.format(reportService.getAverageDailySpending(userId, month))));

        pause();
    }

    private void showCategoryBreakdown(Long userId) {
        YearMonth month = YearMonth.now();
        Map<String, ReportService.CategoryStats> breakdown = reportService.getCategoryBreakdown(userId, month);

        System.out.println(header("\n━━━ Category Breakdown: " + DateUtils.formatMonth(month) + " ━━━\n"));
        System.out.println(reportService.generateCategoryChart(breakdown, 20));

        pause();
    }

    private void showSpendingTrend(Long userId) {
        List<ReportService.MonthlyTrend> trends = reportService.getSpendingTrend(userId, 6);

        System.out.println(header("\n━━━ 6-Month Spending Trend ━━━\n"));

        for (ReportService.MonthlyTrend trend : trends) {
            String changeStr = trend.getChangePercent() == 0 ? ""
                    : String.format(" (%s%.1f%%)",
                            trend.getChangePercent() > 0 ? "+" : "", trend.getChangePercent());
            String color = trend.getChangePercent() > 10 ? RED
                    : trend.getChangePercent() < -10 ? GREEN : YELLOW;

            System.out.printf("  %-10s: %s%s%s%n",
                    trend.getMonthDisplay(),
                    currencyFormatter.format(trend.getExpense()),
                    color + changeStr + RESET,
                    trend.getBalance().compareTo(BigDecimal.ZERO) >= 0
                            ? success(" ✓")
                            : error(" ✗"));
        }

        pause();
    }

    private void showIncomeExpense(Long userId) {
        YearMonth month = YearMonth.now();
        ReportService.IncomeExpenseComparison comparison = reportService.getIncomeExpenseComparison(userId, month);

        System.out.println(header("\n━━━ Income vs Expense: " + DateUtils.formatMonth(month) + " ━━━\n"));

        BigDecimal total = comparison.getIncome().add(comparison.getExpense());
        if (total.compareTo(BigDecimal.ZERO) > 0) {
            double incomePercent = comparison.getIncome().divide(total, 4,
                    java.math.RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue();
            double expensePercent = 100 - incomePercent;

            System.out.println("Income:  " + GREEN + "█".repeat((int) (incomePercent / 5)) + RESET +
                    " " + currencyFormatter.format(comparison.getIncome()));
            System.out.println("Expense: " + RED + "█".repeat((int) (expensePercent / 5)) + RESET +
                    " " + currencyFormatter.format(comparison.getExpense()));
        }

        System.out.println();
        System.out.println(TableFormatter.keyValue("Balance",
                (comparison.isPositive() ? ConsoleColors.success("+") : ConsoleColors.error("-")) +
                        currencyFormatter.format(comparison.getBalance().abs())));
        System.out.println(TableFormatter.keyValue("Savings Rate",
                String.format("%.1f%%", comparison.getSavingsRate())));

        pause();
    }

    // ==================== Budget Menu ====================

    private void showBudgetMenu() {
        Long userId = userService.getCurrentUser().getId();
        YearMonth month = YearMonth.now();

        System.out.println(header("\n━━━━━━━━━━━ Budget Management ━━━━━━━━━━━\n"));
        System.out.println(menu("  1. View Budgets"));
        System.out.println(menu("  2. Add Budget"));
        System.out.println(menu("  3. Budget Alerts"));
        System.out.println(menu("  0. Back"));
        System.out.println();

        int choice = readChoice(0, 3);

        switch (choice) {
            case 1 -> showBudgets(userId, month);
            case 2 -> addBudget(userId, month);
            case 3 -> showBudgetAlerts(userId, month);
        }
    }

    private void showBudgets(Long userId, YearMonth month) {
        List<Budget> budgets = budgetService.getBudgetsForPeriod(userId, month);

        System.out.println(header("\n━━━ Budgets for " + DateUtils.formatMonth(month) + " ━━━\n"));

        if (budgets.isEmpty()) {
            System.out.println(warning("No budgets set for this month."));
            System.out.println(info("Use 'Add Budget' to create one."));
        } else {
            for (Budget budget : budgets) {
                String categoryName = budget.getCategory() != null
                        ? budget.getCategory().getDisplayName()
                        : "All Categories";

                System.out.println(highlight(categoryName));
                System.out.println("  Budget: " + currencyFormatter.format(budget.getAmount()));
                System.out.println("  Spent:  " + currencyFormatter.format(budget.getSpentAmount()));
                System.out.println("  " + TableFormatter.progressBar(budget.getUsagePercentage(), 30));
                System.out.println();
            }
        }

        // Overall status
        BudgetService.BudgetStatus status = budgetService.getOverallStatus(userId, month);
        System.out.println(header("Overall Status:"));
        System.out.println("  Total Budget: " + currencyFormatter.format(status.getTotalBudget()));
        System.out.println("  Total Spent:  " + currencyFormatter.format(status.getTotalSpent()));
        System.out.println("  Remaining:    " + currencyFormatter.format(status.getRemaining()));

        pause();
    }

    private void addBudget(Long userId, YearMonth month) {
        System.out.println(header("\n━━━ Add Budget ━━━\n"));

        List<Category> categories = categoryDAO.findByType(TransactionType.EXPENSE);
        System.out.println("Select Category:");
        for (int i = 0; i < categories.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, categories.get(i).getDisplayName());
        }
        System.out.println();

        int catChoice = readChoice(1, categories.size()) - 1;
        Category category = categories.get(catChoice);

        System.out.print("Budget Amount (" + currencyFormatter.getCurrencySymbol() + "): ");
        String amountStr = scanner.nextLine().trim();
        BigDecimal amount = InputValidator.parseAmount(amountStr);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println(error("Invalid amount!"));
            pause();
            return;
        }

        try {
            Budget budget = budgetService.createBudget(userId, category.getId(), amount, month);
            System.out.println(success("\n✓ Budget created successfully!"));
        } catch (Exception e) {
            System.out.println(error("\n✗ Error: " + e.getMessage()));
        }

        pause();
    }

    private void showBudgetAlerts(Long userId, YearMonth month) {
        System.out.println(header("\n━━━ Budget Alerts ━━━\n"));

        List<Budget> exceeded = budgetService.getExceededBudgets(userId, month);
        List<Budget> nearLimit = budgetService.getNearLimitBudgets(userId, month);

        if (exceeded.isEmpty() && nearLimit.isEmpty()) {
            System.out.println(success("✓ All budgets are within limits! Great job!"));
        } else {
            if (!exceeded.isEmpty()) {
                System.out.println(error("⚠ EXCEEDED BUDGETS:"));
                for (Budget b : exceeded) {
                    String cat = b.getCategory() != null ? b.getCategory().getName() : "General";
                    System.out.println(error("  • " + cat + ": " +
                            currencyFormatter.format(b.getSpentAmount()) + " / " +
                            currencyFormatter.format(b.getAmount()) +
                            " (+" + currencyFormatter.format(b.getRemainingAmount().abs()) + " over)"));
                }
                System.out.println();
            }

            if (!nearLimit.isEmpty()) {
                System.out.println(warning("⚠ NEAR LIMIT (>80%):"));
                for (Budget b : nearLimit) {
                    String cat = b.getCategory() != null ? b.getCategory().getName() : "General";
                    System.out.println(warning("  • " + cat + ": " +
                            String.format("%.1f%%", b.getUsagePercentage()) + " used"));
                }
            }
        }

        pause();
    }

    // ==================== Prediction Menu ====================

    private void showPredictionMenu() {
        Long userId = userService.getCurrentUser().getId();

        System.out.println(header("\n━━━━━━━━━━━ Expense Prediction ━━━━━━━━━━━\n"));
        System.out.println(menu("  1. Simple Prediction"));
        System.out.println(menu("  2. Detailed Analysis"));
        System.out.println(menu("  3. Category Predictions"));
        System.out.println(menu("  0. Back"));
        System.out.println();

        int choice = readChoice(0, 3);

        switch (choice) {
            case 1 -> showSimplePrediction(userId);
            case 2 -> showDetailedPrediction(userId);
            case 3 -> showCategoryPredictions(userId);
        }
    }

    private void showSimplePrediction(Long userId) {
        System.out.println(header("\n━━━ Next Month Expense Prediction ━━━\n"));

        PredictionService.PredictionResult sma = predictionService.predictWithSMA(userId, 6);

        System.out.println("Based on your last 6 months of spending:");
        System.out.println();
        System.out.println(highlight("  Predicted Expense: " +
                currencyFormatter.format(sma.getPredictedAmount())));
        System.out.println(info("  Algorithm: " + sma.getAlgorithm()));
        System.out.println(info("  Data Points: " + sma.getDataPoints() + " months"));

        pause();
    }

    private void showDetailedPrediction(Long userId) {
        System.out.println(header("\n━━━ Comprehensive Expense Analysis ━━━\n"));

        PredictionService.ComprehensivePrediction prediction = predictionService.getComprehensivePrediction(userId);

        System.out.println("Multiple Prediction Algorithms:\n");
        System.out.println("  1. " + prediction.getSimpleMovingAverage());
        System.out.println("  2. " + prediction.getWeightedMovingAverage());
        System.out.println("  3. " + prediction.getTrendAnalysis());
        System.out.println();

        System.out.println(highlight("  Recommended Prediction: " +
                currencyFormatter.format(prediction.getRecommendedPrediction())));
        System.out.println(info("  Confidence: " + String.format("%.1f%%", prediction.getConfidence())));

        pause();
    }

    private void showCategoryPredictions(Long userId) {
        System.out.println(header("\n━━━ Category-wise Predictions ━━━\n"));

        Map<String, PredictionService.PredictionResult> predictions = predictionService.predictByCategory(userId, 6);

        if (predictions.isEmpty()) {
            System.out.println(warning("Not enough data for category predictions."));
        } else {
            BigDecimal total = BigDecimal.ZERO;
            for (Map.Entry<String, PredictionService.PredictionResult> entry : predictions.entrySet()) {
                System.out.printf("  %-20s: %s%n",
                        entry.getKey(),
                        currencyFormatter.format(entry.getValue().getPredictedAmount()));
                total = total.add(entry.getValue().getPredictedAmount());
            }
            System.out.println();
            System.out.println(highlight("  Total Predicted: " + currencyFormatter.format(total)));
        }

        pause();
    }

    // ==================== Settings Menu ====================

    private void showSettingsMenu() {
        System.out.println(header("\n━━━━━━━━━━━ Settings ━━━━━━━━━━━\n"));
        System.out.println(menu("  1. View Profile"));
        System.out.println(menu("  2. Change Password"));
        System.out.println(menu("  0. Back"));
        System.out.println();

        int choice = readChoice(0, 2);

        switch (choice) {
            case 1 -> showProfile();
            case 2 -> changePassword();
        }
    }

    private void showProfile() {
        User user = userService.getCurrentUser();

        System.out.println(header("\n━━━ Profile ━━━\n"));
        System.out.println(TableFormatter.keyValue("Username", user.getUsername()));
        System.out.println(TableFormatter.keyValue("Email",
                user.getEmail() != null ? user.getEmail() : "Not set"));
        System.out.println(TableFormatter.keyValue("Name",
                user.getFullName() != null ? user.getFullName() : "Not set"));
        System.out.println(TableFormatter.keyValue("Member Since",
                DateUtils.format(user.getCreatedAt().toLocalDate())));
        System.out.println(TableFormatter.keyValue("Total Transactions",
                String.valueOf(transactionService.getTransactionCount(user.getId()))));

        pause();
    }

    private void changePassword() {
        System.out.println(header("\n━━━ Change Password ━━━\n"));

        System.out.print("Current Password: ");
        String oldPassword = scanner.nextLine();

        System.out.print("New Password: ");
        String newPassword = scanner.nextLine();

        System.out.print("Confirm New Password: ");
        String confirmPassword = scanner.nextLine();

        if (!newPassword.equals(confirmPassword)) {
            System.out.println(error("Passwords do not match!"));
            pause();
            return;
        }

        try {
            userService.changePassword(oldPassword, newPassword);
            System.out.println(success("\n✓ Password changed successfully!"));
        } catch (Exception e) {
            System.out.println(error("\n✗ Error: " + e.getMessage()));
        }

        pause();
    }

    // ==================== Utility Methods ====================

    private int readChoice(int min, int max) {
        while (true) {
            System.out.print(CYAN + "Enter choice: " + RESET);
            String input = scanner.nextLine().trim();

            var result = InputValidator.validateMenuChoice(input, min, max);
            if (result.isValid()) {
                return Integer.parseInt(input);
            }
            System.out.println(error(result.getErrorMessage()));
        }
    }

    private void pause() {
        System.out.print(info("\nPress Enter to continue..."));
        scanner.nextLine();
    }

    private void clearScreen() {
        // Works on most terminals
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}
