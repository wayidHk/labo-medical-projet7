package com.inptic.labomedical.controller;

import com.inptic.labomedical.dto.PaiementFormDto;
import com.inptic.labomedical.entity.Facture;
import com.inptic.labomedical.entity.enums.ModePaiement;
import com.inptic.labomedical.entity.enums.StatutPaiement;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.service.CompteRenduPdfService;
import com.inptic.labomedical.service.FactureService;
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
@RequestMapping("/factures")
public class FactureController {

    private final FactureService factureService;
    private final CompteRenduPdfService compteRenduPdfService;

    public FactureController(FactureService factureService,
                             CompteRenduPdfService compteRenduPdfService) {
        this.factureService = factureService;
        this.compteRenduPdfService = compteRenduPdfService;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String q,
                         @RequestParam(required = false) StatutPaiement statut,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "8") int size,
                         @RequestParam(defaultValue = "dateEmission") String sort,
                         @RequestParam(defaultValue = "desc") String dir,
                         Model model) {
        Sort.Direction direction = "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by(direction, sort));
        Page<Facture> facturesPage = factureService.rechercher(q, statut, pageable);

        model.addAttribute("facturesPage", facturesPage);
        model.addAttribute("statuts", StatutPaiement.values());
        model.addAttribute("q", q);
        model.addAttribute("statut", statut);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("reverseDir", "asc".equalsIgnoreCase(dir) ? "desc" : "asc");
        model.addAttribute("activePage", "factures");
        return "factures/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Facture facture = factureService.trouverParIdAvecDetails(id);
        model.addAttribute("facture", facture);
        model.addAttribute("activePage", "factures");
        return "factures/detail";
    }

    @GetMapping("/{id}/paiement")
    public String paiementForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Facture facture = factureService.trouverParIdAvecDetails(id);
        if (facture.getStatutPaiement() == StatutPaiement.PAYEE) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cette facture est déjà réglée.");
            return "redirect:/factures/" + id;
        }
        PaiementFormDto dto = new PaiementFormDto();
        dto.setMontant(facture.getResteAPayer());
        model.addAttribute("facture", facture);
        model.addAttribute("paiementForm", dto);
        model.addAttribute("modesPaiement", ModePaiement.values());
        model.addAttribute("activePage", "factures");
        return "factures/paiement-form";
    }

    @PostMapping("/{id}/paiement")
    public String encaisser(@PathVariable Long id,
                            @Valid @ModelAttribute("paiementForm") PaiementFormDto dto,
                            BindingResult bindingResult,
                            Authentication auth,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        Facture facture = factureService.trouverParIdAvecDetails(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("facture", facture);
            model.addAttribute("modesPaiement", ModePaiement.values());
            model.addAttribute("activePage", "factures");
            return "factures/paiement-form";
        }
        try {
            Facture saved = factureService.enregistrerPaiement(id, dto, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Paiement enregistré. Statut actuel : " + saved.getStatutPaiement().getLibelle() + ".");
            return "redirect:/factures/" + id;
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("facture", facture);
            model.addAttribute("modesPaiement", ModePaiement.values());
            model.addAttribute("activePage", "factures");
            return "factures/paiement-form";
        }
    }

    @GetMapping("/{id}/recu")
    public String recuHtml(@PathVariable Long id, Model model) {
        Facture facture = factureService.trouverParIdAvecDetails(id);
        model.addAttribute("facture", facture);
        return "factures/recu";
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> facturePdf(@PathVariable Long id) {
        Facture facture = factureService.trouverParIdAvecDetails(id);
        byte[] pdf = compteRenduPdfService.genererFacturePdf(facture);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline()
                .filename("facture-" + facture.getNumero() + ".pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }
}
