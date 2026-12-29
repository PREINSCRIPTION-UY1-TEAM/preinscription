package com.universite.preinscription.dto;

/** Réponse publique de l'API d'authentification. Aucun mot de passe n'y figure. */
public record AuthResponseDTO(
        boolean succes,
        String message,
        Long utilisateurId,
        String email,
        String role,
        String redirection) {
}
