package com.lifepilot.tools;

import com.lifepilot.config.LifePilotProperties;
import com.lifepilot.entity.Reminder;
import com.lifepilot.service.ReminderService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ReminderTools {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final ReminderService reminderService;
    private final ZoneId zone;

    public ReminderTools(ReminderService reminderService, LifePilotProperties properties) {
        this.reminderService = reminderService;
        this.zone = properties.zoneId();
    }

    @Tool(description = "Schedule a reminder. The user is notified in the app when the time is reached.")
    public String createReminder(
            @ToolParam(description = "What to remind the user about, e.g. 'Meeting with Rahul'") String title,
            @ToolParam(description = "Local date-time of the reminder in yyyy-MM-ddTHH:mm format")
            String reminderTime) {
        Reminder reminder = reminderService.createReminder(title, ToolInputs.dateTime(reminderTime));
        return "Reminder created: " + describe(reminder);
    }

    @Tool(description = "List upcoming reminders that have not fired yet")
    public String getUpcomingReminders() {
        List<Reminder> reminders = reminderService.getUpcomingReminders();
        if (reminders.isEmpty()) {
            return "Upcoming reminders: none found.";
        }
        return "Upcoming reminders (" + reminders.size() + "):\n"
                + reminders.stream().map(reminder -> "- " + describe(reminder)).collect(Collectors.joining("\n"));
    }

    private String describe(Reminder reminder) {
        return "[id=" + reminder.getId() + "] " + reminder.getTitle() + " at "
                + reminder.getReminderTime().atZone(zone).format(FORMAT) + " (" + zone + ")";
    }
}
