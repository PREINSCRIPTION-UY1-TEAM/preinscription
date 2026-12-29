package com.universite.preinscription.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;

import com.universite.preinscription.security.UtilisateurDetailsService;

/** Configuration de sécurité du backend A2, sans pages HTML ni formulaire Spring. */
@Configuration
public class SecurityConfig {

    /** Fournisseur reliant le chargeur A2 au PasswordEncoder BCrypt d'A1. */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            UtilisateurDetailsService utilisateurDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(utilisateurDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    /** Gestionnaire appelé explicitement par le contrôleur lors de POST /connexion. */
    @Bean
    public AuthenticationManager authenticationManager(DaoAuthenticationProvider provider) {
        return new ProviderManager(provider);
    }

    /** Conserve l'authentification dans une session HTTP côté serveur. */
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    /** Change l'identifiant de session après connexion pour limiter la fixation de session. */
    @Bean
    public SessionAuthenticationStrategy sessionAuthenticationStrategy() {
        return new ChangeSessionIdAuthenticationStrategy();
    }

    /** Le cookie CSRF peut être lu par le client web et renvoyé dans l'en-tête X-XSRF-TOKEN. */
    @Bean
    public CsrfTokenRepository csrfTokenRepository() {
        return CookieCsrfTokenRepository.withHttpOnlyFalse();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            DaoAuthenticationProvider provider,
            SecurityContextRepository contextRepository,
            CsrfTokenRepository csrfTokenRepository) throws Exception {

        http
            .authenticationProvider(provider)
            .securityContext(context -> context.securityContextRepository(contextRepository))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
            .csrf(csrf -> csrf.csrfTokenRepository(csrfTokenRepository))
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .authorizeHttpRequests(auth -> auth
                // Pages publiques et ressources statiques.
                .requestMatchers(
                    "/",
                    "/a-propos",
                    "/formations",
                    "/conditions",
                    "/faq",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/inscription",
                    "/connexion",
                    "/inscription-form",
                    "/connexion-form",
                    "/csrf",
                    "/error"
                ).permitAll()

                .requestMatchers("/deconnexion").authenticated()

                // B2 : gestion des formations

                .requestMatchers(HttpMethod.GET, "/api/formations/toutes")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.GET, "/api/formations/**")
                    .hasAnyRole("ADMIN", "CANDIDAT")

                .requestMatchers("/api/formations/**")
                    .hasRole("ADMIN")
                // Protection des espaces utilisateurs
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/candidat/**").hasRole("CANDIDAT")

                .anyRequest().authenticated());
        // Aucun formLogin ni template : l'authentification est pilotée par l'API REST.
        return http.build();
    }
}
