package com.lifepilot.tools;

import com.lifepilot.dto.ExpenseSummary;
import com.lifepilot.entity.Expense;
import com.lifepilot.service.ExpenseService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class ExpenseTools {

    private final ExpenseService expenseService;

    public ExpenseTools(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @Tool(description = "Record an expense in the user's default currency")
    public String recordExpense(
            @ToolParam(description = "Amount as a plain number without currency symbol, e.g. 450.00") String amount,
            @ToolParam(description = "Category such as Food, Travel, Shopping, Bills", required = false)
            String category,
            @ToolParam(description = "Optional description, e.g. 'Dinner'", required = false) String description,
            @ToolParam(description = "Expense date in yyyy-MM-dd format; defaults to today", required = false)
            String expenseDate) {
        Expense expense = expenseService.recordExpense(ToolInputs.amount(amount),
                ToolInputs.isBlank(category) ? null : category,
                ToolInputs.isBlank(description) ? null : description,
                ToolInputs.optionalDate(expenseDate));
        return "Expense recorded: [id=" + expense.getId() + "] " + expenseService.currency() + " "
                + expense.getAmount() + " for " + expense.getCategory() + " on " + expense.getExpenseDate();
    }

    @Tool(description = "Get the total spending and per-category breakdown for a month")
    public String getMonthlyExpenses(
            @ToolParam(description = "Month in yyyy-MM format; defaults to the current month", required = false)
            String month) {
        ExpenseSummary summary = expenseService.getMonthlySummary(ToolInputs.optionalMonth(month));
        if (summary.count() == 0) {
            return "No expenses recorded for " + summary.month() + ".";
        }
        return "Expenses for " + summary.month() + ": total " + summary.currency() + " " + summary.total()
                + " across " + summary.count() + " expense(s).\nBy category:\n"
                + summary.byCategory().stream()
                .map(category -> "- " + category.category() + ": " + summary.currency() + " " + category.total())
                .collect(Collectors.joining("\n"));
    }
}
