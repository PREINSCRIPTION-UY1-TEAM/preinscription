package com.universite.preinscription.repository;

import com.universite.preinscription.entity.Formation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FormationRepository extends JpaRepository<Formation, Long> {
    Optional<Formation> findByCode(String code);
    
    boolean existsByCode(String code);
    
    List<Formation> findByActifTrue();
}