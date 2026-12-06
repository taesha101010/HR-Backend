package com.hr.exception.member3;

public class InvalidManagerException
        extends RuntimeException {

    public InvalidManagerException(String message) {
        super(message);
    }
}