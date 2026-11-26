package com.inptic.labomedical.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.inptic.labomedical.entity.Analyse;
import com.inptic.labomedical.entity.DemandeAnalyse;
import com.inptic.labomedical.entity.Resultat;
import com.inptic.labomedical.entity.enums.NiveauAlerte;
import com.inptic.labomedical.entity.enums.StatutDemande;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.repository.DemandeAnalyseRepository;
import com.inptic.labomedical.repository.ResultatRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ResultatServiceTest {

    @Mock
    private ResultatRepository resultatRepository;
    @Mock
    private DemandeAnalyseRepository demandeAnalyseRepository;
    @Mock
    private JournalActionService journalActionService;

    @InjectMocks
    private ResultatService resultatService;

    private DemandeAnalyse demande;
    private Analyse glycemie;
    private Resultat resultat;

    @BeforeEach
    void setUp() {
        demande = new DemandeAnalyse();
        demande.setId(1L);
        demande.setReference("DEM-2026-0001");
        demande.setStatut(StatutDemande.RECU);

        glycemie = new Analyse();
        glycemie.setId(10L);
        glycemie.setCode("GLY");
        glycemie.setLibelle("Glycémie à jeun");

        resultat = new Resultat();
        resultat.setId(100L);
        resultat.setDemandeAnalyse(demande);
        resultat.setAnalyse(glycemie);
        resultat.setUnite("g/L");
        resultat.setBorneMinSnapshot(new BigDecimal("0.70"));
        resultat.setBorneMaxSnapshot(new BigDecimal("1.10"));
        resultat.setValide(false);
    }

    @Test
    void saisirResultat_valeurValidee_doitRefuserModification_R1() {
        resultat.setValide(true);
        when(resultatRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(resultat));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () ->
                resultatService.saisirResultat(100L, new BigDecimal("0.95"), null, null, "technicien"));

        assertTrue(ex.getMessage().contains("R1"));
    }

    @Test
    void saisirResultat_valeurInferieureBorneMin_doitMarquerAnormalBas_R2() {
        when(resultatRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(resultat));
        when(resultatRepository.save(any(Resultat.class))).thenAnswer(inv -> inv.getArgument(0));

        Resultat saved = resultatService.saisirResultat(100L, new BigDecimal("0.55"), null, "Hypoglycémie", "technicien");

        assertTrue(saved.isAnormal());
        assertEquals(NiveauAlerte.BAS, saved.getNiveauAlerte());
        assertEquals(StatutDemande.EN_COURS, demande.getStatut());
        verify(demandeAnalyseRepository).save(demande);
    }

    @Test
    void saisirResultat_valeurSuperieureBorneMax_doitMarquerAnormalEleve_R2() {
        when(resultatRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(resultat));
        when(resultatRepository.save(any(Resultat.class))).thenAnswer(inv -> inv.getArgument(0));

        Resultat saved = resultatService.saisirResultat(100L, new BigDecimal("1.65"), null, null, "technicien");

        assertTrue(saved.isAnormal());
        assertEquals(NiveauAlerte.ELEVE, saved.getNiveauAlerte());
    }

    @Test
    void saisirResultat_valeurDansLaPlage_doitMarquerNormal() {
        when(resultatRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(resultat));
        when(resultatRepository.save(any(Resultat.class))).thenAnswer(inv -> inv.getArgument(0));

        Resultat saved = resultatService.saisirResultat(100L, new BigDecimal("0.92"), null, null, "technicien");

        assertFalse(saved.isAnormal());
        assertEquals(NiveauAlerte.NORMAL, saved.getNiveauAlerte());
        assertEquals("technicien", saved.getSaisiPar());
        assertNotNull(saved.getDateSaisie());
    }

    @Test
    void validerResultat_nonSaisi_doitLeverException() {
        when(resultatRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(resultat));

        assertThrows(BusinessRuleException.class, () ->
                resultatService.validerResultat(100L, "RAS", "biologiste"));
    }

    @Test
    void validerResultat_dernierResultat_doitPasserDemandeAValide() {
        resultat.setValeurNumerique(new BigDecimal("0.95"));
        demande.setStatut(StatutDemande.EN_COURS);

        when(resultatRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(resultat));
        when(resultatRepository.save(any(Resultat.class))).thenAnswer(inv -> inv.getArgument(0));
        when(resultatRepository.findByDemandeAnalyseIdWithDetails(1L)).thenReturn(List.of(resultat));

        Resultat validated = resultatService.validerResultat(100L, "Conforme", "biologiste");

        assertTrue(validated.isValide());
        assertEquals("biologiste", validated.getValidePar());
        assertEquals(StatutDemande.VALIDE, demande.getStatut());
        assertNotNull(demande.getDateValidation());
        verify(demandeAnalyseRepository).save(demande);
    }
}
