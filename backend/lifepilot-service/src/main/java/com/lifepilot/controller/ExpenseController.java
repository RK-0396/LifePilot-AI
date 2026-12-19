package com.lifepilot.controller;

import com.lifepilot.dto.ExpenseRequest;
import com.lifepilot.dto.ExpenseResponse;
import com.lifepilot.dto.ExpenseSummary;
import com.lifepilot.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/v1/expenses")
@Tag(name = "Expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Record an expense")
    public ExpenseResponse create(@Valid @RequestBody ExpenseRequest request) {
        return ExpenseResponse.from(expenseService.recordExpense(
                request.amount(), request.category(), request.description(), request.expenseDate()));
    }

    @GetMapping
    @Operation(summary = "List expenses, optionally for one month (yyyy-MM)")
    public List<ExpenseResponse> list(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return expenseService.getExpenses(month).stream().map(ExpenseResponse::from).toList();
    }

    @GetMapping("/summary")
    @Operation(summary = "Monthly total and per-category breakdown (defaults to the current month)")
    public ExpenseSummary summary(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return expenseService.getMonthlySummary(month);
    }
}
