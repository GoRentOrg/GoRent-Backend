package com.gorent.gorent.exceptions;

public class UserExistsException extends RuntimeException{
    private boolean exists;
    private boolean user;
    private boolean temp;
    private boolean email;

    
    
    /**
     * Constructor for User exists Exception
     * @param exists the user exists
     * @param user exists by username
     * @param temp false: long-term storage, true: short-term storage
     * @param email exists by email
     */
    public UserExistsException(boolean exists, boolean user, boolean temp, boolean email) {
        this.exists = exists;
        this.user = user;
        this.temp = temp;
        this.email = email;
    }
    public UserExistsException(String message, boolean exists, boolean user, boolean temp, boolean email) {
        super(message);
        this.exists = exists;
        this.user = user;
        this.temp = temp;
        this.email = email;
    }
    public UserExistsException(Throwable cause, boolean exists, boolean user, boolean temp, boolean email) {
        super(cause);
        this.exists = exists;
        this.user = user;
        this.temp = temp;
        this.email = email;
    }
    public UserExistsException(String message, Throwable cause, boolean exists, boolean user, boolean temp,
            boolean email) {
        super(message, cause);
        this.exists = exists;
        this.user = user;
        this.temp = temp;
        this.email = email;
    }
    public UserExistsException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace,
            boolean exists, boolean user, boolean temp, boolean email) {
        super(message, cause, enableSuppression, writableStackTrace);
        this.exists = exists;
        this.user = user;
        this.temp = temp;
        this.email = email;
    }
    public boolean exists() {
        return exists;
    }
    public void exists(boolean exists) {
        this.exists = exists;
    }
    public boolean byUsername() {
        return user;
    }
    public void byUsername(boolean user) {
        this.user = user;
    }
    public boolean byEmail() {
        return email;
    }
    public void byEmail(boolean email) {
        this.email = email;
    }
    public boolean isTemp() {
        return temp;
    }
    public void setTemp(boolean temp) {
        this.temp = temp;
    }

    
}
