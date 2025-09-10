package com.example.notesapp.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Note {


    private int id;
    @NonNull
    private String title;
    private String content;
    private boolean isPublic;
    private Instant createdAt;
    private Instant updatedAt;
    private List<String> readAccess;
    private List<String> writeAccess;
    private List<String> lastUpdateBy;
}
