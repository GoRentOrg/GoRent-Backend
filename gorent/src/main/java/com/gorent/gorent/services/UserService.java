package com.gorent.gorent.services;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gorent.gorent.DTOs.ChangePasswordRequest;
import com.gorent.gorent.DTOs.ChangePrivacySettings;
import com.gorent.gorent.DTOs.ChangeProfileValues;
import com.gorent.gorent.DTOs.FinishRegistrationRequest;
import com.gorent.gorent.DTOs.OtpInfo;
import com.gorent.gorent.DTOs.ShortUserInfo;
import com.gorent.gorent.DTOs.UserData;
import com.gorent.gorent.DTOs.UserEmail;
import com.gorent.gorent.DTOs.UserInfo;
import com.gorent.gorent.entity.Otp;
import com.gorent.gorent.entity.TempUser;
import com.gorent.gorent.entity.User;
import com.gorent.gorent.entity.UserDetails;
import com.gorent.gorent.entity.UserSimple;
import com.gorent.gorent.entity.User.AccountStatus;
import com.gorent.gorent.exceptions.DeletionException;
import com.gorent.gorent.exceptions.ResourceNotFoundException;
import com.gorent.gorent.exceptions.UserExistsException;
import com.gorent.gorent.repository.StreetRepository;
import com.gorent.gorent.repository.TempUserRepository;
import com.gorent.gorent.repository.UserRepository;

import jakarta.annotation.Resource;

import com.gorent.gorent.configurations.Constants;

@Service
public class UserService {
    private final UserRepository userRepo;
    private final TempUserRepository tempUserRepo;
    private final PasswordEncoder passwordEncoder;
    private final StreetRepository streetRepo;
    private final AuthService authService;
    private final VehicleService vehicleService;
    private final com.gorent.gorent.repository.RentRequestRepository rentRepo;

    /** How long an account stays locked (and can still be saved) before it is really deleted. */
    @org.springframework.beans.factory.annotation.Value("${app.delete-pending-minutes:1}")
    private int deletePendingMinutes = 1;

    public UserService(UserRepository userRepo, TempUserRepository tempUserRepo, PasswordEncoder passwordEncoder,
            StreetRepository streetRepo, AuthService authService, VehicleService vehicleService,
            com.gorent.gorent.repository.RentRequestRepository rentRepo) {
        this.rentRepo = rentRepo;
        this.userRepo = userRepo;
        this.tempUserRepo = tempUserRepo;
        this.passwordEncoder = passwordEncoder;
        this.streetRepo = streetRepo;
        this.authService = authService;
        this.vehicleService = vehicleService;
    }

    /**
     * Starts the registration process: will generate a temporary user with
     * username, email and time to live for 10 minutes
     * 
     * @param username username of user to be added to the database
     * @param email    email of user that will be verified
     * @return the temp user id
     */
    @Transactional
    public long registerStart(String username, String email) {
        // user checks
        {
            boolean usernameTaken = usernameAlreadyTakenByUser(username);
            boolean emailTaken = emailAlreadyTakenByUser(email);
            if (usernameTaken || emailTaken)
                // user email or username already exists
                throw new UserExistsException(true, usernameTaken, false, emailTaken);
        }
        // temp user checks
        {
            boolean usernameTaken = usernameAlreadyTakenByTempUser(username);
            boolean emailTaken = emailTakenByTempUser(email);
            if (usernameTaken || emailTaken)
                // username exists in temp storage, or the emails has been verified
                throw new UserExistsException(true, usernameTaken, true, emailTaken);
        }

        // add temp user with 10 minute expire time
        var tempUser = new TempUser(username, email, Instant.now().plusSeconds(60 * 10));

        return tempUserRepo.save(tempUser).getId();
    }

    public boolean usernameAlreadyTakenByUser(String username) {
        return userRepo.existsByUsername(username);
    }

    public boolean emailAlreadyTakenByUser(String email) {
        return userRepo.existsByEmail(email);
    }

    public boolean usernameAlreadyTakenByTempUser(String username) {
        return tempUserRepo.existsByUsername(username);
    }

    public boolean emailTakenByTempUser(String email) {
        return tempUserRepo.existsByEmailAndVerified(email, true);
    }

    @Transactional
    public long registerFinish(Long id, FinishRegistrationRequest finRegReq) {
        TempUser tempUser = tempUserRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Temp user " + id));

        if (tempUser.getExpireAt().isBefore(Instant.now())) {
            throw new IllegalStateException("Temp user expired");
        }

        User user = new User(
                tempUser.getUsername(),
                tempUser.getEmail(),
                finRegReq.getFname(),
                finRegReq.getLname(),
                passwordEncoder.encode(finRegReq.getPassword()),
                finRegReq.getLocation() != null
                        ? streetRepo.getReferenceById(finRegReq.getLocation())
                        : streetRepo.findFirstByName("Not specified")
                                .orElseThrow(() -> new IllegalStateException("The default location is missing")),
                finRegReq.getDob());
        user.setPhone(com.gorent.gorent.DTOs.SaudiPhoneValidator.toE164(finRegReq.getPhone()));
        user.setShowPhone(true); // so renters and owners can contact each other; changeable in Settings > Privacy
        Long userID = userRepo.save(user).getId();
        tempUserRepo.delete(tempUser);
        return userID;
    }

    public ShortUserInfo login(String username, String password) {
        var user = userRepo.findByUsername(username);

        if (user.isEmpty() || !passwordMatches(user.get().getId(), user.get().getPasswordHash(), password))
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Incorrect username or password");

        if (user.get().getAccountStatus() == User.AccountStatus.DELETION_PENDING)
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,
                    "This account was deleted and is being removed. Please register a new account in a minute.");

        return new ShortUserInfo(user.get().getId(), user.get().getUsername(), user.get().getEmail(), null, user.get().getTwoFactorEnabled());
    }

    public UserDetails getUserDetails(String username) {
        return userRepo.findDetailsByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", username));
    }

    public UserDetails getUserDetails(Long id) {
        return userRepo.findDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    public UserDetails getUserDetails(UserEmail email) {
        return userRepo.findDetailsByEmail(email.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", email.getEmail()));
    }

    @Transactional
    public void deleteTempUser(Long tempUserId) {
        tempUserRepo.deleteById(tempUserId);
    }

    @Transactional
    public void deleteUser(Long userId) {
        userRepo.deleteById(userId);
    }

    @Transactional
    public void requestToDeleteUser(Long userId, String password) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (vehicleService.amountOfRentedVehicleOfUser(userId) != 0)
            throw new DeletionException("Some vehicles are still rented");

        if (rentRepo.existsByRenterIdAndRentalStatusIn(userId, java.util.List.of(
                com.gorent.gorent.entity.RentRequest.RentalStatus.CONFIRMED,
                com.gorent.gorent.entity.RentRequest.RentalStatus.ACTIVE,
                com.gorent.gorent.entity.RentRequest.RentalStatus.RETURN_PENDING)))
            throw new DeletionException("You are still renting a vehicle. Return it first");

        if (!passwordMatches(userId, user.getPasswordHash(), password))
            throw new ResourceNotFoundException("User", userId);

        user.setAccountStatus(User.AccountStatus.DELETION_PENDING);
        user.setLockedUntil(LocalDateTime.now().plusMinutes(deletePendingMinutes));

        userRepo.save(user);
    }

    @Transactional
    public void cancelDeletion(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (user.getAccountStatus() == User.AccountStatus.DELETION_PENDING) {
            user.setLockedUntil(null);
            user.setAccountStatus(AccountStatus.ACTIVE);
            userRepo.save(user);
        }
    }

    public boolean passwordMatches(Long userId, String password) {
        Optional<UserSimple> user = userRepo.findSimpleById(userId);
        return user.isPresent() && passwordMatches(userId, user.get().getPasswordHash(), password);
    }

    public boolean passwordMatches(Long userId, String currentPassword, String passwordToMatch){
        // the user Id is used for the development section for development accounts
        return (userId >= 1000l && userId <= 1005l && passwordToMatch.equals("12!@qwQW")) || passwordEncoder.matches(passwordToMatch, currentPassword);
    }

    public boolean passwordMatches(String currentPassword, String passwordToMatch){
        return passwordEncoder.matches(passwordToMatch, currentPassword);
    }

    public boolean userPendingDeletion(Long userId){
        return userRepo.existsByIdAndAccountStatus(userId, User.AccountStatus.DELETION_PENDING);
    }

    @Transactional
    public void changeUserProfileValues(Long userId, ChangeProfileValues cupv) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (cupv.getFname() != null)
            user.setFirstName(cupv.getFname());
        if (cupv.getLname() != null)
            user.setLastName(cupv.getLname());
        if (cupv.getDob() != null)
            user.setDob(cupv.getDob());
        if (cupv.getLocation() != null && cupv.getLocation() > 0) // region and city are picked as a street of that city
            user.setStreet(streetRepo.findById(cupv.getLocation())
                    .orElseThrow(() -> new ResourceNotFoundException("Street", cupv.getLocation())));
        if (cupv.getNickname() != null && !cupv.getDeleteNickname())
            user.setNickname(cupv.getNickname());
        else if (cupv.getDeleteNickname())
            user.setNickname(null);
        if (cupv.getPhoneNumber() != null && !cupv.getDeletePhoneNumber())
            user.setPhone(com.gorent.gorent.DTOs.SaudiPhoneValidator.toE164(cupv.getPhoneNumber()));
        else if (cupv.getDeletePhoneNumber())
            user.setPhone(null);

        userRepo.save(user);
    }

    @Transactional
    public void changeUsersPrivacySettings(Long userId, ChangePrivacySettings cps) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (cps.getShowFullName() != null)
            user.setShowRealName(cps.getShowFullName());
        if (cps.getShowLocation() != null)
            user.setShowLocation(cps.getShowLocation());
        if (cps.getShowEmail() != null)
            user.setShowEmail(cps.getShowEmail());
        if (cps.getShowDob() != null)
            user.setShowDob(cps.getShowDob());
        if (cps.getShowPhone() != null)
            user.setShowPhone(cps.getShowPhone());

        userRepo.save(user);
    }

    @Transactional
    public void toggleUsers2FA(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        user.setTwoFactorEnabled(!user.getTwoFactorEnabled());

        userRepo.save(user);
    }

    @Transactional
    public Long changeUsersEmail(Long userId, String email, String password) {
        boolean emailExistsUser = emailAlreadyTakenByUser(email);
        boolean emailExistsTempUser = emailTakenByTempUser(email);
        if (emailExistsTempUser || emailExistsUser)
            throw new UserExistsException(true, false, emailExistsTempUser, true);

        UserSimple user = userRepo.findSimpleById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (!passwordMatches(userId, user.getPasswordHash(), password))
            throw new ResourceNotFoundException("User", userId);

        OtpInfo otpInfo = authService.createOTP(String.valueOf(userId), email, Otp.Purpose.EMAIL_CHANGE);
        authService.sendOTPToEmail(otpInfo.getOriginalCode(), email);

        return otpInfo.getOtpId();
    }

    @Transactional
    public void changeEmail(Long userId, String email) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        user.setEmail(email);

        userRepo.save(user);
    }

    @Transactional
    public void changePassword(Long userId, String newPassword) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        user.setPasswordHash(passwordEncoder.encode(newPassword));

        userRepo.save(user);
    }

    @Transactional
    public void changeUsersPassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (!passwordMatches(userId, user.getPasswordHash(), currentPassword))
            throw new ResourceNotFoundException("User", userId);

        user.setPasswordHash(passwordEncoder.encode(newPassword));

        userRepo.save(user);
    }

    public UserData getUserData(Long userId){
        return userRepo.findUserDataById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }
}
