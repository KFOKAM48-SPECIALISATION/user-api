package com.example.user_api.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(Long id) {
        super("Utilisateur introuvable avec l'id : " + id);
    }

    public UserNotFoundException(String message) {
        super(message);
    }
}
