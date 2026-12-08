package com.example.Task_Management_System.exception;

public class DuplicateResourceException extends RuntimeException{
    public DuplicateResourceException(String msg) {
        super(msg);
    }
}
