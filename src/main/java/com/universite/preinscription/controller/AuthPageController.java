package com.universite.preinscription.controller;

import java.util.Locale;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.universite.preinscription.dto.InscriptionDTO;
import com.universite.preinscription.exception.EmailDejaUtiliseException;
import com.universite.preinscription.service.UtilisateurService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@Controller
public class AuthPageController {

    private final UtilisateurService utilisateurService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;

    public AuthPageController(
            UtilisateurService utilisateurService,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            SessionAuthenticationStrategy sessionAuthenticationStrategy) {

        this.utilisateurService = utilisateurService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.sessionAuthenticationStrategy = sessionAuthenticationStrategy;
    }

    // Affichage du formulaire d'inscription.
    @GetMapping("/inscription")
    public String afficherInscription(Model model) {

        model.addAttribute("inscriptionDTO", new InscriptionDTO());

        return "auth/inscription";
    }

    // Traitement du formulaire d'inscription.
    @PostMapping("/inscription-form")
    public String inscrire(
            @Valid @ModelAttribute("inscriptionDTO") InscriptionDTO dto,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return "auth/inscription";
        }

        try {

            utilisateurService.inscrire(dto);

            return "redirect:/connexion?inscription=success";

        } catch (EmailDejaUtiliseException exception) {

            model.addAttribute(
                    "erreurInscription",
                    exception.getMessage()
            );

        } catch (IllegalArgumentException exception) {

            model.addAttribute(
                    "erreurInscription",
                    exception.getMessage()
            );
        }

        return "auth/inscription";
    }

    // Affichage du formulaire de connexion.
    @GetMapping("/connexion")
    public String afficherConnexion() {

        return "auth/connexion";
    }

    // Traitement du formulaire de connexion.
    @PostMapping("/connexion-form")
    public String connecter(
            @RequestParam("username") String email,
            @RequestParam("password") String motDePasse,
            HttpServletRequest request,
            HttpServletResponse response) {

        try {

            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    email.strip().toLowerCase(Locale.ROOT),
                                    motDePasse
                            )
                    );

            // Protection contre la fixation de session.
            sessionAuthenticationStrategy.onAuthentication(
                    authentication,
                    request,
                    response
            );

            // Création et enregistrement du contexte de sécurité.
            SecurityContext context =
                    SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);

            SecurityContextHolder.setContext(context);

            securityContextRepository.saveContext(
                    context,
                    request,
                    response
            );

            // Redirection selon le rôle.
            boolean admin = authentication.getAuthorities().stream()
                    .anyMatch(authority ->
                            authority.getAuthority().equals("ROLE_ADMIN"));

            return admin
                    ? "redirect:/admin/dashboard"
                    : "redirect:/candidat/dashboard";

        } catch (AuthenticationException exception) {

            SecurityContextHolder.clearContext();

            return "redirect:/connexion?error";
        }
    }
}