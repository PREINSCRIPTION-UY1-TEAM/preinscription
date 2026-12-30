
package com.universite.preinscription.integration;

import com.universite.preinscription.dto.InscriptionDTO;
import com.universite.preinscription.entity.Utilisateur;
import com.universite.preinscription.exception.EmailDejaUtiliseException;
import com.universite.preinscription.repository.UtilisateurRepository;
import com.universite.preinscription.service.UtilisateurService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Test d'intégration des inscriptions concurrentes.
 *
 * Cette classe vérifie que deux candidats ne peuvent
 * pas créer simultanément deux comptes utilisant
 * la même adresse email.
 *
 * Contrairement aux tests unitaires, les insertions
 * sont réellement exécutées dans la base H2.
 *
 * Projet : Préinscription UY1
 * Sprint : 1
 * Squad : A
 * Responsable : A1 - Gestion des utilisateurs
 */
@SpringBootTest
class InscriptionConcurrenteTest {

    // =====================================================
    // DEPENDANCES
    // =====================================================

    @Autowired
    private UtilisateurService utilisateurService;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    /**
     * Espion Mockito conservant le véritable encodeur BCrypt.
     *
     * Il permet de synchroniser les deux inscriptions
     * après la vérification initiale de l'adresse email.
     */
    @MockitoSpyBean
    private PasswordEncoder passwordEncoder;


    // =====================================================
    // TEST DES INSCRIPTIONS CONCURRENTES
    // =====================================================

    /**
     * Vérifie que deux inscriptions simultanées
     * produisent exactement un compte.
     *
     * La seconde inscription doit être refusée
     * avec notre exception métier personnalisée.
     */
    @Test
    @DisplayName("Deux inscriptions concurrentes avec le même email")
    void refuserInscriptionsConcurrentes() throws Exception {

        // 1. Génération d'une adresse email unique
        // pour isoler ce test des autres tests.
        String email = UUID.randomUUID() + "@example.com";

        String motDePasse = "Etudiant@2027";

        // 2. Création d'une barrière de synchronisation.
        // Les deux threads doivent atteindre cette
        // barrière avant de poursuivre leur exécution.
        CyclicBarrier barriere = new CyclicBarrier(2);

        // 3. Synchronisation au moment du hachage.
        //
        // A ce stade, les deux inscriptions ont déjà
        // vérifié que l'adresse email était disponible.
        //
        // Le véritable hachage BCrypt reste exécuté.
        doAnswer(invocation -> {

            barriere.await(10, TimeUnit.SECONDS);

            return invocation.callRealMethod();

        }).when(passwordEncoder).encode(motDePasse);

        // 4. Création d'un groupe de deux threads.
        ExecutorService executor =
            Executors.newFixedThreadPool(2);

        try {

            // 5. Préparation des deux inscriptions.
            Callable<Boolean> inscription1 = () ->
                tenterInscription(email, motDePasse);

            Callable<Boolean> inscription2 = () ->
                tenterInscription(email, motDePasse);

            // 6. Lancement des deux inscriptions.
            Future<Boolean> resultat1 =
                executor.submit(inscription1);

            Future<Boolean> resultat2 =
                executor.submit(inscription2);

            // 7. Récupération des résultats.
            // Le délai évite une attente infinie.
            boolean succes1 =
                resultat1.get(30, TimeUnit.SECONDS);

            boolean succes2 =
                resultat2.get(30, TimeUnit.SECONDS);

            // 8. Comptage des inscriptions réussies.
            int nombreSucces =
                (succes1 ? 1 : 0) +
                (succes2 ? 1 : 0);

            // Une seule inscription doit réussir.
            assertEquals(1, nombreSucces);

            // 9. Vérification réelle dans la base H2.
            List<Utilisateur> utilisateurs =
                utilisateurRepository.findAll()
                    .stream()
                    .filter(u -> email.equals(u.getEmail()))
                    .toList();

            // La base ne doit contenir qu'un seul compte
            // correspondant à cette adresse email.
            assertEquals(1, utilisateurs.size());

        } finally {

            // 10. Arrêt des threads.
            executor.shutdownNow();

            // Attente de la fin des tâches avant
            // de nettoyer les données du test.
            if (!executor.awaitTermination(
                    30, TimeUnit.SECONDS)) {

                throw new IllegalStateException(
                    "Les threads du test ne sont pas terminés."
                );
            }

            // 11. Nettoyage du compte créé pendant le test.
            utilisateurRepository.findByEmail(email)
                .ifPresent(utilisateurRepository::delete);
        }
    }


    // =====================================================
    // METHODES UTILITAIRES
    // =====================================================

    /**
     * Tente de créer un compte candidat.
     *
     * @param email adresse email utilisée
     * @param motDePasse mot de passe du candidat
     * @return true si l'inscription réussit,
     *         false si l'adresse email est déjà utilisée
     */
    private boolean tenterInscription(
            String email,
            String motDePasse) {

        // Chaque thread possède son propre DTO.
        InscriptionDTO dto = new InscriptionDTO();

        dto.setNom("Kamga");
        dto.setPrenom("Paul");
        dto.setEmail(email);
        dto.setTelephone("+237699123456");
        dto.setMotDePasse(motDePasse);
        dto.setConfirmationMotDePasse(motDePasse);

        try {

            utilisateurService.inscrire(dto);

            return true;

        } catch (EmailDejaUtiliseException exception) {

            // Vérifie que le refus provient bien
            // d'une violation détectée par la base,
            // et non de la vérification initiale.
            assertNotNull(exception.getCause());

            return false;
        }
    }
}
