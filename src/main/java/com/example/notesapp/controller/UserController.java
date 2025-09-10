package com.example.notesapp.controller;



import com.example.notesapp.model.User;
import com.example.notesapp.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    private UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }

    public String getUsername(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        return userName;
    }

    @PutMapping
    public ResponseEntity<?> updatePassword(@RequestBody User user){
        user.setUsername(getUsername());
        user = userService.updateUser(user);
        if(user != null){
            return new ResponseEntity<>(user, HttpStatus.OK);
        }
        return new ResponseEntity<>( HttpStatus.BAD_REQUEST);
    }


    @DeleteMapping()
    public ResponseEntity<?> deleteUser(){
        if(userService.deleteUser(getUsername())){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>( HttpStatus.BAD_REQUEST);
    }

}

