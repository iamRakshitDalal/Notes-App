package com.example.notesapp.service;

import com.example.notesapp.entity.UserDetailsEntity;
import com.example.notesapp.repository.UserDetailsRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


import java.util.Optional;

@Service
public class UserDetailServicesImpl implements UserDetailsService {

    final private UserDetailsRepository userDetailsRepository;

    public UserDetailServicesImpl(UserDetailsRepository userDetailsRepository){
        this.userDetailsRepository = userDetailsRepository;
    }
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<UserDetailsEntity> user = userDetailsRepository.findByUsername(username);
        if(user.isPresent()){
            return User.builder()
                    .username(username)
                    .password(user.get().getPassword())
                    .build();
        }
        throw new UsernameNotFoundException("User not found with username: " + username);
    }
}
