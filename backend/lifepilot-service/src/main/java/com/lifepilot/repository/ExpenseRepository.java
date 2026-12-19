package com.lifepilot.repository;

import com.lifepilot.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import org.springframework.data.domain.Limit;

import java.util.List;
import java.util.UUID;

public interface ExpenseRepository extends JpaRepository<Expense, UUID> {

    List<Expense> findByUserIdOrderByExpenseDateDescCreatedAtDesc(UUID userId);

    List<Expense> findByUserIdAndExpenseDateBetweenOrderByExpenseDateDesc(UUID userId, LocalDate start, LocalDate end);

    List<Expense> findByUserIdOrderByCreatedAtDesc(UUID userId, Limit limit);
}
