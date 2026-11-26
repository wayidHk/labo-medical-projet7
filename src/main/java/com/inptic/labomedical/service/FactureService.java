package com.inptic.labomedical.service;

import com.inptic.labomedical.dto.PaiementFormDto;
import com.inptic.labomedical.entity.Facture;
import com.inptic.labomedical.entity.enums.StatutPaiement;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.exception.ResourceNotFoundException;
import com.inptic.labomedical.repository.FactureRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FactureService {

    private final FactureRepository factureRepository;
    private final JournalActionService journalActionService;

    public FactureService(FactureRepository factureRepository,
                          JournalActionService journalActionService) {
        this.factureRepository = factureRepository;
        this.journalActionService = journalActionService;
    }

    @Transactional(readOnly = true)
    public Page<Facture> rechercher(String q, StatutPaiement statut, Pageable pageable) {
        return factureRepository.search(q, statut, pageable);
    }

    @Transactional(readOnly = true)
    public Facture trouverParIdAvecDetails(Long id) {
        return factureRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facture introuvable avec l'identifiant " + id));
    }

    @Transactional
    public Facture enregistrerPaiement(Long factureId, PaiementFormDto dto, String auteur) {
        Facture facture = trouverParIdAvecDetails(factureId);
        if (facture.getStatutPaiement() == StatutPaiement.PAYEE) {
            throw new BusinessRuleException("La facture " + facture.getNumero() + " est déjà intégralement payée.");
        }
        BigDecimal montant = dto.getMontant();
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Le montant du paiement doit être strictement positif.");
        }
        BigDecimal resteAPayer = facture.getResteAPayer();
        if (montant.compareTo(resteAPayer) > 0) {
            throw new BusinessRuleException("Le montant saisi (" + montant + " FCFA) dépasse le reste à payer (" + resteAPayer + " FCFA).");
        }

        BigDecimal nouveauMontantPaye = facture.getMontantPaye().add(montant);
        facture.setMontantPaye(nouveauMontantPaye);
        facture.setModePaiement(dto.getModePaiement());
        facture.setDatePaiement(LocalDateTime.now());
        if (dto.getObservations() != null && !dto.getObservations().isBlank()) {
            facture.setObservations(dto.getObservations().trim());
        }

        if (nouveauMontantPaye.compareTo(facture.getMontantTotal()) >= 0) {
            facture.setStatutPaiement(StatutPaiement.PAYEE);
        } else {
            facture.setStatutPaiement(StatutPaiement.PARTIELLE);
        }

        Facture saved = factureRepository.save(facture);
        journalActionService.enregistrer(auteur, "ENCAISSEMENT_FACTURE", "Facture", saved.getId(),
                "Encaissement de " + montant + " FCFA sur " + saved.getNumero()
                        + " (" + dto.getModePaiement().getLibelle() + ") -> " + saved.getStatutPaiement().getLibelle());
        return saved;
    }
}
