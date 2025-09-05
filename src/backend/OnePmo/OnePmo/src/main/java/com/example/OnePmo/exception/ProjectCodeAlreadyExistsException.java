package com.example.OnePmo.exception;

public class ProjectCodeAlreadyExistsException extends RuntimeException {
    public ProjectCodeAlreadyExistsException(String projectCode) {
        super("Project code '" + projectCode + "' already exists for this company.");
    }
}
