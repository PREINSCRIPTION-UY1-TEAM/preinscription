
package com.universite.preinscription.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuration du mécanisme de hachage des mots de passe.
 *
 * Cette classe fournit un PasswordEncoder partagé entre
 * le service de gestion des utilisateurs (A1) et
 * le système d'authentification (A2).
 *
 * BCrypt permet de protéger les mots de passe avant
 * leur enregistrement dans la base de données.
 *
 * Projet : Préinscription UY1
 * Sprint : 1
 * Squad : A
 */
@Configuration
public class PasswordConfig {

    /**
     * Crée un objet PasswordEncoder géré par Spring.
     *
     * L'annotation @Bean permet aux autres composants
     * de l'application de recevoir automatiquement
     * cet objet par injection de dépendances.
     *
     * @return un encodeur utilisant l'algorithme BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {

        // Utilisation de BCrypt avec un facteur
        // de coût de 12 pour le hachage.
        return new BCryptPasswordEncoder(12);
    }
}
