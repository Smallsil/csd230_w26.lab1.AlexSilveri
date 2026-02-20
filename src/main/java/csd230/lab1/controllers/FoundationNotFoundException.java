package csd230.lab1.controllers;

public class FoundationNotFoundException extends RuntimeException {
    public FoundationNotFoundException(Long id) {
        super("Could not find foundation with ID: " + id);
    }
}