package com.example.notesapp.service;

import com.example.notesapp.model.User;

public interface UserService {
    public String saveUser(User user);
    public User updateUser(User user);
    public boolean deleteUser(String username);
    public int getUserId(String username);
}
