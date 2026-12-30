package com.universite.preinscription.exception;

public class DossierIntrouvableException extends RuntimeException {

    public DossierIntrouvableException() {
        super("Dossier introuvable.");
    }
}