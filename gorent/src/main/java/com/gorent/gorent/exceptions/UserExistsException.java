package com.gorent.gorent.exceptions;

public class UserExistsException extends RuntimeException{

    public enum Type{USERNAME, EMAIL;}
    
    private Type by;

    public Type getBy() {
        return by;
    }

    public void setBy(Type by) {
        this.by = by;
    }

    public UserExistsException(String message, Type by) {
        super(message);
        this.by = by;
    }

}
