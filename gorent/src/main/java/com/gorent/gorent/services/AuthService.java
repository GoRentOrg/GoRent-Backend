package com.gorent.gorent.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gorent.gorent.DTOs.RegisterRequestDTO;
import com.gorent.gorent.exceptions.UserExistsException;

@Service 
public class AuthService {

    public void authEmail(){}
    public void authOTP(){}
    public void registerStart(RegisterRequestDTO regReq){
        
        /*if(userRepository.existsByUsername(regReq.getUsername()))
            new UserExistsException("User already exists", UserExistsException.Type.USERNAME);*/

        /*if(userRepository.existsByEmail(regReq.getEmail()))
            new UserExistsException("User already exists", UserExistsException.Type.EMAIL);*/
    }

    @Transactional 
    public void registerEnd(){}
    public void loginStart(){}
    public void loginEnd(){}
}
