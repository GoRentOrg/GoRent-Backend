package com.gorent.gorent.DTOs;

import java.time.LocalDate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class FinishRegistrationRequest {

    @NotBlank(message = "Password must not be blank")
    @Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).*$", message = "Password must contain at least one lowercase letter, one uppercase letter, one digit, and one special character")
    private String password;

    @Size(min = 3, max = 100, message = "Nickname must be between 3 and 100 characters")
@Pattern(regexp = ".*\\S.*", message = "Nickname must not be blank")
private String nickname;

// Date of birth
@NotNull(message = "Date of birth is required")
@PastOrPresent(message = "Date of birth cannot be in the future")
private LocalDate dateOfBirth;

public FinishRegistrationRequest(
        @NotBlank(message = "Password must not be blank") @Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters") @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).*$", message = "Password must contain at least one lowercase letter, one uppercase letter, one digit, and one special character") String password,
        @Size(min = 3, max = 100, message = "Nickname must be between 3 and 100 characters") @Pattern(regexp = ".*\\S.*", message = "Nickname must not be blank") String nickname,
        @NotNull(message = "Date of birth is required") @PastOrPresent(message = "Date of birth cannot be in the future") LocalDate dateOfBirth) {
    this.password = password;
    this.nickname = nickname;
    this.dateOfBirth = dateOfBirth;
}

@AssertTrue(message = "Date of birth must not be before 1850-01-01")
private boolean isDateOfBirthNotTooOld() {
    return dateOfBirth == null || !dateOfBirth.isBefore(LocalDate.of(1850, 1, 1));
}

public String getPassword() {
    return password;
}

public void setPassword(String password) {
    this.password = password;
}

public String getNickname() {
    return nickname;
}

public void setNickname(String nickname) {
    this.nickname = nickname;
}

public LocalDate getDateOfBirth() {
    return dateOfBirth;
}

public void setDateOfBirth(LocalDate dateOfBirth) {
    this.dateOfBirth = dateOfBirth;
}
}
