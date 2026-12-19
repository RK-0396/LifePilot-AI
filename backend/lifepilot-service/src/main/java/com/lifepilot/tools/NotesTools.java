package com.lifepilot.tools;

import com.lifepilot.entity.Note;
import com.lifepilot.service.NotesService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class NotesTools {

    private static final int MAX_RESULTS = 20;

    private final NotesService notesService;

    public NotesTools(NotesService notesService) {
        this.notesService = notesService;
    }

    @Tool(description = "Save a personal note or a piece of information the user wants to remember")
    public String saveNote(
            @ToolParam(description = "Optional short title", required = false) String title,
            @ToolParam(description = "Full note content") String content) {
        Note note = notesService.saveNote(ToolInputs.isBlank(title) ? null : title, content);
        return "Note saved: [id=" + note.getId() + "] " + (note.getTitle() != null ? note.getTitle() : "(untitled)");
    }

    @Tool(description = "Search saved notes by keyword. Leave the query empty to list the most recent notes.")
    public String searchNotes(
            @ToolParam(description = "Keyword to search in note titles and content", required = false)
            String query) {
        List<Note> notes = notesService.searchNotes(ToolInputs.isBlank(query) ? null : query);
        if (notes.isEmpty()) {
            return "No saved notes found" + (ToolInputs.isBlank(query) ? "." : " for '" + query + "'.");
        }
        return "Notes (" + notes.size() + "):\n" + notes.stream()
                .limit(MAX_RESULTS)
                .map(note -> "- " + (note.getTitle() != null ? note.getTitle() + ": " : "") + note.getContent()
                        + " (saved " + note.getCreatedAt() + ")")
                .collect(Collectors.joining("\n"));
    }
}
