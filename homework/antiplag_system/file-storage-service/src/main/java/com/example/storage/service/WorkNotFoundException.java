package com.example.storage.service;

public class WorkNotFoundException extends RuntimeException {
    public WorkNotFoundException(Long id) {
        super("Work " + id + " not found");
    }
}
