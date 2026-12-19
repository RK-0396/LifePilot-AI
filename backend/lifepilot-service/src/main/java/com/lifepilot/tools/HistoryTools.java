package com.lifepilot.tools;

import com.lifepilot.dto.ActivityItem;
import com.lifepilot.service.ActivityService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class HistoryTools {

    private static final int LIMIT = 15;

    private final ActivityService activityService;

    public HistoryTools(ActivityService activityService) {
        this.activityService = activityService;
    }

    @Tool(description = "Retrieve the user's most recent activity across tasks, reminders, notes and expenses")
    public String getRecentActivity() {
        List<ActivityItem> items = activityService.recentActivity(LIMIT);
        if (items.isEmpty()) {
            return "No recent activity.";
        }
        return "Recent activity:\n" + items.stream()
                .map(item -> "- " + item.type() + ": " + item.title() + " - " + item.detail()
                        + " (created " + item.createdAt() + ")")
                .collect(Collectors.joining("\n"));
    }
}
