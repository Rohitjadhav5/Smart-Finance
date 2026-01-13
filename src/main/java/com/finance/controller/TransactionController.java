package com.finance.controller;

import com.finance.dto.ApiResponse;
import com.finance.dto.TransactionRequest;
import com.finance.model.Transaction;
import com.finance.model.TransactionType;
import com.finance.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for transaction operations.
 */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService = new TransactionService();

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<Transaction>>> getUserTransactions(@PathVariable Long userId) {
        List<Transaction> transactions = transactionService.getUserTransactions(userId);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }

    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<ApiResponse<List<Transaction>>> getRecentTransactions(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        List<Transaction> transactions = transactionService.getRecentTransactions(userId, limit);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }

    @GetMapping("/user/{userId}/month")
    public ResponseEntity<ApiResponse<List<Transaction>>> getMonthlyTransactions(
            @PathVariable Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {

        YearMonth yearMonth = (year != null && month != null)
                ? YearMonth.of(year, month)
                : YearMonth.now();

        List<Transaction> transactions = transactionService.getMonthlyTransactions(userId, yearMonth);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }

    @PostMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<Transaction>> createTransaction(
            @PathVariable Long userId,
            @RequestBody TransactionRequest request) {
        try {
            TransactionType type = TransactionType.fromString(request.getType());
            LocalDate date = request.getDate() != null ? request.getDate() : LocalDate.now();

            Transaction transaction = transactionService.addTransaction(
                    userId,
                    request.getCategoryId(),
                    request.getAmount(),
                    type,
                    request.getDescription(),
                    date);

            return ResponseEntity.ok(ApiResponse.success("Transaction added", transaction));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTransaction(@PathVariable Long id) {
        try {
            transactionService.deleteTransaction(id);
            return ResponseEntity.ok(ApiResponse.success("Transaction deleted", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/user/{userId}/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMonthlySummary(
            @PathVariable Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {

        YearMonth yearMonth = (year != null && month != null)
                ? YearMonth.of(year, month)
                : YearMonth.now();

        BigDecimal income = transactionService.getTotalIncome(userId, yearMonth);
        BigDecimal expense = transactionService.getTotalExpense(userId, yearMonth);
        BigDecimal balance = transactionService.getNetBalance(userId, yearMonth);

        Map<String, Object> summary = new HashMap<>();
        summary.put("income", income);
        summary.put("expense", expense);
        summary.put("balance", balance);
        summary.put("month", yearMonth.getMonthValue());
        summary.put("year", yearMonth.getYear());

        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    @GetMapping("/user/{userId}/search")
    public ResponseEntity<ApiResponse<List<Transaction>>> searchTransactions(
            @PathVariable Long userId,
            @RequestParam String keyword) {
        List<Transaction> transactions = transactionService.searchByDescription(userId, keyword);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }
}
