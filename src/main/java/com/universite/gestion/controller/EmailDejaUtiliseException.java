package com.universite.gestion.controller;

public class EmailDejaUtiliseException extends RuntimeException {

    public EmailDejaUtiliseException() {
        super("Cet email est déjà utilisé");
    }
}
