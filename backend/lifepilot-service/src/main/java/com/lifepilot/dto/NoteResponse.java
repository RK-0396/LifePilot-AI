package com.lifepilot.dto;

import com.lifepilot.entity.Note;

import java.time.Instant;
import java.util.UUID;

public record NoteResponse(UUID id, String title, String content, Instant createdAt) {

    public static NoteResponse from(Note note) {
        return new NoteResponse(note.getId(), note.getTitle(), note.getContent(), note.getCreatedAt());
    }
}
