package com.lifepilot.dto;

import com.lifepilot.entity.Expense;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ExpenseResponse(
        UUID id,
        BigDecimal amount,
        String category,
        String description,
        LocalDate expenseDate,
        Instant createdAt) {

    public static ExpenseResponse from(Expense expense) {
        return new ExpenseResponse(expense.getId(), expense.getAmount(), expense.getCategory(),
                expense.getDescription(), expense.getExpenseDate(), expense.getCreatedAt());
    }
}
