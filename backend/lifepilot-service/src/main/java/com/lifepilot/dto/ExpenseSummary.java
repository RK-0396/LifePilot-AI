package com.lifepilot.dto;

import java.math.BigDecimal;
import java.util.List;

public record ExpenseSummary(
        String month,
        String currency,
        BigDecimal total,
        int count,
        List<CategoryTotal> byCategory) {

    public record CategoryTotal(String category, BigDecimal total) {
    }
}
