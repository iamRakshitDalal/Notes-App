package com.example.notesapp.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.lang.NonNull;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {

    private int id;
    @NonNull
    private String username;
    @NonNull
    private String password;
}
