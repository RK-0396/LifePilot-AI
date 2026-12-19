package com.lifepilot.notification;

import com.lifepilot.entity.Reminder;

/**
 * Delivers a due reminder to the user. Add e-mail or push implementations as new beans.
 */
public interface NotificationChannel {

    void send(Reminder reminder);
}
