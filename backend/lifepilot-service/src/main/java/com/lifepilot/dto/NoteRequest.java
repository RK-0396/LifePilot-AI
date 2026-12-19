package com.lifepilot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NoteRequest(
        @Size(max = 255) String title,
        @NotBlank String content) {
}
