package com.example.notesapp.service;

import com.example.notesapp.entity.UserDetailsEntity;
import com.example.notesapp.model.User;
import com.example.notesapp.repository.UserDetailsRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService{

    private PasswordEncoder passwordEncoder;
    private UserDetailsRepository userDetailsRepository;


    public UserServiceImpl(UserDetailsRepository userDetailsRepository, PasswordEncoder passwordEncoder){
        this.userDetailsRepository  = userDetailsRepository;
        this.passwordEncoder = passwordEncoder;

    }

    @Override
    public String saveUser(User user) {
        try{
            Optional<UserDetailsEntity> optional = userDetailsRepository.findByUsername(user.getUsername());
            if(optional.isEmpty()){
                UserDetailsEntity userDetailsEntity = new UserDetailsEntity();
                user.setPassword(passwordEncoder.encode(user.getPassword()));
                BeanUtils.copyProperties(user, userDetailsEntity);
                userDetailsRepository.save(userDetailsEntity);;
                return "Register Succesfull";
            }
            return "User exists";
        } catch (Exception e) {
            throw new RuntimeException("An error occurred while saving the user", e);
        }
    }

    @Override
    public User updateUser(User user) {
        try{
            Optional<UserDetailsEntity> optional = userDetailsRepository.findByUsername(user.getUsername());
            if(optional.isPresent()){
                UserDetailsEntity userDetailsEntity = optional.get();
                BeanUtils.copyProperties(user, userDetailsEntity);
                userDetailsEntity = userDetailsRepository.save(userDetailsEntity);
                BeanUtils.copyProperties(userDetailsEntity,user);
                return user;
            }
            return null;
        } catch (Exception e) {
            throw new RuntimeException("An error occurred while saving the user", e);
        }
    }

    @Override
    public boolean deleteUser(String username) {
        try {
            Optional<UserDetailsEntity> optional = userDetailsRepository.findByUsername(username);
            if (optional.isPresent()) {
                UserDetailsEntity userDetailsEntity = optional.get();
                userDetailsRepository.delete(userDetailsEntity);

                return true;
            }
            return false;
        } catch (Exception e) {
            throw new RuntimeException("An error occurred while saving the user", e);
        }
    }

    @Override
    public int getUserId(String username) {

        return userDetailsRepository.findByUsername(username).get().getId();
    }

}
