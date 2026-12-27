package com.universite.preinscription.service;

import com.universite.preinscription.entity.Document;
import com.universite.preinscription.enums.StatutDocument;
import com.universite.preinscription.exception.DocumentInvalideException;
import com.universite.preinscription.repository.DocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class DocumentService {

    public static final long TAILLE_MAX_DOCUMENT = 10L * 1024L * 1024L;

    private static final Set<String> TYPES_MIME_AUTORISES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/png"
    );

    private final DocumentRepository documentRepository;

    public DocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @Transactional(readOnly = true)
    public List<Document> listerDocuments(Long dossierId) {
        if (dossierId == null || dossierId <= 0) {
            throw new DocumentInvalideException("L'identifiant du dossier est invalide.");
        }
        return documentRepository.findByDossierIdOrderByDateDepotDesc(dossierId);
    }

    public boolean estTypeAutorise(String typeMime) {
        if (typeMime == null) {
            return false;
        }
        String typeNormalise = typeMime.strip().toLowerCase(Locale.ROOT);
        int separateur = typeNormalise.indexOf(';');
        if (separateur >= 0) {
            typeNormalise = typeNormalise.substring(0, separateur).strip();
        }
        return TYPES_MIME_AUTORISES.contains(typeNormalise);
    }

    public boolean estTailleAutorisee(long taille) {
        return taille > 0 && taille <= TAILLE_MAX_DOCUMENT;
    }

    @Transactional
    public Document enregistrer(Document document) {
        if (document == null) {
            throw new DocumentInvalideException("Le document est requis.");
        }
        if (document.getDossier() == null) {
            throw new DocumentInvalideException("Chaque document doit appartenir à un dossier.");
        }
        if (!estTypeAutorise(document.getTypeMime())) {
            throw new DocumentInvalideException("Le format du document n'est pas autorisé.");
        }
        if (document.getTaille() == null || !estTailleAutorisee(document.getTaille())) {
            throw new DocumentInvalideException("La taille du document est invalide.");
        }

        if (document.getStatut() == null) {
            document.setStatut(StatutDocument.EN_ATTENTE);
        }

        if (document.getCheminStockage() == null || document.getCheminStockage().isBlank()) {
            document.setCheminStockage(genererCheminStockage(document.getTypeMime()));
        }

        return documentRepository.save(document);
    }

    private String genererCheminStockage(String typeMime) {
        String extension;
        if ("application/pdf".equals(typeMime.strip().toLowerCase(Locale.ROOT))) {
            extension = ".pdf";
        } else if ("image/png".equals(typeMime.strip().toLowerCase(Locale.ROOT))) {
            extension = ".png";
        } else {
            extension = ".jpg";
        }
        return "documents/" + UUID.randomUUID() + extension;
    }
}
