package com.gorent.gorent.services;

import java.time.Instant;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gorent.gorent.DTOs.FinishRegistrationRequest;
import com.gorent.gorent.DTOs.ShortUserInfo;
import com.gorent.gorent.DTOs.UserEmail;
import com.gorent.gorent.DTOs.UserInfo;
import com.gorent.gorent.entity.TempUser;
import com.gorent.gorent.entity.User;
import com.gorent.gorent.entity.UserDetails;
import com.gorent.gorent.entity.UserSimple;
import com.gorent.gorent.entity.User.AccountStatus;
import com.gorent.gorent.exceptions.ResourceNotFoundException;
import com.gorent.gorent.exceptions.UserExistsException;
import com.gorent.gorent.repository.StreetRepository;
import com.gorent.gorent.repository.TempUserRepository;
import com.gorent.gorent.repository.UserRepository;
import com.gorent.gorent.configurations.Constants;

@Service 
public class UserService {
    private final UserRepository userRepo;
    private final TempUserRepository tempUserRepo;
    private final PasswordEncoder passwordEncoder;
    private final StreetRepository streetRepo;
    
    public UserService(UserRepository userRepo, TempUserRepository tempUserRepo, PasswordEncoder passwordEncoder, StreetRepository streetRepo) {
        this.userRepo = userRepo;
        this.tempUserRepo = tempUserRepo;
        this.passwordEncoder = passwordEncoder;
        this.streetRepo = streetRepo;
    }

    /**
     * Starts the registration process: will generate a temporary user with username, email and time to live for 10 minutes
     * @param username username of user to be added to the database
     * @param email email of user that will be verified
     * @return the temp user id
     */
    @Transactional 
    public long registerStart(String username, String email){
        {
            boolean existsByUsername = userRepo.existsByUsername(username);
            boolean existsByEmail = userRepo.existsByEmail(email);
        if (existsByUsername || existsByEmail)
            // user email or username already exists
            throw new UserExistsException(true, existsByUsername, false, existsByEmail);
        }
        if (tempUserRepo.existsByUsername(username))
            // username exists in temp storage, 
            throw new UserExistsException(true, true, true, false);
        
        // add temp user with 10 minute expire time
        var tempUser = new TempUser(username, email, Instant.now().plusSeconds(60 * 10));

        return tempUserRepo.save(tempUser).getId();
    }

    @Transactional 
    public long registerFinish(Long id, FinishRegistrationRequest finRegReq){
        TempUser tempUser = tempUserRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Temp user " + id));
        
        if(tempUser.getExpireAt().isBefore(Instant.now())){
            throw new IllegalStateException("Temp user expired");
        }

        User user = new User(
            tempUser.getUsername(), 
            tempUser.getEmail(), 
            finRegReq.getFname(), 
            finRegReq.getLname(), 
            passwordEncoder.encode(finRegReq.getPassword()), 
            streetRepo.getReferenceById(finRegReq.getLocation()), 
            finRegReq.getDob()
            );
        Long userID = userRepo.save(user).getId();
        tempUserRepo.delete(tempUser);
        return userID;
    }

    public ShortUserInfo login(String username, String password){
        var user = userRepo.findByUsername(username);

        if(user.isEmpty() || ! passwordEncoder.matches(password, user.get().getPasswordHash()))
            throw new IllegalStateException("Incorrect username or password");
        

        return new ShortUserInfo(user.get().getId(), user.get().getUsername(), user.get().getEmail(), null);
    }

    public UserDetails getUserDetails(String username){
        return userRepo.findDetailsByUsername(username)
            .orElseThrow(()->new ResourceNotFoundException("User", username));
    }
    public UserDetails getUserDetails(Long id){
        return userRepo.findDetailsById(id)
            .orElseThrow(()->new ResourceNotFoundException("User", id));   
    }
    public UserDetails getUserDetails(UserEmail email){
        return userRepo.findDetailsByEmail(email.getEmail())
            .orElseThrow(()->new ResourceNotFoundException("User", email.getEmail()));   
    }

    @Transactional 
    public void deleteTempUser(Long tempUserId){
        tempUserRepo.deleteById(tempUserId);
    }

    @Transactional 
    public void deleteUser(Long userId){
        userRepo.deleteById(userId);
    }

    public boolean passwordMatches(Long userId, String password){
        Optional<UserSimple> user = userRepo.findSimpleById(userId);
        return user.isPresent() && passwordEncoder.matches(password, user.get().getPasswordHash());
    }
}
