package com.lifepilot.dto;

import java.time.Instant;

public record ActivityItem(String type, String title, String detail, Instant createdAt) {
}
