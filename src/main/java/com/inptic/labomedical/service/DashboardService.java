package com.inptic.labomedical.service;

import com.inptic.labomedical.dto.DashboardStatsDto;
import com.inptic.labomedical.entity.enums.StatutDemande;
import com.inptic.labomedical.entity.enums.StatutPaiement;
import com.inptic.labomedical.repository.AnalyseRepository;
import com.inptic.labomedical.repository.DemandeAnalyseRepository;
import com.inptic.labomedical.repository.FactureRepository;
import com.inptic.labomedical.repository.PatientRepository;
import com.inptic.labomedical.repository.ResultatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final PatientRepository patientRepository;
    private final AnalyseRepository analyseRepository;
    private final DemandeAnalyseRepository demandeAnalyseRepository;
    private final ResultatRepository resultatRepository;
    private final FactureRepository factureRepository;

    public DashboardService(PatientRepository patientRepository,
                            AnalyseRepository analyseRepository,
                            DemandeAnalyseRepository demandeAnalyseRepository,
                            ResultatRepository resultatRepository,
                            FactureRepository factureRepository) {
        this.patientRepository = patientRepository;
        this.analyseRepository = analyseRepository;
        this.demandeAnalyseRepository = demandeAnalyseRepository;
        this.resultatRepository = resultatRepository;
        this.factureRepository = factureRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStatsDto calculerStatistiques() {
        DashboardStatsDto stats = new DashboardStatsDto();
        stats.setTotalPatients(patientRepository.count());
        stats.setTotalAnalysesCatalogue(analyseRepository.count());
        stats.setTotalDemandes(demandeAnalyseRepository.count());
        stats.setDemandesRecues(demandeAnalyseRepository.countByStatut(StatutDemande.RECU));
        stats.setDemandesEnCours(demandeAnalyseRepository.countByStatut(StatutDemande.EN_COURS));
        stats.setDemandesValidees(demandeAnalyseRepository.countByStatut(StatutDemande.VALIDE));
        stats.setDemandesRemises(demandeAnalyseRepository.countByStatut(StatutDemande.REMIS));
        stats.setResultatsEnAttenteValidation(resultatRepository.countByValideFalse());
        stats.setResultatsAnormaux(resultatRepository.countByAnormalTrue());
        stats.setChiffreAffairesFacture(factureRepository.sumMontantTotal());
        stats.setChiffreAffairesEncaisse(factureRepository.sumMontantPaye());
        stats.setFacturesImpayees(factureRepository.countByStatutPaiementNot(StatutPaiement.PAYEE));
        stats.setDernieresDemandes(demandeAnalyseRepository.findTop5ByOrderByDateDemandeDesc());
        return stats;
    }
}
