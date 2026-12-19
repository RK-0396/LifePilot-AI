package com.lifepilot.service;

import com.lifepilot.config.LifePilotProperties;
import com.lifepilot.dto.ActivityItem;
import com.lifepilot.repository.ExpenseRepository;
import com.lifepilot.repository.NoteRepository;
import com.lifepilot.repository.ReminderRepository;
import com.lifepilot.repository.TaskRepository;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Merges the latest tasks, reminders, notes and expenses into one timeline.
 */
@Service
@Transactional(readOnly = true)
public class ActivityService {

    private final TaskRepository tasks;
    private final ReminderRepository reminders;
    private final NoteRepository notes;
    private final ExpenseRepository expenses;
    private final CurrentUserService currentUser;
    private final ZoneId zone;
    private final String currency;

    public ActivityService(TaskRepository tasks, ReminderRepository reminders, NoteRepository notes,
                           ExpenseRepository expenses, CurrentUserService currentUser,
                           LifePilotProperties properties) {
        this.tasks = tasks;
        this.reminders = reminders;
        this.notes = notes;
        this.expenses = expenses;
        this.currentUser = currentUser;
        this.zone = properties.zoneId();
        this.currency = properties.currency();
    }

    public List<ActivityItem> recentActivity(int limit) {
        UUID userId = currentUser.currentUserId();
        Limit perType = Limit.of(limit);
        List<ActivityItem> items = new ArrayList<>();
        tasks.findByUserIdOrderByCreatedAtDesc(userId, perType).forEach(task -> items.add(new ActivityItem(
                "TASK", task.getTitle(),
                "Status " + task.getStatus() + (task.getDueDate() != null ? ", due " + task.getDueDate() : ""),
                task.getCreatedAt())));
        reminders.findByUserIdOrderByCreatedAtDesc(userId, perType).forEach(reminder -> items.add(new ActivityItem(
                "REMINDER", reminder.getTitle(),
                "At " + reminder.getReminderTime().atZone(zone).toLocalDateTime(),
                reminder.getCreatedAt())));
        notes.findByUserIdOrderByCreatedAtDesc(userId, perType).forEach(note -> items.add(new ActivityItem(
                "NOTE", note.getTitle() != null ? note.getTitle() : "Note",
                abbreviate(note.getContent()), note.getCreatedAt())));
        expenses.findByUserIdOrderByCreatedAtDesc(userId, perType).forEach(expense -> items.add(new ActivityItem(
                "EXPENSE", expense.getCategory(),
                currency + " " + expense.getAmount() + " on " + expense.getExpenseDate(),
                expense.getCreatedAt())));
        return items.stream()
                .sorted(Comparator.comparing(ActivityItem::createdAt).reversed())
                .limit(limit)
                .toList();
    }

    private static String abbreviate(String text) {
        return text.length() <= 80 ? text : text.substring(0, 77) + "...";
    }
}
