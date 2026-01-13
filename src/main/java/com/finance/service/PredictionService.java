package com.finance.service;

import com.finance.dao.TransactionDAO;
import com.finance.dsa.datastructures.CustomHashMap;
import com.finance.model.Transaction;
import com.finance.model.TransactionType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.*;

/**
 * Service for expense prediction using various algorithms.
 * Demonstrates: Prediction algorithms, statistical analysis, DSA usage
 * 
 * Algorithms:
 * 1. Simple Moving Average (SMA)
 * 2. Weighted Moving Average (WMA)
 * 3. Linear Trend Analysis
 * 4. Category-wise Prediction
 */
public class PredictionService {
    private final TransactionDAO transactionDAO;
    private static final int DEFAULT_LOOKBACK_MONTHS = 6;

    public PredictionService() {
        this.transactionDAO = new TransactionDAO();
    }

    /**
     * Predict next month's total expense using Simple Moving Average
     * 
     * Formula: SMA = (E1 + E2 + ... + En) / n
     * 
     * @param userId         User ID
     * @param lookbackMonths Number of months to look back
     * @return Predicted expense for next month
     */
    public PredictionResult predictWithSMA(Long userId, int lookbackMonths) {
        List<BigDecimal> monthlyExpenses = getMonthlyExpenses(userId, lookbackMonths);

        if (monthlyExpenses.isEmpty()) {
            return new PredictionResult(BigDecimal.ZERO, "SMA", 0,
                    "No historical data available");
        }

        // Calculate simple average
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal expense : monthlyExpenses) {
            sum = sum.add(expense);
        }

        BigDecimal prediction = sum.divide(
                BigDecimal.valueOf(monthlyExpenses.size()), 2, RoundingMode.HALF_UP);

        return new PredictionResult(prediction, "Simple Moving Average",
                monthlyExpenses.size(),
                String.format("Based on %d months average", monthlyExpenses.size()));
    }

    /**
     * Predict using Weighted Moving Average (more recent months weigh more)
     * 
     * Formula: WMA = (W1*E1 + W2*E2 + ... + Wn*En) / (W1 + W2 + ... + Wn)
     * Where weights increase for recent months
     */
    public PredictionResult predictWithWMA(Long userId, int lookbackMonths) {
        List<BigDecimal> monthlyExpenses = getMonthlyExpenses(userId, lookbackMonths);

        if (monthlyExpenses.isEmpty()) {
            return new PredictionResult(BigDecimal.ZERO, "WMA", 0,
                    "No historical data available");
        }

        // Calculate weighted average (weights: 1, 2, 3, ..., n for oldest to newest)
        BigDecimal weightedSum = BigDecimal.ZERO;
        int totalWeight = 0;
        int n = monthlyExpenses.size();

        for (int i = 0; i < n; i++) {
            int weight = n - i; // Newest month gets highest weight
            weightedSum = weightedSum.add(monthlyExpenses.get(i).multiply(BigDecimal.valueOf(weight)));
            totalWeight += weight;
        }

        BigDecimal prediction = weightedSum.divide(
                BigDecimal.valueOf(totalWeight), 2, RoundingMode.HALF_UP);

        return new PredictionResult(prediction, "Weighted Moving Average",
                monthlyExpenses.size(),
                "Recent months weighted higher");
    }

    /**
     * Predict using Linear Trend Analysis (least squares regression)
     * 
     * Formula: y = mx + b (linear regression)
     * Where m = slope, b = intercept
     */
    public PredictionResult predictWithTrend(Long userId, int lookbackMonths) {
        List<BigDecimal> monthlyExpenses = getMonthlyExpenses(userId, lookbackMonths);

        if (monthlyExpenses.size() < 2) {
            return predictWithSMA(userId, lookbackMonths);
        }

        int n = monthlyExpenses.size();

        // Calculate means
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;

        for (int i = 0; i < n; i++) {
            double x = i + 1;
            double y = monthlyExpenses.get(i).doubleValue();
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
        }

        double meanX = sumX / n;
        double meanY = sumY / n;

        // Calculate slope (m) and intercept (b)
        double numerator = sumXY - (n * meanX * meanY);
        double denominator = sumX2 - (n * meanX * meanX);

        if (Math.abs(denominator) < 0.0001) {
            // No trend, fall back to SMA
            return predictWithSMA(userId, lookbackMonths);
        }

        double slope = numerator / denominator;
        double intercept = meanY - (slope * meanX);

        // Predict for next month (x = n + 1)
        double prediction = slope * (n + 1) + intercept;

        // Ensure prediction is not negative
        prediction = Math.max(0, prediction);

        String trendDirection = slope > 0 ? "Upward" : (slope < 0 ? "Downward" : "Flat");

        return new PredictionResult(BigDecimal.valueOf(prediction).setScale(2, RoundingMode.HALF_UP),
                "Linear Trend Analysis",
                monthlyExpenses.size(),
                String.format("%s trend detected (slope: %.2f)", trendDirection, slope));
    }

    /**
     * Predict expenses by category
     */
    public Map<String, PredictionResult> predictByCategory(Long userId, int lookbackMonths) {
        CustomHashMap<String, List<BigDecimal>> categoryExpenses = new CustomHashMap<>();

        // Collect expenses by category for each month
        YearMonth currentMonth = YearMonth.now();
        for (int i = 1; i <= lookbackMonths; i++) {
            YearMonth month = currentMonth.minusMonths(i);
            List<Transaction> transactions = transactionDAO.findByUserIdAndMonth(userId, month);

            for (Transaction t : transactions) {
                if (t.getType() == TransactionType.EXPENSE && t.getCategory() != null) {
                    String categoryName = t.getCategory().getName();
                    List<BigDecimal> expenses = categoryExpenses.getOrDefault(categoryName, new ArrayList<>());

                    // Add to existing or create new monthly sum
                    if (expenses.size() < i) {
                        for (int j = expenses.size(); j < i - 1; j++) {
                            expenses.add(BigDecimal.ZERO);
                        }
                        expenses.add(t.getAmount());
                    } else {
                        BigDecimal current = expenses.get(i - 1);
                        expenses.set(i - 1, current.add(t.getAmount()));
                    }

                    categoryExpenses.put(categoryName, expenses);
                }
            }
        }

        // Predict for each category
        Map<String, PredictionResult> predictions = new LinkedHashMap<>();

        for (String category : categoryExpenses.keys()) {
            List<BigDecimal> expenses = categoryExpenses.get(category);

            if (!expenses.isEmpty()) {
                // Use SMA for category prediction
                BigDecimal sum = BigDecimal.ZERO;
                for (BigDecimal exp : expenses) {
                    sum = sum.add(exp);
                }
                BigDecimal avg = sum.divide(BigDecimal.valueOf(expenses.size()), 2, RoundingMode.HALF_UP);

                predictions.put(category, new PredictionResult(avg, "Category SMA",
                        expenses.size(), "Category average"));
            }
        }

        return predictions;
    }

    /**
     * Get comprehensive prediction with multiple algorithms
     */
    public ComprehensivePrediction getComprehensivePrediction(Long userId) {
        PredictionResult sma = predictWithSMA(userId, DEFAULT_LOOKBACK_MONTHS);
        PredictionResult wma = predictWithWMA(userId, DEFAULT_LOOKBACK_MONTHS);
        PredictionResult trend = predictWithTrend(userId, DEFAULT_LOOKBACK_MONTHS);
        Map<String, PredictionResult> categories = predictByCategory(userId, DEFAULT_LOOKBACK_MONTHS);

        // Calculate confidence based on data consistency
        double confidence = calculateConfidence(userId, DEFAULT_LOOKBACK_MONTHS);

        return new ComprehensivePrediction(sma, wma, trend, categories, confidence);
    }

    /**
     * Get historical monthly expenses
     */
    private List<BigDecimal> getMonthlyExpenses(Long userId, int months) {
        List<BigDecimal> expenses = new ArrayList<>();
        YearMonth currentMonth = YearMonth.now();

        for (int i = 1; i <= months; i++) {
            YearMonth month = currentMonth.minusMonths(i);
            BigDecimal monthExpense = transactionDAO.getTotalExpense(userId, month);
            expenses.add(monthExpense);
        }

        // Reverse to get chronological order (oldest first)
        Collections.reverse(expenses);
        return expenses;
    }

    /**
     * Calculate prediction confidence based on data variance
     */
    private double calculateConfidence(Long userId, int months) {
        List<BigDecimal> expenses = getMonthlyExpenses(userId, months);

        if (expenses.size() < 2) {
            return 0.0;
        }

        // Calculate coefficient of variation (lower = more consistent = higher
        // confidence)
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal exp : expenses) {
            sum = sum.add(exp);
        }
        double mean = sum.doubleValue() / expenses.size();

        if (mean == 0) {
            return 50.0;
        }

        double variance = 0;
        for (BigDecimal exp : expenses) {
            variance += Math.pow(exp.doubleValue() - mean, 2);
        }
        variance /= expenses.size();
        double stdDev = Math.sqrt(variance);
        double coefficientOfVariation = stdDev / mean;

        // Convert to confidence (lower CV = higher confidence)
        // CV of 0 = 100% confidence, CV of 1+ = 20% confidence
        double confidence = Math.max(20, 100 - (coefficientOfVariation * 80));
        return Math.min(100, confidence);
    }

    /**
     * Prediction result holder
     */
    public static class PredictionResult {
        private final BigDecimal predictedAmount;
        private final String algorithm;
        private final int dataPoints;
        private final String description;

        public PredictionResult(BigDecimal predictedAmount, String algorithm,
                int dataPoints, String description) {
            this.predictedAmount = predictedAmount;
            this.algorithm = algorithm;
            this.dataPoints = dataPoints;
            this.description = description;
        }

        public BigDecimal getPredictedAmount() {
            return predictedAmount;
        }

        public String getAlgorithm() {
            return algorithm;
        }

        public int getDataPoints() {
            return dataPoints;
        }

        public String getDescription() {
            return description;
        }

        @Override
        public String toString() {
            return String.format("%s: ₹%.2f (%s)", algorithm, predictedAmount, description);
        }
    }

    /**
     * Comprehensive prediction with multiple algorithms
     */
    public static class ComprehensivePrediction {
        private final PredictionResult simpleMovingAverage;
        private final PredictionResult weightedMovingAverage;
        private final PredictionResult trendAnalysis;
        private final Map<String, PredictionResult> categoryPredictions;
        private final double confidence;

        public ComprehensivePrediction(PredictionResult sma, PredictionResult wma,
                PredictionResult trend,
                Map<String, PredictionResult> categories,
                double confidence) {
            this.simpleMovingAverage = sma;
            this.weightedMovingAverage = wma;
            this.trendAnalysis = trend;
            this.categoryPredictions = categories;
            this.confidence = confidence;
        }

        public PredictionResult getSimpleMovingAverage() {
            return simpleMovingAverage;
        }

        public PredictionResult getWeightedMovingAverage() {
            return weightedMovingAverage;
        }

        public PredictionResult getTrendAnalysis() {
            return trendAnalysis;
        }

        public Map<String, PredictionResult> getCategoryPredictions() {
            return categoryPredictions;
        }

        public double getConfidence() {
            return confidence;
        }

        /**
         * Get recommended prediction (weighted average of all methods)
         */
        public BigDecimal getRecommendedPrediction() {
            BigDecimal sum = simpleMovingAverage.getPredictedAmount()
                    .add(weightedMovingAverage.getPredictedAmount())
                    .add(trendAnalysis.getPredictedAmount().multiply(BigDecimal.valueOf(2))); // Weight trend higher
            return sum.divide(BigDecimal.valueOf(4), 2, RoundingMode.HALF_UP);
        }

        /**
         * Get total category prediction
         */
        public BigDecimal getTotalCategoryPrediction() {
            BigDecimal total = BigDecimal.ZERO;
            for (PredictionResult pr : categoryPredictions.values()) {
                total = total.add(pr.getPredictedAmount());
            }
            return total;
        }
    }
}
