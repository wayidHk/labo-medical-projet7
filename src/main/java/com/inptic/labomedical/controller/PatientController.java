package com.inptic.labomedical.controller;

import com.inptic.labomedical.dto.PatientFormDto;
import com.inptic.labomedical.entity.Patient;
import com.inptic.labomedical.entity.enums.Sexe;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.service.DemandeAnalyseService;
import com.inptic.labomedical.service.PatientService;
import com.inptic.labomedical.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;
    private final DemandeAnalyseService demandeAnalyseService;
    private final UtilisateurService utilisateurService;

    public PatientController(PatientService patientService,
                             DemandeAnalyseService demandeAnalyseService,
                             UtilisateurService utilisateurService) {
        this.patientService = patientService;
        this.demandeAnalyseService = demandeAnalyseService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String q,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "8") int size,
                         @RequestParam(defaultValue = "nom") String sort,
                         @RequestParam(defaultValue = "asc") String dir,
                         Model model) {
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by(direction, sort));
        Page<Patient> patients = patientService.rechercher(q, pageable);

        model.addAttribute("patientsPage", patients);
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("reverseDir", "asc".equalsIgnoreCase(dir) ? "desc" : "asc");
        model.addAttribute("activePage", "patients");
        return "patients/list";
    }

    @GetMapping("/nouveau")
    public String nouveauForm(Model model) {
        model.addAttribute("patientForm", new PatientFormDto());
        preparerModelFormulaire(model, false);
        return "patients/form";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("patientForm") PatientFormDto dto,
                        BindingResult bindingResult,
                        Authentication auth,
                        RedirectAttributes redirectAttributes,
                        Model model) {
        if (bindingResult.hasErrors()) {
            preparerModelFormulaire(model, false);
            return "patients/form";
        }
        try {
            Patient saved = patientService.creer(dto, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Patient " + saved.getCodePatient() + " enregistré avec succès.");
            return "redirect:/patients/" + saved.getId();
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            preparerModelFormulaire(model, false);
            return "patients/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Patient patient = patientService.trouverParId(id);
        model.addAttribute("patient", patient);
        model.addAttribute("demandes", demandeAnalyseService.listerParPatient(id));
        model.addAttribute("activePage", "patients");
        return "patients/detail";
    }

    @GetMapping("/{id}/modifier")
    public String modifierForm(@PathVariable Long id, Model model) {
        Patient p = patientService.trouverParId(id);
        PatientFormDto dto = new PatientFormDto();
        dto.setId(p.getId());
        dto.setNom(p.getNom());
        dto.setPrenom(p.getPrenom());
        dto.setDateNaissance(p.getDateNaissance());
        dto.setSexe(p.getSexe());
        dto.setTelephone(p.getTelephone());
        dto.setEmail(p.getEmail());
        dto.setAdresse(p.getAdresse());
        dto.setUtilisateurId(p.getUtilisateur() != null ? p.getUtilisateur().getId() : null);

        model.addAttribute("patientForm", dto);
        preparerModelFormulaire(model, true);
        return "patients/form";
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute("patientForm") PatientFormDto dto,
                           BindingResult bindingResult,
                           Authentication auth,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        dto.setId(id);
        if (bindingResult.hasErrors()) {
            preparerModelFormulaire(model, true);
            return "patients/form";
        }
        try {
            Patient saved = patientService.modifier(id, dto, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Dossier du patient " + saved.getCodePatient() + " mis à jour.");
            return "redirect:/patients/" + saved.getId();
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            preparerModelFormulaire(model, true);
            return "patients/form";
        }
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            patientService.supprimer(id, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Patient supprimé avec succès.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/patients";
    }

    private void preparerModelFormulaire(Model model, boolean edition) {
        model.addAttribute("edition", edition);
        model.addAttribute("sexes", Sexe.values());
        model.addAttribute("comptesPatients", utilisateurService.listerComptesPatientsActifs());
        model.addAttribute("activePage", "patients");
    }
}
