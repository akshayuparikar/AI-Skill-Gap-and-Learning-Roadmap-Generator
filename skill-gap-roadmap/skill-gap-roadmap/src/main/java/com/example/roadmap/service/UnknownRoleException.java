package com.example.roadmap.service;

public class UnknownRoleException extends RuntimeException {
    public UnknownRoleException(String role) {
        super("Unknown target role: " + role);
    }
}
