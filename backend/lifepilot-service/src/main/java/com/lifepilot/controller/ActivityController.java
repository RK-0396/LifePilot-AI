package com.lifepilot.controller;

import com.lifepilot.dto.ActivityItem;
import com.lifepilot.service.ActivityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/activity")
@Tag(name = "Activity")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    @Operation(summary = "Recent activity across tasks, reminders, notes and expenses")
    public List<ActivityItem> recent(@RequestParam(defaultValue = "10") int limit) {
        return activityService.recentActivity(Math.clamp(limit, 1, 20));
    }
}
