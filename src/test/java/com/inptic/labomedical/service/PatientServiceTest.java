package com.inptic.labomedical.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.inptic.labomedical.dto.PatientFormDto;
import com.inptic.labomedical.entity.Patient;
import com.inptic.labomedical.entity.enums.Sexe;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.exception.ResourceNotFoundException;
import com.inptic.labomedical.repository.DemandeAnalyseRepository;
import com.inptic.labomedical.repository.PatientRepository;
import com.inptic.labomedical.repository.UtilisateurRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;
    @Mock
    private DemandeAnalyseRepository demandeAnalyseRepository;
    @Mock
    private UtilisateurRepository utilisateurRepository;
    @Mock
    private JournalActionService journalActionService;

    @InjectMocks
    private PatientService patientService;

    @Test
    void creer_doitGenererCodePatientEtNormaliserNom() {
        PatientFormDto dto = new PatientFormDto();
        dto.setNom("obame");
        dto.setPrenom("Jean-Luc");
        dto.setDateNaissance(LocalDate.of(1990, 5, 10));
        dto.setSexe(Sexe.M);
        dto.setTelephone("+241 07 00 00 00");

        when(patientRepository.count()).thenReturn(0L);
        when(patientRepository.existsByCodePatient(any())).thenReturn(false);
        when(patientRepository.save(any(Patient.class))).thenAnswer(inv -> {
            Patient p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        Patient saved = patientService.creer(dto, "accueil");

        assertTrue(saved.getCodePatient().startsWith("PAT-"));
        assertEquals("OBAME", saved.getNom());
        verify(journalActionService).enregistrer("accueil", "CREATION_PATIENT", "Patient", 1L,
                "Enregistrement du patient " + saved.getCodePatient() + " (OBAME Jean-Luc)");
    }

    @Test
    void trouverParId_inexistant_doitLeverResourceNotFoundException() {
        when(patientRepository.findByIdWithUtilisateur(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> patientService.trouverParId(999L));
    }

    @Test
    void supprimer_avecDemandesExistantes_doitLeverBusinessRuleException() {
        Patient patient = new Patient();
        patient.setId(1L);
        patient.setCodePatient("PAT-2026-0001");

        when(patientRepository.findByIdWithUtilisateur(1L)).thenReturn(Optional.of(patient));
        when(demandeAnalyseRepository.existsByPatientId(1L)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> patientService.supprimer(1L, "admin"));
    }
}
