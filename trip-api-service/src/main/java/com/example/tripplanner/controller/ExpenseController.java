package com.example.tripplanner.controller;

import com.example.common.dto.ApiResponse;
import com.example.tripplanner.dto.ExpenseRequest;
import com.example.tripplanner.dto.ExpenseResponse;
import com.example.tripplanner.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Trip Expenses", description = "Financial expense and budget tracking for trips")
@RestController
@RequestMapping("/api/v1/trips/{tripId}/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @Operation(summary = "List all expenses for a trip")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpenses(@PathVariable UUID tripId) {
        return ResponseEntity.ok(ApiResponse.ok(expenseService.getExpenses(tripId)));
    }

    @Operation(summary = "Log an expense against a trip")
    @PreAuthorize("hasRole('USER')")
    @PostMapping
    public ResponseEntity<ApiResponse<ExpenseResponse>> addExpense(
            @PathVariable UUID tripId,
            @Valid @RequestBody ExpenseRequest request) {
        ExpenseResponse response = expenseService.createExpense(tripId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response, "Expense logged successfully"));
    }

    @Operation(summary = "Delete an expense from a trip")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @DeleteMapping("/{expenseId}")
    public ResponseEntity<ApiResponse<Void>> deleteExpense(
            @PathVariable UUID tripId,
            @PathVariable UUID expenseId) {
        expenseService.deleteExpense(tripId, expenseId);
        return ResponseEntity.ok(ApiResponse.ok(null, "Expense deleted successfully"));
    }
}
