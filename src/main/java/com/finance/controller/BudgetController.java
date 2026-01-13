package com.finance.controller;

import com.finance.dto.ApiResponse;
import com.finance.dto.BudgetRequest;
import com.finance.model.Budget;
import com.finance.service.BudgetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for budget operations.
 */
@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService = new BudgetService();

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<Budget>>> getUserBudgets(
            @PathVariable Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {

        YearMonth yearMonth = (year != null && month != null)
                ? YearMonth.of(year, month)
                : YearMonth.now();

        List<Budget> budgets = budgetService.getBudgetsForPeriod(userId, yearMonth);
        return ResponseEntity.ok(ApiResponse.success(budgets));
    }

    @PostMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<Budget>> createBudget(
            @PathVariable Long userId,
            @RequestBody BudgetRequest request) {
        try {
            YearMonth period = YearMonth.of(request.getYear(), request.getMonth());
            Budget budget = budgetService.createBudget(
                    userId,
                    request.getCategoryId(),
                    request.getAmount(),
                    period);
            return ResponseEntity.ok(ApiResponse.success("Budget created", budget));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Budget>> updateBudget(
            @PathVariable Long id,
            @RequestBody BudgetRequest request) {
        try {
            Budget budget = budgetService.updateBudget(id, request.getAmount());
            return ResponseEntity.ok(ApiResponse.success("Budget updated", budget));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBudget(@PathVariable Long id) {
        try {
            budgetService.deleteBudget(id);
            return ResponseEntity.ok(ApiResponse.success("Budget deleted", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/user/{userId}/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBudgetStatus(
            @PathVariable Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {

        YearMonth yearMonth = (year != null && month != null)
                ? YearMonth.of(year, month)
                : YearMonth.now();

        BudgetService.BudgetStatus status = budgetService.getOverallStatus(userId, yearMonth);

        Map<String, Object> result = new HashMap<>();
        result.put("totalBudget", status.getTotalBudget());
        result.put("totalSpent", status.getTotalSpent());
        result.put("remaining", status.getRemaining());
        result.put("usagePercentage", status.getUsagePercentage());
        result.put("status", status.getStatus());

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/user/{userId}/alerts")
    public ResponseEntity<ApiResponse<Map<String, List<Budget>>>> getBudgetAlerts(
            @PathVariable Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {

        YearMonth yearMonth = (year != null && month != null)
                ? YearMonth.of(year, month)
                : YearMonth.now();

        List<Budget> exceeded = budgetService.getExceededBudgets(userId, yearMonth);
        List<Budget> nearLimit = budgetService.getNearLimitBudgets(userId, yearMonth);

        Map<String, List<Budget>> alerts = new HashMap<>();
        alerts.put("exceeded", exceeded);
        alerts.put("nearLimit", nearLimit);

        return ResponseEntity.ok(ApiResponse.success(alerts));
    }
}
