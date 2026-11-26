package com.inptic.labomedical.controller;

import com.inptic.labomedical.dto.DemandeAnalyseFormDto;
import com.inptic.labomedical.entity.DemandeAnalyse;
import com.inptic.labomedical.entity.enums.StatutDemande;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.service.AnalyseService;
import com.inptic.labomedical.service.CompteRenduPdfService;
import com.inptic.labomedical.service.DemandeAnalyseService;
import com.inptic.labomedical.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/demandes")
public class DemandeAnalyseController {

    private final DemandeAnalyseService demandeAnalyseService;
    private final PatientService patientService;
    private final AnalyseService analyseService;
    private final CompteRenduPdfService compteRenduPdfService;

    public DemandeAnalyseController(DemandeAnalyseService demandeAnalyseService,
                                    PatientService patientService,
                                    AnalyseService analyseService,
                                    CompteRenduPdfService compteRenduPdfService) {
        this.demandeAnalyseService = demandeAnalyseService;
        this.patientService = patientService;
        this.analyseService = analyseService;
        this.compteRenduPdfService = compteRenduPdfService;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String q,
                         @RequestParam(required = false) StatutDemande statut,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "8") int size,
                         @RequestParam(defaultValue = "dateDemande") String sort,
                         @RequestParam(defaultValue = "desc") String dir,
                         Model model) {
        Sort.Direction direction = "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by(direction, sort));
        Page<DemandeAnalyse> demandesPage = demandeAnalyseService.rechercher(q, statut, pageable);

        model.addAttribute("demandesPage", demandesPage);
        model.addAttribute("statuts", StatutDemande.values());
        model.addAttribute("q", q);
        model.addAttribute("statut", statut);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("reverseDir", "asc".equalsIgnoreCase(dir) ? "desc" : "asc");
        model.addAttribute("activePage", "demandes");
        return "demandes/list";
    }

    @GetMapping("/nouveau")
    public String nouveauForm(@RequestParam(required = false) Long patientId, Model model) {
        DemandeAnalyseFormDto dto = new DemandeAnalyseFormDto();
        dto.setPatientId(patientId);
        model.addAttribute("demandeForm", dto);
        preparerModelFormulaire(model);
        return "demandes/form";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("demandeForm") DemandeAnalyseFormDto dto,
                        BindingResult bindingResult,
                        Authentication auth,
                        RedirectAttributes redirectAttributes,
                        Model model) {
        if (bindingResult.hasErrors()) {
            preparerModelFormulaire(model);
            return "demandes/form";
        }
        try {
            DemandeAnalyse saved = demandeAnalyseService.creerDemande(dto, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Demande " + saved.getReference() + " créée avec sa facture associée.");
            return "redirect:/demandes/" + saved.getId();
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            preparerModelFormulaire(model);
            return "demandes/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        DemandeAnalyse demande = demandeAnalyseService.trouverParIdAvecDetails(id);
        model.addAttribute("demande", demande);
        model.addAttribute("activePage", "demandes");
        return "demandes/detail";
    }

    @PostMapping("/{id}/remettre")
    public String remettre(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            DemandeAnalyse saved = demandeAnalyseService.marquerCommeRemis(id, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Le compte rendu " + saved.getReference() + " a été marqué comme remis.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/demandes/" + id;
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            demandeAnalyseService.supprimerDemande(id, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Demande supprimée avec succès.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/demandes/" + id;
        }
        return "redirect:/demandes";
    }

    @GetMapping("/{id}/compte-rendu")
    public String compteRenduHtml(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        DemandeAnalyse demande = demandeAnalyseService.trouverParIdAvecDetails(id);
        if (!demande.isTousResultatsValides()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Règle R3 : le compte rendu officiel n'est éditable que lorsque tous les résultats sont validés.");
            return "redirect:/demandes/" + id;
        }
        model.addAttribute("demande", demande);
        return "demandes/compte-rendu";
    }

    @GetMapping("/{id}/compte-rendu/pdf")
    public ResponseEntity<byte[]> compteRenduPdf(@PathVariable Long id) {
        DemandeAnalyse demande = demandeAnalyseService.trouverParIdAvecDetails(id);
        byte[] pdf = compteRenduPdfService.genererCompteRenduPdf(demande);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline()
                .filename("compte-rendu-" + demande.getReference() + ".pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    private void preparerModelFormulaire(Model model) {
        model.addAttribute("patients", patientService.listerTous());
        model.addAttribute("analyses", analyseService.listerActives());
        model.addAttribute("activePage", "demandes");
    }
}
