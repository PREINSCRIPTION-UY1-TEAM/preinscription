
package com.universite.preinscription.repository;

import com.universite.preinscription.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UtilisateurRepository
        extends JpaRepository<Utilisateur, Long> {

    // Rechercher un utilisateur par son email
    Optional<Utilisateur> findByEmail(String email);

    // Vérifier si un email existe déjà
    boolean existsByEmail(String email);
}
