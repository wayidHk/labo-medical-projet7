package com.inptic.labomedical.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.inptic.labomedical.dto.DemandeAnalyseFormDto;
import com.inptic.labomedical.entity.Analyse;
import com.inptic.labomedical.entity.DemandeAnalyse;
import com.inptic.labomedical.entity.Patient;
import com.inptic.labomedical.entity.Resultat;
import com.inptic.labomedical.entity.ValeurReference;
import com.inptic.labomedical.entity.enums.Sexe;
import com.inptic.labomedical.entity.enums.StatutDemande;
import com.inptic.labomedical.entity.enums.StatutPaiement;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.repository.AnalyseRepository;
import com.inptic.labomedical.repository.DemandeAnalyseRepository;
import com.inptic.labomedical.repository.FactureRepository;
import com.inptic.labomedical.repository.PatientRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DemandeAnalyseServiceTest {

    @Mock
    private DemandeAnalyseRepository demandeAnalyseRepository;
    @Mock
    private PatientRepository patientRepository;
    @Mock
    private AnalyseRepository analyseRepository;
    @Mock
    private FactureRepository factureRepository;
    @Mock
    private AnalyseService analyseService;
    @Mock
    private JournalActionService journalActionService;

    @InjectMocks
    private DemandeAnalyseService demandeAnalyseService;

    @Test
    void creerDemande_doitCreerResultatsEtFactureAvecSommeDesTarifs() {
        Patient patient = new Patient();
        patient.setId(1L);
        patient.setCodePatient("PAT-2026-0001");
        patient.setNom("OBAME");
        patient.setPrenom("Jean-Luc");
        patient.setSexe(Sexe.M);
        patient.setDateNaissance(LocalDate.of(1990, 1, 1));

        Analyse a1 = new Analyse();
        a1.setId(10L);
        a1.setCode("GLY");
        a1.setTarif(new BigDecimal("3500"));
        a1.setActif(true);

        Analyse a2 = new Analyse();
        a2.setId(20L);
        a2.setCode("CRP");
        a2.setTarif(new BigDecimal("6000"));
        a2.setActif(true);

        ValeurReference vr1 = new ValeurReference();
        vr1.setUnite("g/L");
        vr1.setBorneMin(new BigDecimal("0.70"));
        vr1.setBorneMax(new BigDecimal("1.10"));

        DemandeAnalyseFormDto dto = new DemandeAnalyseFormDto();
        dto.setPatientId(1L);
        dto.setMedecinPrescripteur("Dr. MBOUMBA");
        dto.setAnalyseIds(List.of(10L, 20L));

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(analyseRepository.findAllById(List.of(10L, 20L))).thenReturn(List.of(a1, a2));
        when(analyseService.choisirValeurReferencePourPatient(a1, patient)).thenReturn(Optional.of(vr1));
        when(analyseService.choisirValeurReferencePourPatient(a2, patient)).thenReturn(Optional.empty());
        when(demandeAnalyseRepository.count()).thenReturn(0L);
        when(factureRepository.count()).thenReturn(0L);
        when(demandeAnalyseRepository.findByReference(any())).thenReturn(Optional.empty());
        when(factureRepository.findByNumero(any())).thenReturn(Optional.empty());
        when(demandeAnalyseRepository.save(any(DemandeAnalyse.class))).thenAnswer(inv -> inv.getArgument(0));

        DemandeAnalyse saved = demandeAnalyseService.creerDemande(dto, "accueil");

        assertEquals(StatutDemande.RECU, saved.getStatut());
        assertEquals(2, saved.getResultats().size());
        assertNotNull(saved.getFacture());
        assertEquals(new BigDecimal("9500"), saved.getFacture().getMontantTotal());
        assertEquals(StatutPaiement.EN_ATTENTE, saved.getFacture().getStatutPaiement());
    }

    @Test
    void marquerCommeRemis_siUnResultatNonValide_doitRefuser_R3() {
        DemandeAnalyse demande = new DemandeAnalyse();
        demande.setId(1L);
        demande.setReference("DEM-2026-0001");
        demande.setStatut(StatutDemande.EN_COURS);

        Resultat r1 = new Resultat();
        r1.setValide(true);
        Resultat r2 = new Resultat();
        r2.setValide(false);
        demande.setResultats(List.of(r1, r2));

        when(demandeAnalyseRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(demande));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () ->
                demandeAnalyseService.marquerCommeRemis(1L, "accueil"));

        assertTrue(ex.getMessage().contains("R3"));
    }

    @Test
    void marquerCommeRemis_siTousResultatsValides_doitPasserARemis_R3() {
        DemandeAnalyse demande = new DemandeAnalyse();
        demande.setId(1L);
        demande.setReference("DEM-2026-0001");
        demande.setStatut(StatutDemande.VALIDE);

        Resultat r1 = new Resultat();
        r1.setValide(true);
        demande.setResultats(List.of(r1));

        when(demandeAnalyseRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(demande));
        when(demandeAnalyseRepository.save(any(DemandeAnalyse.class))).thenAnswer(inv -> inv.getArgument(0));

        DemandeAnalyse remis = demandeAnalyseService.marquerCommeRemis(1L, "accueil");

        assertEquals(StatutDemande.REMIS, remis.getStatut());
        assertNotNull(remis.getDateRemise());
    }
}
