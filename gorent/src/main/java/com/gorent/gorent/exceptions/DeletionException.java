package com.gorent.gorent.exceptions;

public class DeletionException extends RuntimeException {

    public DeletionException() {
    }

    public DeletionException(String message) {
        super(message);
    }

    public DeletionException(Throwable cause) {
        super(cause);
    }

    public DeletionException(String message, Throwable cause) {
        super(message, cause);
    }

    public DeletionException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

}
