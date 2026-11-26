package com.inptic.labomedical.service;

import com.inptic.labomedical.dto.DemandeAnalyseFormDto;
import com.inptic.labomedical.entity.Analyse;
import com.inptic.labomedical.entity.DemandeAnalyse;
import com.inptic.labomedical.entity.Facture;
import com.inptic.labomedical.entity.Patient;
import com.inptic.labomedical.entity.Resultat;
import com.inptic.labomedical.entity.ValeurReference;
import com.inptic.labomedical.entity.enums.NiveauAlerte;
import com.inptic.labomedical.entity.enums.StatutDemande;
import com.inptic.labomedical.entity.enums.StatutPaiement;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.exception.ResourceNotFoundException;
import com.inptic.labomedical.repository.AnalyseRepository;
import com.inptic.labomedical.repository.DemandeAnalyseRepository;
import com.inptic.labomedical.repository.FactureRepository;
import com.inptic.labomedical.repository.PatientRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DemandeAnalyseService {

    private final DemandeAnalyseRepository demandeAnalyseRepository;
    private final PatientRepository patientRepository;
    private final AnalyseRepository analyseRepository;
    private final FactureRepository factureRepository;
    private final AnalyseService analyseService;
    private final JournalActionService journalActionService;

    public DemandeAnalyseService(DemandeAnalyseRepository demandeAnalyseRepository,
                                 PatientRepository patientRepository,
                                 AnalyseRepository analyseRepository,
                                 FactureRepository factureRepository,
                                 AnalyseService analyseService,
                                 JournalActionService journalActionService) {
        this.demandeAnalyseRepository = demandeAnalyseRepository;
        this.patientRepository = patientRepository;
        this.analyseRepository = analyseRepository;
        this.factureRepository = factureRepository;
        this.analyseService = analyseService;
        this.journalActionService = journalActionService;
    }

    @Transactional(readOnly = true)
    public Page<DemandeAnalyse> rechercher(String q, StatutDemande statut, Pageable pageable) {
        return demandeAnalyseRepository.search(q, statut, pageable);
    }

    @Transactional(readOnly = true)
    public DemandeAnalyse trouverParIdAvecDetails(Long id) {
        return demandeAnalyseRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Demande d'analyse introuvable avec l'identifiant " + id));
    }

    @Transactional(readOnly = true)
    public DemandeAnalyse trouverParReferenceAvecDetails(String reference) {
        return demandeAnalyseRepository.findByReferenceWithDetails(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Demande d'analyse introuvable : " + reference));
    }

    @Transactional(readOnly = true)
    public List<DemandeAnalyse> listerParPatient(Long patientId) {
        return demandeAnalyseRepository.findByPatientIdWithDetails(patientId);
    }

    @Transactional(readOnly = true)
    public List<DemandeAnalyse> listerPourTechnicien() {
        return demandeAnalyseRepository.findByStatutInWithPatient(
                List.of(StatutDemande.RECU, StatutDemande.EN_COURS));
    }

    @Transactional(readOnly = true)
    public List<DemandeAnalyse> listerPourBiologiste() {
        return demandeAnalyseRepository.findByStatutInWithPatient(
                List.of(StatutDemande.EN_COURS, StatutDemande.VALIDE));
    }

    /**
     * Crée une demande d'analyses, initialise chaque ligne de résultat avec les valeurs de référence
     * adaptées au patient et génère automatiquement la facture associée.
     */
    @Transactional
    public DemandeAnalyse creerDemande(DemandeAnalyseFormDto dto, String auteur) {
        if (dto.getAnalyseIds() == null || dto.getAnalyseIds().isEmpty()) {
            throw new BusinessRuleException("Veuillez sélectionner au moins une analyse médicale.");
        }

        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient introuvable."));

        List<Long> idsUniques = dto.getAnalyseIds().stream().distinct().toList();
        List<Analyse> analyses = analyseRepository.findAllById(idsUniques);
        if (analyses.size() != idsUniques.size()) {
            throw new BusinessRuleException("Une ou plusieurs analyses sélectionnées sont introuvables.");
        }

        DemandeAnalyse demande = new DemandeAnalyse();
        demande.setReference(genererReferenceUnique());
        demande.setPatient(patient);
        demande.setDateDemande(LocalDateTime.now());
        demande.setMedecinPrescripteur(dto.getMedecinPrescripteur() != null && !dto.getMedecinPrescripteur().isBlank()
                ? dto.getMedecinPrescripteur().trim() : null);
        demande.setObservations(dto.getObservations() != null && !dto.getObservations().isBlank()
                ? dto.getObservations().trim() : null);
        demande.setStatut(StatutDemande.RECU);
        demande.setCreePar(auteur);

        BigDecimal totalFacture = BigDecimal.ZERO;
        for (Analyse analyse : analyses) {
            if (!analyse.isActif()) {
                throw new BusinessRuleException("L'analyse '" + analyse.getLibelle() + "' est désactivée.");
            }
            Resultat resultat = new Resultat();
            resultat.setDemandeAnalyse(demande);
            resultat.setAnalyse(analyse);
            resultat.setAnormal(false);
            resultat.setNiveauAlerte(NiveauAlerte.NORMAL);
            resultat.setValide(false);

            Optional<ValeurReference> vrOpt = analyseService.choisirValeurReferencePourPatient(analyse, patient);
            if (vrOpt.isPresent()) {
                ValeurReference vr = vrOpt.get();
                resultat.setValeurReference(vr);
                resultat.setUnite(vr.getUnite());
                resultat.setBorneMinSnapshot(vr.getBorneMin());
                resultat.setBorneMaxSnapshot(vr.getBorneMax());
            }

            demande.getResultats().add(resultat);
            totalFacture = totalFacture.add(analyse.getTarif());
        }

        Facture facture = new Facture();
        facture.setNumero(genererNumeroFactureUnique());
        facture.setDemandeAnalyse(demande);
        facture.setDateEmission(LocalDateTime.now());
        facture.setMontantTotal(totalFacture);
        facture.setMontantPaye(BigDecimal.ZERO);
        facture.setStatutPaiement(StatutPaiement.EN_ATTENTE);
        demande.setFacture(facture);

        DemandeAnalyse saved = demandeAnalyseRepository.save(demande);
        journalActionService.enregistrer(auteur, "CREATION_DEMANDE", "DemandeAnalyse", saved.getId(),
                "Création de la demande " + saved.getReference() + " pour " + patient.getCodePatient()
                        + " (" + analyses.size() + " analyse(s), total " + totalFacture + " FCFA)");
        return saved;
    }

    /**
     * R3 : Le compte rendu n'est remis que si tous les résultats sont validés.
     */
    @Transactional
    public DemandeAnalyse marquerCommeRemis(Long demandeId, String auteur) {
        DemandeAnalyse demande = trouverParIdAvecDetails(demandeId);
        if (demande.getStatut() == StatutDemande.REMIS) {
            throw new BusinessRuleException("Le compte rendu de la demande " + demande.getReference() + " a déjà été remis.");
        }
        if (!demande.isTousResultatsValides()) {
            throw new BusinessRuleException("Règle R3 : le compte rendu ne peut être remis que si tous les résultats sont validés par un biologiste.");
        }
        demande.setStatut(StatutDemande.REMIS);
        demande.setDateRemise(LocalDateTime.now());
        DemandeAnalyse saved = demandeAnalyseRepository.save(demande);

        journalActionService.enregistrer(auteur, "REMISE_COMPTE_RENDU", "DemandeAnalyse", saved.getId(),
                "Remise officielle du compte rendu " + saved.getReference());
        return saved;
    }

    @Transactional
    public void supprimerDemande(Long demandeId, String auteur) {
        DemandeAnalyse demande = trouverParIdAvecDetails(demandeId);
        if (demande.getStatut() == StatutDemande.REMIS) {
            throw new BusinessRuleException("Impossible de supprimer une demande dont le compte rendu a déjà été remis.");
        }
        boolean contientValide = demande.getResultats().stream().anyMatch(Resultat::isValide);
        if (contientValide) {
            throw new BusinessRuleException("Impossible de supprimer une demande contenant déjà des résultats validés.");
        }
        String ref = demande.getReference();
        demandeAnalyseRepository.delete(demande);
        journalActionService.enregistrer(auteur, "SUPPRESSION_DEMANDE", "DemandeAnalyse", demandeId,
                "Suppression de la demande " + ref);
    }

    private String genererReferenceUnique() {
        int annee = LocalDate.now().getYear();
        long compteur = demandeAnalyseRepository.count() + 1;
        String ref;
        do {
            ref = String.format("DEM-%d-%04d", annee, compteur);
            compteur++;
        } while (demandeAnalyseRepository.findByReference(ref).isPresent());
        return ref;
    }

    private String genererNumeroFactureUnique() {
        int annee = LocalDate.now().getYear();
        long compteur = factureRepository.count() + 1;
        String num;
        do {
            num = String.format("FAC-%d-%04d", annee, compteur);
            compteur++;
        } while (factureRepository.findByNumero(num).isPresent());
        return num;
    }
}
