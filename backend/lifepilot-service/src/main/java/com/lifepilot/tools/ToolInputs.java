package com.lifepilot.tools;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.UUID;

/**
 * Validates arguments produced by the LLM before they reach the service layer.
 * Error messages are returned to the model so it can correct itself or ask the user.
 */
final class ToolInputs {

    private ToolInputs() {
    }

    static boolean isBlank(String value) {
        return value == null || value.isBlank() || "null".equalsIgnoreCase(value.trim());
    }

    static LocalDate optionalDate(String value) {
        return isBlank(value) ? null : date(value);
    }

    static LocalDate date(String value) {
        try {
            return LocalDate.parse(value.trim());
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Invalid date '" + value + "'. Use yyyy-MM-dd.");
        }
    }

    static LocalDateTime dateTime(String value) {
        if (isBlank(value)) {
            throw new IllegalArgumentException("A date-time is required. Use yyyy-MM-ddTHH:mm.");
        }
        try {
            return LocalDateTime.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid date-time '" + value + "'. Use yyyy-MM-ddTHH:mm.");
        }
    }

    static YearMonth optionalMonth(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return YearMonth.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid month '" + value + "'. Use yyyy-MM.");
        }
    }

    static UUID uuid(String value) {
        try {
            return UUID.fromString(value.trim());
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Invalid id '" + value + "'. Use an id returned by a previous tool call.");
        }
    }

    static BigDecimal amount(String value) {
        if (isBlank(value)) {
            throw new IllegalArgumentException("Amount is required");
        }
        try {
            return new BigDecimal(value.trim().replace(",", ""));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid amount '" + value + "'. Use a plain number such as 450.00.");
        }
    }
}
