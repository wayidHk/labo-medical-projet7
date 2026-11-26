package com.inptic.labomedical.controller;

import com.inptic.labomedical.dto.AnalyseFormDto;
import com.inptic.labomedical.dto.ValeurReferenceFormDto;
import com.inptic.labomedical.entity.Analyse;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.service.AnalyseService;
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
@RequestMapping("/analyses")
public class AnalyseController {

    private final AnalyseService analyseService;

    public AnalyseController(AnalyseService analyseService) {
        this.analyseService = analyseService;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String q,
                         @RequestParam(defaultValue = "") String categorie,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "8") int size,
                         @RequestParam(defaultValue = "libelle") String sort,
                         @RequestParam(defaultValue = "asc") String dir,
                         Model model) {
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by(direction, sort));
        Page<Analyse> analysesPage = analyseService.rechercher(q, categorie, pageable);

        model.addAttribute("analysesPage", analysesPage);
        model.addAttribute("categories", analyseService.listerCategories());
        model.addAttribute("q", q);
        model.addAttribute("categorie", categorie);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("reverseDir", "asc".equalsIgnoreCase(dir) ? "desc" : "asc");
        model.addAttribute("activePage", "analyses");
        return "analyses/list";
    }

    @GetMapping("/nouveau")
    public String nouveauForm(Model model) {
        model.addAttribute("analyseForm", new AnalyseFormDto());
        model.addAttribute("edition", false);
        model.addAttribute("activePage", "analyses");
        return "analyses/form";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("analyseForm") AnalyseFormDto dto,
                        BindingResult bindingResult,
                        Authentication auth,
                        RedirectAttributes redirectAttributes,
                        Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("edition", false);
            model.addAttribute("activePage", "analyses");
            return "analyses/form";
        }
        try {
            Analyse saved = analyseService.creer(dto, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Analyse '" + saved.getLibelle() + "' ajoutée au catalogue.");
            return "redirect:/analyses/" + saved.getId();
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("edition", false);
            model.addAttribute("activePage", "analyses");
            return "analyses/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Analyse analyse = analyseService.trouverParId(id);
        ValeurReferenceFormDto vrForm = new ValeurReferenceFormDto();
        vrForm.setParametre(analyse.getLibelle());

        model.addAttribute("analyse", analyse);
        model.addAttribute("valeurRefForm", vrForm);
        model.addAttribute("activePage", "analyses");
        return "analyses/detail";
    }

    @GetMapping("/{id}/modifier")
    public String modifierForm(@PathVariable Long id, Model model) {
        Analyse a = analyseService.trouverParId(id);
        AnalyseFormDto dto = new AnalyseFormDto();
        dto.setId(a.getId());
        dto.setCode(a.getCode());
        dto.setLibelle(a.getLibelle());
        dto.setCategorie(a.getCategorie());
        dto.setTarif(a.getTarif());
        dto.setDelaiHeures(a.getDelaiHeures());
        dto.setDescription(a.getDescription());
        dto.setActif(a.isActif());

        model.addAttribute("analyseForm", dto);
        model.addAttribute("edition", true);
        model.addAttribute("activePage", "analyses");
        return "analyses/form";
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute("analyseForm") AnalyseFormDto dto,
                           BindingResult bindingResult,
                           Authentication auth,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        dto.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("edition", true);
            model.addAttribute("activePage", "analyses");
            return "analyses/form";
        }
        try {
            Analyse saved = analyseService.modifier(id, dto, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Analyse '" + saved.getCode() + "' mise à jour.");
            return "redirect:/analyses/" + saved.getId();
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("edition", true);
            model.addAttribute("activePage", "analyses");
            return "analyses/form";
        }
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            analyseService.supprimer(id, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Analyse supprimée du catalogue.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/analyses";
    }

    @PostMapping("/{id}/valeurs")
    public String ajouterValeurReference(@PathVariable Long id,
                                         @Valid @ModelAttribute("valeurRefForm") ValeurReferenceFormDto dto,
                                         BindingResult bindingResult,
                                         Authentication auth,
                                         RedirectAttributes redirectAttributes,
                                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("analyse", analyseService.trouverParId(id));
            model.addAttribute("activePage", "analyses");
            return "analyses/detail";
        }
        try {
            analyseService.ajouterValeurReference(id, dto, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Plage de valeurs de référence ajoutée.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/analyses/" + id;
    }

    @PostMapping("/{id}/valeurs/{vrId}/supprimer")
    public String supprimerValeurReference(@PathVariable Long id,
                                           @PathVariable Long vrId,
                                           Authentication auth,
                                           RedirectAttributes redirectAttributes) {
        try {
            analyseService.supprimerValeurReference(id, vrId, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Valeur de référence supprimée.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/analyses/" + id;
    }
}
