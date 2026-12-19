package com.lifepilot.controller;

import com.lifepilot.dto.NoteRequest;
import com.lifepilot.dto.NoteResponse;
import com.lifepilot.service.NotesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notes")
@Tag(name = "Notes")
public class NoteController {

    private final NotesService notesService;

    public NoteController(NotesService notesService) {
        this.notesService = notesService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Save a note")
    public NoteResponse create(@Valid @RequestBody NoteRequest request) {
        return NoteResponse.from(notesService.saveNote(request.title(), request.content()));
    }

    @GetMapping
    @Operation(summary = "List notes, optionally filtered by a search query")
    public List<NoteResponse> list(@RequestParam(required = false) String q) {
        return notesService.searchNotes(q).stream().map(NoteResponse::from).toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        notesService.deleteNote(id);
    }
}
