package com.lifepilot.scheduler;

import com.lifepilot.service.ReminderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReminderScheduler.class);

    private final ReminderService reminderService;

    public ReminderScheduler(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @Scheduled(fixedDelayString = "${lifepilot.reminders.poll-interval-ms:30000}")
    public void processReminders() {
        int delivered = reminderService.processDueReminders();
        if (delivered > 0) {
            log.info("Delivered {} reminder(s)", delivered);
        }
    }
}
