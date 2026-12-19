package com.lifepilot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.ZoneId;
import java.util.List;

@ConfigurationProperties(prefix = "lifepilot")
public record LifePilotProperties(
        String timezone,
        String currency,
        DefaultUser defaultUser,
        Chat chat,
        Cors cors) {

    public ZoneId zoneId() {
        return ZoneId.of(timezone);
    }

    public record DefaultUser(String name, String email) {
    }

    public record Chat(int historySize) {
    }

    public record Cors(List<String> allowedOrigins) {
    }
}
