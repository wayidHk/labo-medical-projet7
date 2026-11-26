package com.inptic.labomedical.service;

import com.inptic.labomedical.dto.AnalyseFormDto;
import com.inptic.labomedical.dto.ValeurReferenceFormDto;
import com.inptic.labomedical.entity.Analyse;
import com.inptic.labomedical.entity.Patient;
import com.inptic.labomedical.entity.ValeurReference;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.exception.ResourceNotFoundException;
import com.inptic.labomedical.repository.AnalyseRepository;
import com.inptic.labomedical.repository.ResultatRepository;
import com.inptic.labomedical.repository.ValeurReferenceRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalyseService {

    private final AnalyseRepository analyseRepository;
    private final ValeurReferenceRepository valeurReferenceRepository;
    private final ResultatRepository resultatRepository;
    private final JournalActionService journalActionService;

    public AnalyseService(AnalyseRepository analyseRepository,
                          ValeurReferenceRepository valeurReferenceRepository,
                          ResultatRepository resultatRepository,
                          JournalActionService journalActionService) {
        this.analyseRepository = analyseRepository;
        this.valeurReferenceRepository = valeurReferenceRepository;
        this.resultatRepository = resultatRepository;
        this.journalActionService = journalActionService;
    }

    @Transactional(readOnly = true)
    public Page<Analyse> rechercher(String q, String categorie, Pageable pageable) {
        return analyseRepository.search(q, categorie, pageable);
    }

    @Transactional(readOnly = true)
    public List<Analyse> listerActives() {
        return analyseRepository.findByActifTrueOrderByCategorieAscLibelleAsc();
    }

    @Transactional(readOnly = true)
    public List<String> listerCategories() {
        return analyseRepository.findAllCategories();
    }

    @Transactional(readOnly = true)
    public Analyse trouverParId(Long id) {
        return analyseRepository.findByIdWithValeursReference(id)
                .orElseThrow(() -> new ResourceNotFoundException("Analyse introuvable avec l'identifiant " + id));
    }

    @Transactional
    public Analyse creer(AnalyseFormDto dto, String auteur) {
        String codeNormalise = dto.getCode().trim().toUpperCase();
        if (analyseRepository.existsByCode(codeNormalise)) {
            throw new BusinessRuleException("Une analyse avec le code '" + codeNormalise + "' existe déjà.");
        }
        Analyse analyse = new Analyse();
        appliquerDonnees(analyse, dto, codeNormalise);
        Analyse saved = analyseRepository.save(analyse);
        journalActionService.enregistrer(auteur, "CREATION_ANALYSE", "Analyse", saved.getId(),
                "Ajout de l'analyse " + saved.getCode() + " - " + saved.getLibelle());
        return saved;
    }

    @Transactional
    public Analyse modifier(Long id, AnalyseFormDto dto, String auteur) {
        Analyse analyse = trouverParId(id);
        String codeNormalise = dto.getCode().trim().toUpperCase();
        if (!analyse.getCode().equalsIgnoreCase(codeNormalise) && analyseRepository.existsByCode(codeNormalise)) {
            throw new BusinessRuleException("Une autre analyse utilise déjà le code '" + codeNormalise + "'.");
        }
        appliquerDonnees(analyse, dto, codeNormalise);
        Analyse saved = analyseRepository.save(analyse);
        journalActionService.enregistrer(auteur, "MODIFICATION_ANALYSE", "Analyse", saved.getId(),
                "Modification de l'analyse " + saved.getCode());
        return saved;
    }

    @Transactional
    public void supprimer(Long id, String auteur) {
        Analyse analyse = trouverParId(id);
        if (resultatRepository.existsByAnalyseId(id)) {
            throw new BusinessRuleException("Impossible de supprimer l'analyse " + analyse.getCode()
                    + " car elle est utilisée dans des demandes existantes. Désactivez-la plutôt.");
        }
        analyseRepository.delete(analyse);
        journalActionService.enregistrer(auteur, "SUPPRESSION_ANALYSE", "Analyse", id,
                "Suppression de l'analyse " + analyse.getCode());
    }

    @Transactional
    public ValeurReference ajouterValeurReference(Long analyseId, ValeurReferenceFormDto dto, String auteur) {
        if (dto.getBorneMin().compareTo(dto.getBorneMax()) > 0) {
            throw new BusinessRuleException("La borne minimale doit être inférieure ou égale à la borne maximale.");
        }
        if (dto.getAgeMin() > dto.getAgeMax()) {
            throw new BusinessRuleException("L'âge minimum doit être inférieur ou égal à l'âge maximum.");
        }
        Analyse analyse = trouverParId(analyseId);
        ValeurReference vr = new ValeurReference();
        vr.setAnalyse(analyse);
        vr.setParametre(dto.getParametre().trim());
        vr.setUnite(dto.getUnite().trim());
        vr.setSexeApplicable(dto.getSexeApplicable().trim().toUpperCase());
        vr.setAgeMin(dto.getAgeMin());
        vr.setAgeMax(dto.getAgeMax());
        vr.setBorneMin(dto.getBorneMin());
        vr.setBorneMax(dto.getBorneMax());
        vr.setCommentaire(dto.getCommentaire() != null && !dto.getCommentaire().isBlank() ? dto.getCommentaire().trim() : null);

        ValeurReference saved = valeurReferenceRepository.save(vr);
        journalActionService.enregistrer(auteur, "AJOUT_VALEUR_REFERENCE", "ValeurReference", saved.getId(),
                "Ajout d'une plage de référence pour " + analyse.getCode() + " (" + saved.getSexeApplicable() + ")");
        return saved;
    }

    @Transactional
    public void supprimerValeurReference(Long analyseId, Long valeurRefId, String auteur) {
        ValeurReference vr = valeurReferenceRepository.findById(valeurRefId)
                .orElseThrow(() -> new ResourceNotFoundException("Valeur de référence introuvable."));
        if (!vr.getAnalyse().getId().equals(analyseId)) {
            throw new BusinessRuleException("Cette valeur de référence n'appartient pas à l'analyse sélectionnée.");
        }
        valeurReferenceRepository.delete(vr);
        journalActionService.enregistrer(auteur, "SUPPRESSION_VALEUR_REFERENCE", "ValeurReference", valeurRefId,
                "Suppression d'une valeur de référence de l'analyse #" + analyseId);
    }

    /**
     * Sélectionne la valeur de référence la plus spécifique pour le sexe et l'âge du patient.
     */
    @Transactional(readOnly = true)
    public Optional<ValeurReference> choisirValeurReferencePourPatient(Analyse analyse, Patient patient) {
        List<ValeurReference> refs = valeurReferenceRepository.findByAnalyseIdOrderByParametreAsc(analyse.getId());
        if (refs.isEmpty()) {
            return Optional.empty();
        }
        String sexePatient = patient.getSexe() != null ? patient.getSexe().name() : "TOUS";
        int age = patient.getAge();

        return refs.stream()
                .filter(r -> sexePatient.equalsIgnoreCase(r.getSexeApplicable())
                        && age >= r.getAgeMin() && age <= r.getAgeMax())
                .findFirst()
                .or(() -> refs.stream()
                        .filter(r -> "TOUS".equalsIgnoreCase(r.getSexeApplicable())
                                && age >= r.getAgeMin() && age <= r.getAgeMax())
                        .findFirst())
                .or(() -> Optional.of(refs.get(0)));
    }

    private void appliquerDonnees(Analyse analyse, AnalyseFormDto dto, String codeNormalise) {
        analyse.setCode(codeNormalise);
        analyse.setLibelle(dto.getLibelle().trim());
        analyse.setCategorie(dto.getCategorie().trim());
        analyse.setTarif(dto.getTarif());
        analyse.setDelaiHeures(dto.getDelaiHeures());
        analyse.setDescription(dto.getDescription() != null && !dto.getDescription().isBlank() ? dto.getDescription().trim() : null);
        analyse.setActif(dto.isActif());
    }
}
