package com.universite.preinscription.service;

import com.universite.preinscription.entity.Document;
import com.universite.preinscription.entity.DossierPreinscription;
import com.universite.preinscription.exception.DocumentInvalideException;
import com.universite.preinscription.repository.DocumentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @InjectMocks
    private DocumentService documentService;

    @Test
    void doitListerLesDocumentsDUneDossier() {
        Document document = new Document();
        when(documentRepository.findByDossierIdOrderByDateDepotDesc(42L))
                .thenReturn(List.of(document));

        List<Document> documents = documentService.listerDocuments(42L);

        assertEquals(1, documents.size());
        verify(documentRepository).findByDossierIdOrderByDateDepotDesc(42L);
    }

    @Test
    void doitRefuserUnIdentifiantDeDossierInvalide() {
        assertThrows(DocumentInvalideException.class,
                () -> documentService.listerDocuments(0L));
    }

    @Test
    void doitAutoriserLesFormatsPrisEnCharge() {
        assertTrue(documentService.estTypeAutorise("application/pdf"));
        assertTrue(documentService.estTypeAutorise("image/jpeg"));
        assertTrue(documentService.estTypeAutorise("image/png"));
        assertFalse(documentService.estTypeAutorise("text/plain"));
        assertFalse(documentService.estTypeAutorise(null));
    }

    @Test
    void doitValiderLaTailleDuDocument() {
        assertTrue(documentService.estTailleAutorisee(1L));
        assertTrue(documentService.estTailleAutorisee(DocumentService.TAILLE_MAX_DOCUMENT));
        assertFalse(documentService.estTailleAutorisee(0L));
        assertFalse(documentService.estTailleAutorisee(DocumentService.TAILLE_MAX_DOCUMENT + 1));
    }

    @Test
    void doitRefuserUnDocumentSansDossier() {
        Document document = new Document();

        assertThrows(DocumentInvalideException.class,
                () -> documentService.enregistrer(document));
    }

    @Test
    void doitGenererUnCheminInterneEtEnregistrerLeDocument() {
        Document document = new Document();
        document.setDossier(new DossierPreinscription(42L));
        document.setTypeMime("application/pdf");
        document.setTaille(2048L);
        when(documentRepository.save(any(Document.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Document resultat = documentService.enregistrer(document);

        assertNotNull(resultat.getCheminStockage());
        assertTrue(resultat.getCheminStockage().startsWith("documents/"));
        assertTrue(resultat.getCheminStockage().endsWith(".pdf"));
        verify(documentRepository).save(document);
    }
}
