package com.lifepilot.service;

import com.lifepilot.config.LifePilotProperties;
import com.lifepilot.dto.ExpenseSummary;
import com.lifepilot.entity.Expense;
import com.lifepilot.repository.ExpenseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ExpenseServiceTest {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-19T10:00:00Z"), ZoneId.of("Asia/Kolkata"));

    @Mock
    private ExpenseRepository repository;
    @Mock
    private CurrentUserService currentUser;

    private ExpenseService service;

    @BeforeEach
    void setUp() {
        when(currentUser.currentUserId()).thenReturn(USER_ID);
        LifePilotProperties properties = new LifePilotProperties("Asia/Kolkata", "INR", null, null, null);
        service = new ExpenseService(repository, currentUser, CLOCK, properties);
    }

    @Test
    void recordsExpenseForTodayWithNormalizedCategory() {
        when(repository.save(any(Expense.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Expense expense = service.recordExpense(new BigDecimal("450"), "FOOD", "Dinner", null);

        assertThat(expense.getExpenseDate()).isEqualTo(LocalDate.of(2026, 12, 19));
        assertThat(expense.getCategory()).isEqualTo("Food");
        assertThat(expense.getAmount()).isEqualByComparingTo("450.00");
        assertThat(expense.getUserId()).isEqualTo(USER_ID);
    }

    @Test
    void rejectsNonPositiveAmount() {
        assertThatThrownBy(() -> service.recordExpense(BigDecimal.ZERO, null, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void summarizesMonthByCategory() {
        when(repository.findByUserIdAndExpenseDateBetweenOrderByExpenseDateDesc(
                USER_ID, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)))
                .thenReturn(List.of(expense("450.00", "Food"), expense("120.50", "Travel"), expense("50.00", "Food")));

        ExpenseSummary summary = service.getMonthlySummary(YearMonth.of(2026, 12));

        assertThat(summary.month()).isEqualTo("2026-12");
        assertThat(summary.currency()).isEqualTo("INR");
        assertThat(summary.count()).isEqualTo(3);
        assertThat(summary.total()).isEqualByComparingTo("620.50");
        assertThat(summary.byCategory()).extracting(ExpenseSummary.CategoryTotal::category)
                .containsExactly("Food", "Travel");
        assertThat(summary.byCategory().getFirst().total()).isEqualByComparingTo("500.00");
    }

    private static Expense expense(String amount, String category) {
        Expense expense = new Expense();
        expense.setAmount(new BigDecimal(amount));
        expense.setCategory(category);
        return expense;
    }
}
