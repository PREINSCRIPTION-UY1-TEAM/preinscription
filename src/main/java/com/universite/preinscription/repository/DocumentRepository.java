package com.universite.preinscription.repository;

import com.universite.preinscription.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByDossierIdOrderByDateDepotDesc(Long dossierId);
}
