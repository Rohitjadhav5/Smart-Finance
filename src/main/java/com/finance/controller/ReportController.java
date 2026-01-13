package com.finance.controller;

import com.finance.dto.ApiResponse;
import com.finance.model.ExpenseSummary;
import com.finance.service.PredictionService;
import com.finance.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for reports and predictions.
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService = new ReportService();
    private final PredictionService predictionService = new PredictionService();

    @GetMapping("/user/{userId}/monthly-summary")
    public ResponseEntity<ApiResponse<ExpenseSummary>> getMonthlySummary(
            @PathVariable Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {

        YearMonth yearMonth = (year != null && month != null)
                ? YearMonth.of(year, month)
                : YearMonth.now();

        ExpenseSummary summary = reportService.getMonthlySummary(userId, yearMonth);
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    @GetMapping("/user/{userId}/category-breakdown")
    public ResponseEntity<ApiResponse<Map<String, ReportService.CategoryStats>>> getCategoryBreakdown(
            @PathVariable Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {

        YearMonth yearMonth = (year != null && month != null)
                ? YearMonth.of(year, month)
                : YearMonth.now();

        Map<String, ReportService.CategoryStats> breakdown = reportService.getCategoryBreakdown(userId, yearMonth);
        return ResponseEntity.ok(ApiResponse.success(breakdown));
    }

    @GetMapping("/user/{userId}/spending-trend")
    public ResponseEntity<ApiResponse<List<ReportService.MonthlyTrend>>> getSpendingTrend(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "6") int months) {

        List<ReportService.MonthlyTrend> trends = reportService.getSpendingTrend(userId, months);
        return ResponseEntity.ok(ApiResponse.success(trends));
    }

    @GetMapping("/user/{userId}/income-expense")
    public ResponseEntity<ApiResponse<ReportService.IncomeExpenseComparison>> getIncomeExpenseComparison(
            @PathVariable Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {

        YearMonth yearMonth = (year != null && month != null)
                ? YearMonth.of(year, month)
                : YearMonth.now();

        ReportService.IncomeExpenseComparison comparison = reportService.getIncomeExpenseComparison(userId, yearMonth);
        return ResponseEntity.ok(ApiResponse.success(comparison));
    }

    @GetMapping("/user/{userId}/prediction")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPrediction(@PathVariable Long userId) {
        PredictionService.ComprehensivePrediction prediction = predictionService.getComprehensivePrediction(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("simpleMovingAverage", prediction.getSimpleMovingAverage());
        result.put("weightedMovingAverage", prediction.getWeightedMovingAverage());
        result.put("trendAnalysis", prediction.getTrendAnalysis());
        result.put("categoryPredictions", prediction.getCategoryPredictions());
        result.put("recommendedPrediction", prediction.getRecommendedPrediction());
        result.put("confidence", prediction.getConfidence());

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/user/{userId}/yearly-summary")
    public ResponseEntity<ApiResponse<ReportService.YearlySummary>> getYearlySummary(
            @PathVariable Long userId,
            @RequestParam(required = false) Integer year) {

        int targetYear = (year != null) ? year : YearMonth.now().getYear();
        ReportService.YearlySummary summary = reportService.getYearlySummary(userId, targetYear);
        return ResponseEntity.ok(ApiResponse.success(summary));
    }
}
