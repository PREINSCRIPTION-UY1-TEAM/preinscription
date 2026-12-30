package com.universite.preinscription.security;

import com.universite.preinscription.entity.Utilisateur;
import com.universite.preinscription.service.UtilisateurService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Charge un compte A1 et le convertit au format attendu par Spring Security. */
@Service
public class UtilisateurDetailsService implements UserDetailsService {

    private final UtilisateurService utilisateurService;

    public UtilisateurDetailsService(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    /** L'adresse email est l'identifiant utilisé pour se connecter. */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurService.rechercherParEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Identifiants incorrects."));

        // Spring vérifie le mot de passe avec le PasswordEncoder BCrypt d'A1.
        // disabled(true) empêche l'authentification d'un compte inactif.
        return User.withUsername(utilisateur.getEmail())
                .password(utilisateur.getMotDePasse())
                .roles(utilisateur.getRole().name())
                .disabled(!utilisateur.isActif())
                .build();
    }
}
