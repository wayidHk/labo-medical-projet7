package com.inptic.labomedical.controller;

import com.inptic.labomedical.entity.DemandeAnalyse;
import com.inptic.labomedical.entity.Patient;
import com.inptic.labomedical.entity.Resultat;
import com.inptic.labomedical.exception.AccessDeniedBusinessException;
import com.inptic.labomedical.service.CompteRenduPdfService;
import com.inptic.labomedical.service.DemandeAnalyseService;
import com.inptic.labomedical.service.PatientService;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Extension E1 : Espace patient en lecture seule.
 */
@Controller
@RequestMapping("/espace-patient")
public class EspacePatientController {

    private final PatientService patientService;
    private final DemandeAnalyseService demandeAnalyseService;
    private final CompteRenduPdfService compteRenduPdfService;

    public EspacePatientController(PatientService patientService,
                                   DemandeAnalyseService demandeAnalyseService,
                                   CompteRenduPdfService compteRenduPdfService) {
        this.patientService = patientService;
        this.demandeAnalyseService = demandeAnalyseService;
        this.compteRenduPdfService = compteRenduPdfService;
    }

    @GetMapping
    public String accueil(Authentication auth, Model model) {
        Patient patient = patientService.trouverParUsername(auth.getName());
        List<DemandeAnalyse> demandes = demandeAnalyseService.listerParPatient(patient.getId());
        model.addAttribute("patient", patient);
        model.addAttribute("demandes", demandes);
        model.addAttribute("activePage", "espace-patient");
        return "patient-portal/index";
    }

    @GetMapping("/demandes/{id}")
    public String detailDemande(@PathVariable Long id, Authentication auth, Model model) {
        Patient patient = patientService.trouverParUsername(auth.getName());
        DemandeAnalyse demande = demandeAnalyseService.trouverParIdAvecDetails(id);

        if (!demande.getPatient().getId().equals(patient.getId())) {
            throw new AccessDeniedBusinessException("Vous ne pouvez consulter que vos propres résultats d'analyses.");
        }

        List<Resultat> resultatsValides = demande.getResultats().stream()
                .filter(Resultat::isValide)
                .toList();

        model.addAttribute("patient", patient);
        model.addAttribute("demande", demande);
        model.addAttribute("resultatsValides", resultatsValides);
        model.addAttribute("activePage", "espace-patient");
        return "patient-portal/demande-detail";
    }

    @GetMapping("/demandes/{id}/pdf")
    public ResponseEntity<byte[]> telechargerCompteRenduPdf(@PathVariable Long id, Authentication auth) {
        Patient patient = patientService.trouverParUsername(auth.getName());
        DemandeAnalyse demande = demandeAnalyseService.trouverParIdAvecDetails(id);

        if (!demande.getPatient().getId().equals(patient.getId())) {
            throw new AccessDeniedBusinessException("Accès refusé au compte rendu d'un autre patient.");
        }

        byte[] pdf = compteRenduPdfService.genererCompteRenduPdf(demande);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline()
                .filename("compte-rendu-" + demande.getReference() + ".pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }
}
