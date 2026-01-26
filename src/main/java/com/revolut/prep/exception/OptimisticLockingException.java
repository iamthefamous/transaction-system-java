package com.revolut.prep.exception;

public class OptimisticLockingException extends RuntimeException{
    public OptimisticLockingException(String message) {
        super(message);
    }
}