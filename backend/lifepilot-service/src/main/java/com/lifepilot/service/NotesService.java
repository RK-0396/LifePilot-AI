package com.lifepilot.service;

import com.lifepilot.entity.Note;
import com.lifepilot.exception.ResourceNotFoundException;
import com.lifepilot.repository.NoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class NotesService {

    private final NoteRepository repository;
    private final CurrentUserService currentUser;
    private final Clock clock;

    public NotesService(NoteRepository repository, CurrentUserService currentUser, Clock clock) {
        this.repository = repository;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    public Note saveNote(String title, String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Note content is required");
        }
        Note note = new Note();
        note.setUserId(currentUser.currentUserId());
        note.setTitle(title == null || title.isBlank() ? null : title.trim());
        note.setContent(content.trim());
        note.setCreatedAt(clock.instant());
        return repository.save(note);
    }

    @Transactional(readOnly = true)
    public List<Note> getNotes() {
        return repository.findByUserIdOrderByCreatedAtDesc(currentUser.currentUserId());
    }

    @Transactional(readOnly = true)
    public List<Note> searchNotes(String query) {
        if (query == null || query.isBlank()) {
            return getNotes();
        }
        return repository.search(currentUser.currentUserId(), query.trim());
    }

    public void deleteNote(UUID id) {
        Note note = repository.findByIdAndUserId(id, currentUser.currentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Note", id));
        repository.delete(note);
    }
}
