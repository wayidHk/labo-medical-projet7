package com.inptic.labomedical.service;

import com.inptic.labomedical.dto.ResultatSaisieBatchDto;
import com.inptic.labomedical.dto.ResultatSaisieDto;
import com.inptic.labomedical.entity.DemandeAnalyse;
import com.inptic.labomedical.entity.Resultat;
import com.inptic.labomedical.entity.enums.NiveauAlerte;
import com.inptic.labomedical.entity.enums.StatutDemande;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.exception.ResourceNotFoundException;
import com.inptic.labomedical.repository.DemandeAnalyseRepository;
import com.inptic.labomedical.repository.ResultatRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResultatService {

    private final ResultatRepository resultatRepository;
    private final DemandeAnalyseRepository demandeAnalyseRepository;
    private final JournalActionService journalActionService;

    public ResultatService(ResultatRepository resultatRepository,
                           DemandeAnalyseRepository demandeAnalyseRepository,
                           JournalActionService journalActionService) {
        this.resultatRepository = resultatRepository;
        this.demandeAnalyseRepository = demandeAnalyseRepository;
        this.journalActionService = journalActionService;
    }

    @Transactional(readOnly = true)
    public List<Resultat> listerPourDemande(Long demandeId) {
        return resultatRepository.findByDemandeAnalyseIdWithDetails(demandeId);
    }

    /**
     * Saisit ou met à jour le résultat d'une analyse (technicien).
     * Applique R1 (immutabilité après validation) et R2 (signalement automatique des valeurs hors plage).
     */
    @Transactional
    public Resultat saisirResultat(Long resultatId,
                                   BigDecimal valeurNumerique,
                                   String valeurTexte,
                                   String commentaireTechnique,
                                   String auteur) {
        Resultat resultat = resultatRepository.findByIdWithDetails(resultatId)
                .orElseThrow(() -> new ResourceNotFoundException("Résultat introuvable avec l'identifiant " + resultatId));

        // R1 : Un résultat validé n'est plus modifiable
        if (resultat.isValide()) {
            throw new BusinessRuleException("Règle R1 : le résultat de l'analyse '"
                    + resultat.getAnalyse().getLibelle() + "' est déjà validé et n'est plus modifiable.");
        }

        boolean aValeurTexte = valeurTexte != null && !valeurTexte.isBlank();
        if (valeurNumerique == null && !aValeurTexte) {
            throw new BusinessRuleException("Veuillez saisir une valeur numérique ou une observation textuelle.");
        }

        resultat.setValeurNumerique(valeurNumerique);
        resultat.setValeurTexte(aValeurTexte ? valeurTexte.trim() : null);
        resultat.setCommentaireTechnique(commentaireTechnique != null && !commentaireTechnique.isBlank()
                ? commentaireTechnique.trim() : null);
        resultat.setSaisiPar(auteur);
        resultat.setDateSaisie(LocalDateTime.now());

        // R2 : Une valeur hors plage est marquée « anormale »
        evaluerConformite(resultat);

        DemandeAnalyse demande = resultat.getDemandeAnalyse();
        if (demande.getStatut() == StatutDemande.RECU) {
            demande.setStatut(StatutDemande.EN_COURS);
            demandeAnalyseRepository.save(demande);
        }

        Resultat saved = resultatRepository.save(resultat);
        journalActionService.enregistrer(auteur, "SAISIE_RESULTAT", "Resultat", saved.getId(),
                "Saisie pour " + demande.getReference() + " / " + saved.getAnalyse().getCode()
                        + (saved.isAnormal() ? " [ANORMAL: " + saved.getNiveauAlerte().name() + "]" : " [NORMAL]"));
        return saved;
    }

    /**
     * Saisie groupée des résultats d'une demande depuis le formulaire technicien.
     */
    @Transactional
    public void saisirResultatsDemande(Long demandeId, ResultatSaisieBatchDto batch, String auteur) {
        if (batch == null || batch.getResultats() == null) {
            return;
        }
        int nbSaisis = 0;
        for (ResultatSaisieDto item : batch.getResultats()) {
            if (item.getResultatId() == null) {
                continue;
            }
            Resultat existing = resultatRepository.findByIdWithDetails(item.getResultatId())
                    .orElseThrow(() -> new ResourceNotFoundException("Résultat introuvable : " + item.getResultatId()));
            if (!existing.getDemandeAnalyse().getId().equals(demandeId)) {
                throw new BusinessRuleException("Résultat incohérent avec la demande sélectionnée.");
            }
            if (existing.isValide()) {
                continue;
            }
            boolean hasInput = item.getValeurNumerique() != null
                    || (item.getValeurTexte() != null && !item.getValeurTexte().isBlank());
            if (hasInput) {
                saisirResultat(item.getResultatId(), item.getValeurNumerique(),
                        item.getValeurTexte(), item.getCommentaireTechnique(), auteur);
                nbSaisis++;
            }
        }
        if (nbSaisis == 0) {
            throw new BusinessRuleException("Aucun résultat modifiable n'a été saisi.");
        }
    }

    /**
     * Validation individuelle d'un résultat par le biologiste (F4).
     */
    @Transactional
    public Resultat validerResultat(Long resultatId, String interpretationBiologiste, String auteur) {
        Resultat resultat = resultatRepository.findByIdWithDetails(resultatId)
                .orElseThrow(() -> new ResourceNotFoundException("Résultat introuvable avec l'identifiant " + resultatId));

        if (resultat.isValide()) {
            throw new BusinessRuleException("Ce résultat est déjà validé.");
        }
        if (!resultat.isSaisi()) {
            throw new BusinessRuleException("Impossible de valider le résultat de '"
                    + resultat.getAnalyse().getLibelle() + "' car aucune valeur n'a encore été saisie.");
        }

        resultat.setValide(true);
        if (interpretationBiologiste != null && !interpretationBiologiste.isBlank()) {
            resultat.setInterpretationBiologiste(interpretationBiologiste.trim());
        }
        resultat.setValidePar(auteur);
        resultat.setDateValidation(LocalDateTime.now());
        Resultat saved = resultatRepository.save(resultat);

        DemandeAnalyse demande = saved.getDemandeAnalyse();
        List<Resultat> tous = resultatRepository.findByDemandeAnalyseIdWithDetails(demande.getId());
        boolean tousValides = !tous.isEmpty() && tous.stream().allMatch(Resultat::isValide);
        if (tousValides && demande.getStatut() != StatutDemande.REMIS) {
            demande.setStatut(StatutDemande.VALIDE);
            demande.setDateValidation(LocalDateTime.now());
            demandeAnalyseRepository.save(demande);
        }

        journalActionService.enregistrer(auteur, "VALIDATION_RESULTAT", "Resultat", saved.getId(),
                "Validation biologique de " + demande.getReference() + " / " + saved.getAnalyse().getCode());
        return saved;
    }

    /**
     * Validation en lot de tous les résultats saisis d'une demande par le biologiste.
     */
    @Transactional
    public void validerTousLesResultats(Long demandeId, String auteur) {
        List<Resultat> resultats = resultatRepository.findByDemandeAnalyseIdWithDetails(demandeId);
        if (resultats.isEmpty()) {
            throw new BusinessRuleException("Cette demande ne contient aucune analyse.");
        }
        for (Resultat r : resultats) {
            if (!r.isValide()) {
                if (!r.isSaisi()) {
                    throw new BusinessRuleException("Validation complète impossible : l'analyse '"
                            + r.getAnalyse().getLibelle() + "' n'a pas encore de résultat saisi.");
                }
                validerResultat(r.getId(), r.getInterpretationBiologiste(), auteur);
            }
        }
    }

    private void evaluerConformite(Resultat resultat) {
        BigDecimal val = resultat.getValeurNumerique();
        if (val == null) {
            resultat.setAnormal(false);
            resultat.setNiveauAlerte(NiveauAlerte.NORMAL);
            return;
        }
        BigDecimal min = resultat.getBorneMinSnapshot();
        BigDecimal max = resultat.getBorneMaxSnapshot();
        if (min != null && val.compareTo(min) < 0) {
            resultat.setAnormal(true);
            resultat.setNiveauAlerte(NiveauAlerte.BAS);
        } else if (max != null && val.compareTo(max) > 0) {
            resultat.setAnormal(true);
            resultat.setNiveauAlerte(NiveauAlerte.ELEVE);
        } else {
            resultat.setAnormal(false);
            resultat.setNiveauAlerte(NiveauAlerte.NORMAL);
        }
    }
}
