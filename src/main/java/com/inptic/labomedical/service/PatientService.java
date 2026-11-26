package com.inptic.labomedical.service;

import com.inptic.labomedical.dto.PatientFormDto;
import com.inptic.labomedical.entity.Patient;
import com.inptic.labomedical.entity.Utilisateur;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.exception.ResourceNotFoundException;
import com.inptic.labomedical.repository.DemandeAnalyseRepository;
import com.inptic.labomedical.repository.PatientRepository;
import com.inptic.labomedical.repository.UtilisateurRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final DemandeAnalyseRepository demandeAnalyseRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final JournalActionService journalActionService;

    public PatientService(PatientRepository patientRepository,
                          DemandeAnalyseRepository demandeAnalyseRepository,
                          UtilisateurRepository utilisateurRepository,
                          JournalActionService journalActionService) {
        this.patientRepository = patientRepository;
        this.demandeAnalyseRepository = demandeAnalyseRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.journalActionService = journalActionService;
    }

    @Transactional(readOnly = true)
    public Page<Patient> rechercher(String q, Pageable pageable) {
        return patientRepository.search(q, pageable);
    }

    @Transactional(readOnly = true)
    public List<Patient> listerTous() {
        return patientRepository.findAll(Sort.by(Sort.Direction.ASC, "nom", "prenom"));
    }

    @Transactional(readOnly = true)
    public Patient trouverParId(Long id) {
        return patientRepository.findByIdWithUtilisateur(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient introuvable avec l'identifiant " + id));
    }

    @Transactional(readOnly = true)
    public Patient trouverParCode(String codePatient) {
        return patientRepository.findByCodePatient(codePatient)
                .orElseThrow(() -> new ResourceNotFoundException("Patient introuvable avec le code " + codePatient));
    }

    @Transactional(readOnly = true)
    public Patient trouverParUsername(String username) {
        return patientRepository.findByUtilisateurUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun dossier patient associé à l'utilisateur " + username));
    }

    @Transactional
    public Patient creer(PatientFormDto dto, String auteur) {
        Patient patient = new Patient();
        patient.setCodePatient(genererCodePatientUnique());
        appliquerDonnees(patient, dto);

        Patient saved = patientRepository.save(patient);
        journalActionService.enregistrer(auteur, "CREATION_PATIENT", "Patient", saved.getId(),
                "Enregistrement du patient " + saved.getCodePatient() + " (" + saved.getNomComplet() + ")");
        return saved;
    }

    @Transactional
    public Patient modifier(Long id, PatientFormDto dto, String auteur) {
        Patient patient = trouverParId(id);
        appliquerDonnees(patient, dto);

        Patient saved = patientRepository.save(patient);
        journalActionService.enregistrer(auteur, "MODIFICATION_PATIENT", "Patient", saved.getId(),
                "Modification du patient " + saved.getCodePatient());
        return saved;
    }

    @Transactional
    public void supprimer(Long id, String auteur) {
        Patient patient = trouverParId(id);
        if (demandeAnalyseRepository.existsByPatientId(id)) {
            throw new BusinessRuleException("Impossible de supprimer le patient " + patient.getCodePatient()
                    + " car des demandes d'analyses lui sont déjà associées.");
        }
        patientRepository.delete(patient);
        journalActionService.enregistrer(auteur, "SUPPRESSION_PATIENT", "Patient", id,
                "Suppression du patient " + patient.getCodePatient() + " (" + patient.getNomComplet() + ")");
    }

    private void appliquerDonnees(Patient patient, PatientFormDto dto) {
        patient.setNom(dto.getNom().trim().toUpperCase());
        patient.setPrenom(dto.getPrenom().trim());
        patient.setDateNaissance(dto.getDateNaissance());
        patient.setSexe(dto.getSexe());
        patient.setTelephone(dto.getTelephone().trim());
        patient.setEmail(dto.getEmail() != null && !dto.getEmail().isBlank() ? dto.getEmail().trim() : null);
        patient.setAdresse(dto.getAdresse() != null && !dto.getAdresse().isBlank() ? dto.getAdresse().trim() : null);

        if (dto.getUtilisateurId() != null) {
            Utilisateur user = utilisateurRepository.findById(dto.getUtilisateurId())
                    .orElseThrow(() -> new ResourceNotFoundException("Compte utilisateur introuvable."));
            patient.setUtilisateur(user);
        } else {
            patient.setUtilisateur(null);
        }
    }

    private String genererCodePatientUnique() {
        int annee = LocalDate.now().getYear();
        long compteur = patientRepository.count() + 1;
        String code;
        do {
            code = String.format("PAT-%d-%04d", annee, compteur);
            compteur++;
        } while (patientRepository.existsByCodePatient(code));
        return code;
    }
}
