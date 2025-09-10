package com.example.notesapp.service;

import com.example.notesapp.entity.NoteEntity;
import com.example.notesapp.model.Note;
import com.example.notesapp.repository.NoteRepository;

import jakarta.persistence.EntityNotFoundException;


import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Service
public class NoteServiceImpl implements NoteService{

    public NoteRepository noteRepository;
    private UserService userService;
    NoteServiceImpl(NoteRepository noteRepository,UserService userService){
        this.noteRepository = noteRepository;
        this.userService = userService;
    }


    @Transactional
    @Override
    public List<Note> getAll(String username) {
        int userId = userService.getUserId(username);
        List<NoteEntity> notes = noteRepository.findAllByUserId(userId);
        if(notes.isEmpty()){
            return null;
        }
        return notes.stream().map(
                note->new Note(note.getId(),note.getTitle(),note.getContent(),note.isPublic(),note.getCreatedAt(),note.getUpdatedAt(),note.getReadAccess(), note.getWriteAccess(), note.getLastUpdateBy())).collect(Collectors.toList());
    }

    @Transactional
    @Override
    public Note getById(String username, int id) {
        int userId = userService.getUserId(username);
        NoteEntity note = noteRepository.findByIdAndUserId(id,userId).orElseThrow(()->new EntityNotFoundException("Note not found"));
        return new Note(note.getId(),note.getTitle(),note.getContent(),note.isPublic(),note.getCreatedAt(),note.getUpdatedAt(), note.getReadAccess(), note.getWriteAccess(), note.getLastUpdateBy());
    }

    @Transactional
    @Override
    public Note createEntry(String username, Note note) {
        int userId = userService.getUserId(username);
        NoteEntity noteEntity = new NoteEntity();
        BeanUtils.copyProperties(note, noteEntity);
        noteEntity.setUserId(userId);
        noteEntity.setLastUpdateBy(new ArrayList<>());
        noteEntity  = noteRepository.save(noteEntity);
        BeanUtils.copyProperties(noteEntity,note);
        return note;
    }

    @Transactional
    @Override
    public Note updateEntry(String username, Note note) {
        int userId = userService.getUserId(username);
        NoteEntity noteEntity = noteRepository.findByIdAndUserId(note.getId(),userId).orElseThrow(()->new EntityNotFoundException("Note not found"));
        noteEntity.setTitle(note.getTitle());
        noteEntity.setContent(note.getContent());

        if(note.isPublic()){
            noteEntity.setPublic(note.isPublic());
            noteEntity.setReadAccess(note.getReadAccess());
            noteEntity.setWriteAccess(note.getWriteAccess());
        }else{
            noteEntity.setReadAccess(null);
            noteEntity.setWriteAccess(null);
        }
        noteEntity.getLastUpdateBy().add(username);
        noteEntity  = noteRepository.save(noteEntity);
        BeanUtils.copyProperties(noteEntity,note);
        return note;
    }

    @Transactional
    @Override
    public boolean deletEntry(String username, int id) {
        
        int userId = userService.getUserId(username);
        NoteEntity noteEntity = noteRepository.findByIdAndUserId(id,userId).orElseThrow(()->new EntityNotFoundException("Note not found"));
        noteRepository.delete(noteEntity);
        return true;
    }


    @Override
    public Note getByIdShared(int id, String username) {
        NoteEntity noteEntity = noteRepository.findById(id).orElseThrow(()->new EntityNotFoundException("Note not found"));
        if(noteEntity.getReadAccess().contains("ALL")  || noteEntity.getReadAccess().contains(username)){
            Note note = new Note();
            note.setId(id);
            note.setTitle(noteEntity.getTitle());
            note.setContent(noteEntity.getContent());
            return note;
        }
        return null;
    }


    @Override
    public Note updateEntryShared(String username, Note note) {
        NoteEntity noteEntity = noteRepository.findById(note.getId()).orElseThrow(()->new EntityNotFoundException("Note not found"));
        if(noteEntity.getWriteAccess().contains("ALL") || noteEntity.getWriteAccess().contains(username)){
            noteEntity.setTitle(note.getTitle());
            noteEntity.setContent(note.getContent());
            
            noteEntity.getLastUpdateBy().add(username);
            noteRepository.save(noteEntity);
            return note;
        }
        return  null;
    }

    @Override
    public String genrateLink(int noteId) {
        NoteEntity noteEntity = noteRepository.findById(noteId).orElseThrow(()->new EntityNotFoundException("Note not found"));
        if(noteEntity.isPublic()){
            URI uri = ServletUriComponentsBuilder
                    .fromCurrentContextPath()
                    .path("/public/shared/{noteId}")
                    .buildAndExpand(noteId)
                    .toUri();
            return uri.toString();
        }
        return "Public button is off";
    }
}
