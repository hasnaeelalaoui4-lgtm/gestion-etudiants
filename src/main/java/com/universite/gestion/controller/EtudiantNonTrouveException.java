package com.universite.gestion.controller;

public class EtudiantNonTrouveException extends RuntimeException {

    public EtudiantNonTrouveException(Long id) {
        super("Étudiant introuvable : " + id);
    }
}
