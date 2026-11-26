package com.inptic.labomedical.controller.api;

import com.inptic.labomedical.dto.api.DemandeResultatsApiDto;
import com.inptic.labomedical.dto.api.ResultatApiDto;
import com.inptic.labomedical.entity.DemandeAnalyse;
import com.inptic.labomedical.entity.Patient;
import com.inptic.labomedical.entity.Resultat;
import com.inptic.labomedical.exception.AccessDeniedBusinessException;
import com.inptic.labomedical.service.DemandeAnalyseService;
import com.inptic.labomedical.service.PatientService;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Extension E2 : API REST de consultation des résultats.
 */
@RestController
@RequestMapping("/api/v1")
public class ResultatApiController {

    private final PatientService patientService;
    private final DemandeAnalyseService demandeAnalyseService;

    public ResultatApiController(PatientService patientService,
                                 DemandeAnalyseService demandeAnalyseService) {
        this.patientService = patientService;
        this.demandeAnalyseService = demandeAnalyseService;
    }

    @GetMapping("/resultats/mes-resultats")
    public List<DemandeResultatsApiDto> mesResultats(Authentication auth) {
        Patient patient = patientService.trouverParUsername(auth.getName());
        return demandeAnalyseService.listerParPatient(patient.getId()).stream()
                .map(d -> toDto(d, true))
                .toList();
    }

    @GetMapping("/demandes/{reference}/resultats")
    public DemandeResultatsApiDto resultatsParDemande(@PathVariable String reference, Authentication auth) {
        DemandeAnalyse demande = demandeAnalyseService.trouverParReferenceAvecDetails(reference);
        boolean estPatient = estRolePatient(auth);
        if (estPatient) {
            Patient patientConnecte = patientService.trouverParUsername(auth.getName());
            if (!demande.getPatient().getId().equals(patientConnecte.getId())) {
                throw new AccessDeniedBusinessException("Vous n'êtes pas autorisé à consulter les résultats d'un autre patient.");
            }
        }
        return toDto(demande, estPatient);
    }

    @GetMapping("/patients/{codePatient}/resultats")
    public List<DemandeResultatsApiDto> resultatsParPatient(@PathVariable String codePatient, Authentication auth) {
        Patient patientCible = patientService.trouverParCode(codePatient);
        boolean estPatient = estRolePatient(auth);
        if (estPatient) {
            Patient patientConnecte = patientService.trouverParUsername(auth.getName());
            if (!patientCible.getId().equals(patientConnecte.getId())) {
                throw new AccessDeniedBusinessException("Accès refusé aux résultats d'un autre patient.");
            }
        }
        return demandeAnalyseService.listerParPatient(patientCible.getId()).stream()
                .map(d -> toDto(d, estPatient))
                .toList();
    }

    private boolean estRolePatient(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_PATIENT".equals(a.getAuthority()));
    }

    private DemandeResultatsApiDto toDto(DemandeAnalyse demande, boolean uniquementValides) {
        List<ResultatApiDto> items = demande.getResultats().stream()
                .filter(r -> !uniquementValides || r.isValide())
                .map(this::toResultatDto)
                .toList();

        return new DemandeResultatsApiDto(
                demande.getReference(),
                demande.getPatient().getCodePatient(),
                demande.getPatient().getNomComplet(),
                demande.getDateDemande(),
                demande.getMedecinPrescripteur(),
                demande.getStatut().getLibelle(),
                demande.getDateValidation(),
                demande.getDateRemise(),
                items
        );
    }

    private ResultatApiDto toResultatDto(Resultat r) {
        return new ResultatApiDto(
                r.getId(),
                r.getAnalyse().getCode(),
                r.getAnalyse().getLibelle(),
                r.getValeurNumerique(),
                r.getValeurTexte(),
                r.getUnite(),
                r.getBorneMinSnapshot(),
                r.getBorneMaxSnapshot(),
                r.isAnormal(),
                r.getNiveauAlerte().name(),
                r.isValide(),
                r.getInterpretationBiologiste(),
                r.getValidePar(),
                r.getDateValidation()
        );
    }
}
