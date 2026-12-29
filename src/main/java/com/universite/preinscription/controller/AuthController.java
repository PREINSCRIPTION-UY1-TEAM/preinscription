package com.universite.preinscription.controller;

import com.universite.preinscription.dto.ApiErrorDTO;
import com.universite.preinscription.dto.AuthResponseDTO;
import com.universite.preinscription.dto.ConnexionDTO;
import com.universite.preinscription.dto.InscriptionDTO;
import com.universite.preinscription.entity.Utilisateur;
import com.universite.preinscription.exception.EmailDejaUtiliseException;
import com.universite.preinscription.service.UtilisateurService;
import com.universite.preinscription.exception.FormationIntrouvableException;
import com.universite.preinscription.exception.CodeFormationDejaUtiliseException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

/** API REST A2 : inscription, connexion et déconnexion. Aucune vue HTML n'est générée ici. */
@RestController
public class AuthController {

    private final UtilisateurService utilisateurService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;

    public AuthController(UtilisateurService utilisateurService,
                          AuthenticationManager authenticationManager,
                          SecurityContextRepository securityContextRepository,
                          SessionAuthenticationStrategy sessionAuthenticationStrategy) {
        this.utilisateurService = utilisateurService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.sessionAuthenticationStrategy = sessionAuthenticationStrategy;
    }

    /** Fournit le jeton CSRF nécessaire aux requêtes POST du client web. */
    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken csrfToken) {
        return Map.of("headerName", csrfToken.getHeaderName(), "token", csrfToken.getToken());
    }

    /** Crée un compte candidat en déléguant toutes les règles métier à A1. */
    @PostMapping("/inscription")
    public ResponseEntity<AuthResponseDTO> inscrire(@Valid @RequestBody InscriptionDTO dto) {
        Utilisateur utilisateur = utilisateurService.inscrire(dto);
        AuthResponseDTO reponse = new AuthResponseDTO(
                true, "Compte candidat créé. Vous pouvez vous connecter.",
                utilisateur.getId(), utilisateur.getEmail(),
                utilisateur.getRole().name(), "/connexion");
        return ResponseEntity.status(HttpStatus.CREATED).body(reponse);
    }

    /** Authentifie l'utilisateur, crée sa session et retourne sa destination selon son rôle. */
    @PostMapping("/connexion")
    public ResponseEntity<AuthResponseDTO> connecter(
            @Valid @RequestBody ConnexionDTO dto,
            HttpServletRequest request,
            HttpServletResponse response) {

        // Le gestionnaire délègue la recherche à UtilisateurDetailsService,
        // puis compare le mot de passe fourni avec le hash BCrypt d'A1.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail().strip().toLowerCase(), dto.getMotDePasse()));

        // Applique la protection contre la fixation de session.
        sessionAuthenticationStrategy.onAuthentication(authentication, request, response);

        // Enregistre explicitement le contexte pour conserver la session entre les requêtes.
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        String role = admin ? "ADMIN" : "CANDIDAT";
        String destination = admin ? "/admin/dashboard" : "/candidat/dashboard";

        // La réponse ne contient ni le mot de passe saisi ni son hash.
        return ResponseEntity.ok(new AuthResponseDTO(
                true, "Connexion réussie.", null,
                authentication.getName(), role, destination));
    }

    /** Invalide la session courante et supprime le contexte de sécurité. */
    @PostMapping("/deconnexion")
    public ResponseEntity<Map<String, String>> deconnecter(
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response) {
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return ResponseEntity.ok(Map.of("message", "Déconnexion réussie."));
    }
}

/** Traduit les erreurs métier et d'authentification en réponses HTTP JSON. */
@RestControllerAdvice
class AuthExceptionHandler {

    @ExceptionHandler(EmailDejaUtiliseException.class)
    public ResponseEntity<ApiErrorDTO> emailDejaUtilise(EmailDejaUtiliseException exception) {
        return erreur(HttpStatus.CONFLICT, "Conflit", exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorDTO> donneesInvalides(IllegalArgumentException exception) {
        return erreur(HttpStatus.BAD_REQUEST, "Requête invalide", exception.getMessage());
    }

    @ExceptionHandler({BadCredentialsException.class, DisabledException.class})
    public ResponseEntity<ApiErrorDTO> authentificationRefusee(Exception exception) {
        // Même message pour un email inconnu, un mot de passe erroné
        // ou un compte désactivé afin de ne pas révéler l'existence du compte.
        return erreur(HttpStatus.UNAUTHORIZED, "Authentification refusée",
                "Adresse email ou mot de passe incorrect, ou compte désactivé.");
    }

    // B2 : formation introuvable
    @ExceptionHandler(FormationIntrouvableException.class)
    public ResponseEntity<ApiErrorDTO> formationIntrouvable(
            FormationIntrouvableException exception) {

        return erreur(
            HttpStatus.NOT_FOUND,
            "Formation introuvable",
            exception.getMessage()
        );
    }

    // B2 : code de formation déjà utilisé
    @ExceptionHandler(CodeFormationDejaUtiliseException.class)
    public ResponseEntity<ApiErrorDTO> codeFormationDejaUtilise(
            CodeFormationDejaUtiliseException exception) {

        return erreur(
            HttpStatus.CONFLICT,
            "Conflit",
            exception.getMessage()
        );
    }

    private ResponseEntity<ApiErrorDTO> erreur(HttpStatus statut, String titre, String message) {
        ApiErrorDTO corps = new ApiErrorDTO(Instant.now(), statut.value(), titre, message);
        return ResponseEntity.status(statut).body(corps);
    }
}
