package com.example.notesapp.controller;


import com.example.notesapp.model.Note;
import com.example.notesapp.service.NoteService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notes")
public class NotesController {
    NoteService noteService;

    public NotesController(NoteService noteService){
        this.noteService = noteService;
    }

    public String getUsername(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        return userName;
    }

    @GetMapping
    public ResponseEntity<?> getAllNotesOfUser(){
        List<Note> all = noteService.getAll(getUsername());
        if(!all.isEmpty()) {
            return new ResponseEntity<>(all,HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }


    @GetMapping("{noteId}")
    public ResponseEntity<?> getNoteEntryById(@PathVariable int noteId){
        try {
            Note note = noteService.getById(getUsername(),noteId);
            return new ResponseEntity<>(note,HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }



    @PostMapping
    public ResponseEntity<?> createNoteEntry(@RequestBody Note note){
        try {
            Note entry =noteService.createEntry(getUsername(), note);
            return new ResponseEntity<>(entry, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }


    @PutMapping
    public ResponseEntity<?> updateNoteById(@RequestBody Note note){
        try {
            Note entry =noteService.updateEntry(getUsername(), note);
            return new ResponseEntity<>(entry, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    @DeleteMapping("{noteId}")
    public ResponseEntity<?> deleteNoteById(@PathVariable int noteId){
        if(noteService.deletEntry(getUsername(), noteId)){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping("generateLink/{noteId}")
    public ResponseEntity<?> generateLinkForShared(@PathVariable int noteId){
        try {
            String url =noteService.genrateLink(noteId);
            if("Public button is off".equals(url)){
                return new ResponseEntity<>(url, HttpStatus.NOT_ACCEPTABLE);
            }
            return new ResponseEntity<>(url, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


}
