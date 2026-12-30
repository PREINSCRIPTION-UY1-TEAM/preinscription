package com.universite.preinscription.security;

import com.universite.preinscription.entity.Utilisateur;
import com.universite.preinscription.enums.Role;
import com.universite.preinscription.service.UtilisateurService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Tests unitaires du chargement des comptes pour Spring Security. */
class UtilisateurDetailsServiceTest {
    private UtilisateurService utilisateurService;
    private UtilisateurDetailsService detailsService;

    @BeforeEach
    void initialiser() {
        utilisateurService = mock(UtilisateurService.class);
        detailsService = new UtilisateurDetailsService(utilisateurService);
    }

    @Test
    void chargeUnCandidatActifAvecLeRoleAttendu() {
        Utilisateur candidat = utilisateur("candidat@uy1.cm", Role.CANDIDAT, true);
        when(utilisateurService.rechercherParEmail("candidat@uy1.cm")).thenReturn(Optional.of(candidat));
        UserDetails details = detailsService.loadUserByUsername("candidat@uy1.cm");
        assertEquals("candidat@uy1.cm", details.getUsername());
        assertEquals("$2a$12$hash", details.getPassword());
        assertTrue(details.isEnabled());
        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CANDIDAT")));
    }

    @Test
    void conserveLeRoleAdministrateur() {
        Utilisateur admin = utilisateur("admin@uy1.cm", Role.ADMIN, true);
        when(utilisateurService.rechercherParEmail("admin@uy1.cm")).thenReturn(Optional.of(admin));
        UserDetails details = detailsService.loadUserByUsername("admin@uy1.cm");
        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void desactiveUnCompteInactif() {
        Utilisateur inactif = utilisateur("inactif@uy1.cm", Role.CANDIDAT, false);
        when(utilisateurService.rechercherParEmail("inactif@uy1.cm")).thenReturn(Optional.of(inactif));
        assertFalse(detailsService.loadUserByUsername("inactif@uy1.cm").isEnabled());
    }

    @Test
    void refuseUnEmailInconnu() {
        when(utilisateurService.rechercherParEmail("inconnu@uy1.cm")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class,
                () -> detailsService.loadUserByUsername("inconnu@uy1.cm"));
    }

    private Utilisateur utilisateur(String email, Role role, boolean actif) {
        Utilisateur u = new Utilisateur();
        u.setEmail(email);
        u.setMotDePasse("$2a$12$hash");
        u.setRole(role);
        u.setActif(actif);
        return u;
    }
}
