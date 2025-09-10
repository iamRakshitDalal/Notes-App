package com.example.notesapp.repository;

import com.example.notesapp.entity.NoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface NoteRepository extends JpaRepository<NoteEntity,Integer> {

    List<NoteEntity> findAllByUserId(int userId);

    Optional<NoteEntity> findByIdAndUserId(int id, int userId);



    
}
