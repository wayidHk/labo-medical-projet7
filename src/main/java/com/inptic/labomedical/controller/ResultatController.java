package com.inptic.labomedical.controller;

import com.inptic.labomedical.dto.ResultatSaisieBatchDto;
import com.inptic.labomedical.dto.ResultatSaisieDto;
import com.inptic.labomedical.entity.DemandeAnalyse;
import com.inptic.labomedical.entity.Resultat;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.service.DemandeAnalyseService;
import com.inptic.labomedical.service.ResultatService;
import jakarta.validation.Valid;
import java.util.List;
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
@RequestMapping("/resultats")
public class ResultatController {

    private final DemandeAnalyseService demandeAnalyseService;
    private final ResultatService resultatService;

    public ResultatController(DemandeAnalyseService demandeAnalyseService,
                              ResultatService resultatService) {
        this.demandeAnalyseService = demandeAnalyseService;
        this.resultatService = resultatService;
    }

    @GetMapping("/technicien")
    public String listeTechnicien(Model model) {
        model.addAttribute("demandes", demandeAnalyseService.listerPourTechnicien());
        model.addAttribute("activePage", "technicien");
        return "resultats/technicien-list";
    }

    @GetMapping("/technicien/demande/{demandeId}")
    public String saisieForm(@PathVariable Long demandeId, Model model) {
        DemandeAnalyse demande = demandeAnalyseService.trouverParIdAvecDetails(demandeId);
        ResultatSaisieBatchDto batch = new ResultatSaisieBatchDto();

        for (Resultat r : demande.getResultats()) {
            ResultatSaisieDto item = new ResultatSaisieDto();
            item.setResultatId(r.getId());
            item.setAnalyseCode(r.getAnalyse().getCode());
            item.setAnalyseLibelle(r.getAnalyse().getLibelle());
            item.setUnite(r.getUnite());
            item.setBorneMin(r.getBorneMinSnapshot());
            item.setBorneMax(r.getBorneMaxSnapshot());
            item.setValide(r.isValide());
            item.setAnormal(r.isAnormal());
            item.setValeurNumerique(r.getValeurNumerique());
            item.setValeurTexte(r.getValeurTexte());
            item.setCommentaireTechnique(r.getCommentaireTechnique());
            batch.getResultats().add(item);
        }

        model.addAttribute("demande", demande);
        model.addAttribute("batchForm", batch);
        model.addAttribute("activePage", "technicien");
        return "resultats/saisie";
    }

    @PostMapping("/technicien/demande/{demandeId}")
    public String enregistrerSaisie(@PathVariable Long demandeId,
                                    @Valid @ModelAttribute("batchForm") ResultatSaisieBatchDto batch,
                                    BindingResult bindingResult,
                                    Authentication auth,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("demande", demandeAnalyseService.trouverParIdAvecDetails(demandeId));
            model.addAttribute("activePage", "technicien");
            return "resultats/saisie";
        }
        try {
            resultatService.saisirResultatsDemande(demandeId, batch, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Les résultats saisis ont été enregistrés et contrôlés automatiquement.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/resultats/technicien/demande/" + demandeId;
    }

    @GetMapping("/biologiste")
    public String listeBiologiste(Model model) {
        List<DemandeAnalyse> demandes = demandeAnalyseService.listerPourBiologiste();
        model.addAttribute("demandes", demandes);
        model.addAttribute("activePage", "biologiste");
        return "resultats/biologiste-list";
    }

    @GetMapping("/biologiste/demande/{demandeId}")
    public String validationVue(@PathVariable Long demandeId, Model model) {
        DemandeAnalyse demande = demandeAnalyseService.trouverParIdAvecDetails(demandeId);
        model.addAttribute("demande", demande);
        model.addAttribute("activePage", "biologiste");
        return "resultats/validation";
    }

    @PostMapping("/biologiste/{resultatId}/valider")
    public String validerUnResultat(@PathVariable Long resultatId,
                                    @RequestParam Long demandeId,
                                    @RequestParam(required = false) String interpretationBiologiste,
                                    Authentication auth,
                                    RedirectAttributes redirectAttributes) {
        try {
            resultatService.validerResultat(resultatId, interpretationBiologiste, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Résultat validé biologiquement.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/resultats/biologiste/demande/" + demandeId;
    }

    @PostMapping("/biologiste/demande/{demandeId}/valider-tout")
    public String validerTout(@PathVariable Long demandeId,
                              Authentication auth,
                              RedirectAttributes redirectAttributes) {
        try {
            resultatService.validerTousLesResultats(demandeId, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Tous les résultats de la demande ont été validés.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/resultats/biologiste/demande/" + demandeId;
    }
}
