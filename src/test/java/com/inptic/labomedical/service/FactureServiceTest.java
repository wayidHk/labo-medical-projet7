package com.inptic.labomedical.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.inptic.labomedical.dto.PaiementFormDto;
import com.inptic.labomedical.entity.Facture;
import com.inptic.labomedical.entity.enums.ModePaiement;
import com.inptic.labomedical.entity.enums.StatutPaiement;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.repository.FactureRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FactureServiceTest {

    @Mock
    private FactureRepository factureRepository;
    @Mock
    private JournalActionService journalActionService;

    @InjectMocks
    private FactureService factureService;

    private Facture facture;

    @BeforeEach
    void setUp() {
        facture = new Facture();
        facture.setId(1L);
        facture.setNumero("FAC-2026-0001");
        facture.setMontantTotal(new BigDecimal("10000"));
        facture.setMontantPaye(BigDecimal.ZERO);
        facture.setStatutPaiement(StatutPaiement.EN_ATTENTE);
    }

    @Test
    void enregistrerPaiement_partiel_doitPasserAPartielle() {
        PaiementFormDto dto = new PaiementFormDto();
        dto.setMontant(new BigDecimal("4000"));
        dto.setModePaiement(ModePaiement.AIRTEL_MONEY);

        when(factureRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(facture));
        when(factureRepository.save(any(Facture.class))).thenAnswer(inv -> inv.getArgument(0));

        Facture saved = factureService.enregistrerPaiement(1L, dto, "accueil");

        assertEquals(StatutPaiement.PARTIELLE, saved.getStatutPaiement());
        assertEquals(new BigDecimal("4000"), saved.getMontantPaye());
        assertEquals(new BigDecimal("6000"), saved.getResteAPayer());
    }

    @Test
    void enregistrerPaiement_complet_doitPasserAPayee() {
        PaiementFormDto dto = new PaiementFormDto();
        dto.setMontant(new BigDecimal("10000"));
        dto.setModePaiement(ModePaiement.ESPECES);

        when(factureRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(facture));
        when(factureRepository.save(any(Facture.class))).thenAnswer(inv -> inv.getArgument(0));

        Facture saved = factureService.enregistrerPaiement(1L, dto, "accueil");

        assertEquals(StatutPaiement.PAYEE, saved.getStatutPaiement());
        assertEquals(BigDecimal.ZERO, saved.getResteAPayer());
    }

    @Test
    void enregistrerPaiement_depassantReste_doitRefuser() {
        PaiementFormDto dto = new PaiementFormDto();
        dto.setMontant(new BigDecimal("15000"));
        dto.setModePaiement(ModePaiement.CARTE);

        when(factureRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(facture));

        assertThrows(BusinessRuleException.class, () ->
                factureService.enregistrerPaiement(1L, dto, "accueil"));
    }
}
