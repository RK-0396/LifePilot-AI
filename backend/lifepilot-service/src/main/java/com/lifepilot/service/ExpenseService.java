package com.lifepilot.service;

import com.lifepilot.config.LifePilotProperties;
import com.lifepilot.dto.ExpenseSummary;
import com.lifepilot.entity.Expense;
import com.lifepilot.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@Transactional
public class ExpenseService {

    private static final String UNCATEGORIZED = "Uncategorized";

    private final ExpenseRepository repository;
    private final CurrentUserService currentUser;
    private final Clock clock;
    private final String currency;

    public ExpenseService(ExpenseRepository repository, CurrentUserService currentUser, Clock clock,
                          LifePilotProperties properties) {
        this.repository = repository;
        this.currentUser = currentUser;
        this.clock = clock;
        this.currency = properties.currency();
    }

    public Expense recordExpense(BigDecimal amount, String category, String description, LocalDate expenseDate) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Expense amount must be greater than zero");
        }
        Expense expense = new Expense();
        expense.setUserId(currentUser.currentUserId());
        expense.setAmount(amount.setScale(2, RoundingMode.HALF_UP));
        expense.setCategory(normalizeCategory(category));
        expense.setDescription(description);
        expense.setExpenseDate(expenseDate != null ? expenseDate : LocalDate.now(clock));
        expense.setCreatedAt(clock.instant());
        return repository.save(expense);
    }

    @Transactional(readOnly = true)
    public List<Expense> getExpenses(YearMonth month) {
        if (month == null) {
            return repository.findByUserIdOrderByExpenseDateDescCreatedAtDesc(currentUser.currentUserId());
        }
        return repository.findByUserIdAndExpenseDateBetweenOrderByExpenseDateDesc(
                currentUser.currentUserId(), month.atDay(1), month.atEndOfMonth());
    }

    @Transactional(readOnly = true)
    public ExpenseSummary getMonthlySummary(YearMonth month) {
        YearMonth target = month != null ? month : YearMonth.now(clock);
        List<Expense> expenses = getExpenses(target);

        Map<String, BigDecimal> totals = new TreeMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Expense expense : expenses) {
            String category = expense.getCategory() != null ? expense.getCategory() : UNCATEGORIZED;
            totals.merge(category, expense.getAmount(), BigDecimal::add);
            total = total.add(expense.getAmount());
        }
        List<ExpenseSummary.CategoryTotal> byCategory = totals.entrySet().stream()
                .map(entry -> new ExpenseSummary.CategoryTotal(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(ExpenseSummary.CategoryTotal::total).reversed())
                .toList();
        return new ExpenseSummary(target.toString(), currency, total.setScale(2, RoundingMode.HALF_UP),
                expenses.size(), byCategory);
    }

    public String currency() {
        return currency;
    }

    private static String normalizeCategory(String category) {
        if (category == null || category.isBlank()) {
            return UNCATEGORIZED;
        }
        String trimmed = category.trim().toLowerCase();
        return Character.toUpperCase(trimmed.charAt(0)) + trimmed.substring(1);
    }
}
