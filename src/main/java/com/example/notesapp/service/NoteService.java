package com.example.notesapp.service;

import com.example.notesapp.model.Note;

import java.util.List;

public interface NoteService {
    public List<Note> getAll(String username);
    public Note getById(String username, int id);
    public Note createEntry(String username, Note note);
    public Note updateEntry(String username, Note note);
    public boolean deletEntry(String username, int id);

    public Note getByIdShared(int id, String username);
    public Note updateEntryShared(String username, Note note);
    public String genrateLink(int id);
}
