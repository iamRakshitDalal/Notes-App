package com.example.notesapp.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Data
@Entity
@Table(name = "UserDetails")
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailsEntity {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private int id;
    @Column(nullable = false, unique = true)
    private String username;
    private String password;
    @CreationTimestamp
    private Instant createdAt;
}
