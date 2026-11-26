package com.inptic.labomedical.controller;

import com.inptic.labomedical.dto.UtilisateurFormDto;
import com.inptic.labomedical.entity.Utilisateur;
import com.inptic.labomedical.entity.enums.Role;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.service.UtilisateurService;
import jakarta.validation.Valid;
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
@RequestMapping("/utilisateurs")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String q,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         Model model) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by(Sort.Direction.ASC, "username"));
        model.addAttribute("utilisateursPage", utilisateurService.rechercher(q, pageable));
        model.addAttribute("q", q);
        model.addAttribute("activePage", "utilisateurs");
        return "utilisateurs/list";
    }

    @GetMapping("/nouveau")
    public String nouveauForm(Model model) {
        model.addAttribute("utilisateurForm", new UtilisateurFormDto());
        model.addAttribute("roles", Role.values());
        model.addAttribute("edition", false);
        model.addAttribute("activePage", "utilisateurs");
        return "utilisateurs/form";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("utilisateurForm") UtilisateurFormDto dto,
                        BindingResult bindingResult,
                        Authentication auth,
                        RedirectAttributes redirectAttributes,
                        Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", Role.values());
            model.addAttribute("edition", false);
            model.addAttribute("activePage", "utilisateurs");
            return "utilisateurs/form";
        }
        try {
            Utilisateur saved = utilisateurService.creer(dto, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Compte '" + saved.getUsername() + "' créé avec succès.");
            return "redirect:/utilisateurs";
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("roles", Role.values());
            model.addAttribute("edition", false);
            model.addAttribute("activePage", "utilisateurs");
            return "utilisateurs/form";
        }
    }

    @GetMapping("/{id}/modifier")
    public String modifierForm(@PathVariable Long id, Model model) {
        Utilisateur u = utilisateurService.trouverParId(id);
        UtilisateurFormDto dto = new UtilisateurFormDto();
        dto.setId(u.getId());
        dto.setUsername(u.getUsername());
        dto.setNomComplet(u.getNomComplet());
        dto.setEmail(u.getEmail());
        dto.setRole(u.getRole());
        dto.setActif(u.isActif());

        model.addAttribute("utilisateurForm", dto);
        model.addAttribute("roles", Role.values());
        model.addAttribute("edition", true);
        model.addAttribute("activePage", "utilisateurs");
        return "utilisateurs/form";
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute("utilisateurForm") UtilisateurFormDto dto,
                           BindingResult bindingResult,
                           Authentication auth,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        dto.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", Role.values());
            model.addAttribute("edition", true);
            model.addAttribute("activePage", "utilisateurs");
            return "utilisateurs/form";
        }
        try {
            Utilisateur saved = utilisateurService.modifier(id, dto, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Compte '" + saved.getUsername() + "' mis à jour.");
            return "redirect:/utilisateurs";
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("roles", Role.values());
            model.addAttribute("edition", true);
            model.addAttribute("activePage", "utilisateurs");
            return "utilisateurs/form";
        }
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            utilisateurService.supprimer(id, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Utilisateur supprimé.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/utilisateurs";
    }
}
