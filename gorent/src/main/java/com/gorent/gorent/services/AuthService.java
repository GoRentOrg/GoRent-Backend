package com.gorent.gorent.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gorent.gorent.DTOs.RegisterRequest;
import com.gorent.gorent.exceptions.UserExistsException;
import com.gorent.gorent.repository.UserRepository;

@Service 
public class AuthService {

    @Autowired
    private final UserRepository userRepository;

    
    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    public void authEmail(String email){}
    public void authOTP(){}
    public Long registerStart(RegisterRequest regReq){
        
        if(userRepository.existsByUsername(regReq.getUsername()))
            new UserExistsException("User already exists", UserExistsException.Type.USERNAME);

        if(userRepository.existsByEmail(regReq.getEmail()))
            new UserExistsException("User already exists", UserExistsException.Type.EMAIL);

        // create new tempUser with email and username set

        Long id = 0l; // store tempUser in temp storage, then get the id

        authEmail(regReq.getEmail());

        return id;
    }

    @Transactional 
    public void registerEnd(){

    }
    public void loginStart(){}
    public void loginEnd(){}
}
