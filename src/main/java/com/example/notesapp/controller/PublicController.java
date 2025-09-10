package com.example.notesapp.controller;

import com.example.notesapp.model.Note;
import com.example.notesapp.model.User;
import com.example.notesapp.service.NoteService;
import com.example.notesapp.service.UserService;
import com.example.notesapp.utili.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/public")
public class PublicController {

    private AuthenticationManager authenticationManager;
    private UserDetailsService userDetailsService;
    private UserService userService;
    private JwtUtil jwtUtil;
    private NoteService noteService;


    public PublicController(AuthenticationManager authenticationManager, UserDetailsService userDetailsService, UserService userService, JwtUtil jwtUtil, NoteService noteService){
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.userService = userService;
        this.noteService = noteService;
    }



    @GetMapping("/health-check")
    public String healthCheck() {
        
        return "Ok";
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody User user) {
        try{
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword()));
            UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
            return new ResponseEntity<>(jwtUtil.genrateToken(userDetails.getUsername()), HttpStatus.OK);
        }
        catch(Exception e){
            return new ResponseEntity<>("Incorrect username or password",HttpStatus.BAD_REQUEST);
        }
    }
    @PostMapping("/sign-up")
    public ResponseEntity<String> signUp(@RequestBody User user) {
        String s =userService.saveUser(user);
        if(!s.equals("User exists")){
            return new ResponseEntity<>(s,HttpStatus.ACCEPTED);
        }
        return new ResponseEntity<>(s,HttpStatus.BAD_REQUEST);
    }

    @GetMapping("shared/{noteId}")
    public ResponseEntity<?> getNoteEntryByIdShared(@PathVariable int noteId){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        try {
            Note note = noteService.getByIdShared(noteId, username);
            return new ResponseEntity<>(note,HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
    @PutMapping("shared/{noteId}")
    public ResponseEntity<?> updateNoteByIdShared(@RequestBody Note note, @PathVariable int noteId){
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            if (username.equals("anonymousUser")) {
                return new ResponseEntity<>("Login Required", HttpStatus.UNAUTHORIZED);
            }
            note.setId(noteId);
            Note entry =noteService.updateEntryShared(username, note);
            return new ResponseEntity<>(entry, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
