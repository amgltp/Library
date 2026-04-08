package com.adventureBook.Library.exception;

public class AdventureBookException extends RuntimeException {

    private String message;
    private Integer httpStatus;
    private String error;
    private String path;

    public AdventureBookException(Integer httpStatus, String error, String message, String path) {
        super(message);
        this.message = message;
        this.httpStatus = httpStatus;
        this.error = error;
        this.path = path;
    }


}
