package csd230.lab1.controllers;

public class LipstickNotFoundException extends RuntimeException {
    public LipstickNotFoundException(Long id) {
        super("Could not find lipstick with ID: " + id);
    }
}
