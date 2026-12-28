package com.universite.preinscription.service;

import com.universite.preinscription.repository.PaiementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaiementServiceTest {

    @Mock
    private PaiementRepository paiementRepository;

    @InjectMocks
    private PaiementService paiementService;

    @Test
    void montantStrictementPositifEstValide() {
        assertTrue(paiementService.estMontantValide(new BigDecimal("10000.00")));
        assertFalse(paiementService.estMontantValide(BigDecimal.ZERO));
        assertFalse(paiementService.estMontantValide(new BigDecimal("-500")));
        assertFalse(paiementService.estMontantValide(null));
    }

    @Test
    void referenceExistanteEstDetectee() {
        when(paiementRepository.existsByReference("REF-123")).thenReturn(true);
        assertTrue(paiementService.existeReference("REF-123"));
        assertFalse(paiementService.existeReference("  "));
        assertFalse(paiementService.existeReference(null));
    }
}