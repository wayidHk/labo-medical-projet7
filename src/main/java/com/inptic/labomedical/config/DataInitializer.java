package com.inptic.labomedical.config;

import com.inptic.labomedical.entity.Analyse;
import com.inptic.labomedical.entity.DemandeAnalyse;
import com.inptic.labomedical.entity.Facture;
import com.inptic.labomedical.entity.JournalAction;
import com.inptic.labomedical.entity.Patient;
import com.inptic.labomedical.entity.Resultat;
import com.inptic.labomedical.entity.Utilisateur;
import com.inptic.labomedical.entity.ValeurReference;
import com.inptic.labomedical.entity.enums.ModePaiement;
import com.inptic.labomedical.entity.enums.NiveauAlerte;
import com.inptic.labomedical.entity.enums.Role;
import com.inptic.labomedical.entity.enums.Sexe;
import com.inptic.labomedical.entity.enums.StatutDemande;
import com.inptic.labomedical.entity.enums.StatutPaiement;
import com.inptic.labomedical.repository.AnalyseRepository;
import com.inptic.labomedical.repository.DemandeAnalyseRepository;
import com.inptic.labomedical.repository.JournalActionRepository;
import com.inptic.labomedical.repository.PatientRepository;
import com.inptic.labomedical.repository.UtilisateurRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Initialise les données de démonstration lorsque le profil "demo" est activé.
 * Utilise un hash BCrypt pré-calculé pour ne stocker aucun mot de passe en clair.
 */
@Component
@Profile("demo")
@ConditionalOnProperty(name = "app.demo.seed", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private static final String DEMO_BCRYPT_HASH = "$2a$10$Mj9aCpn.Cis0.F0gsQ4WRuyGbt4ETvcpaePmfMcILIiO4W6FVaP2e";

    private final UtilisateurRepository utilisateurRepository;
    private final PatientRepository patientRepository;
    private final AnalyseRepository analyseRepository;
    private final DemandeAnalyseRepository demandeAnalyseRepository;
    private final JournalActionRepository journalActionRepository;

    public DataInitializer(UtilisateurRepository utilisateurRepository,
                           PatientRepository patientRepository,
                           AnalyseRepository analyseRepository,
                           DemandeAnalyseRepository demandeAnalyseRepository,
                           JournalActionRepository journalActionRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.patientRepository = patientRepository;
        this.analyseRepository = analyseRepository;
        this.demandeAnalyseRepository = demandeAnalyseRepository;
        this.journalActionRepository = journalActionRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (utilisateurRepository.count() > 0) {
            return;
        }

        Utilisateur admin = utilisateurRepository.save(new Utilisateur("admin", DEMO_BCRYPT_HASH, "Dr. NGUEMA Patrick", "admin@lame-gabon.ga", Role.ADMIN));
        Utilisateur accueil = utilisateurRepository.save(new Utilisateur("accueil", DEMO_BCRYPT_HASH, "MOUSSAVOU Nadège", "accueil@lame-gabon.ga", Role.ACCUEIL));
        Utilisateur technicien = utilisateurRepository.save(new Utilisateur("technicien", DEMO_BCRYPT_HASH, "BOUANGA Franck", "technicien@lame-gabon.ga", Role.TECHNICIEN));
        Utilisateur biologiste = utilisateurRepository.save(new Utilisateur("biologiste", DEMO_BCRYPT_HASH, "Dr. ONDO Mireille", "biologiste@lame-gabon.ga", Role.BIOLOGISTE));
        Utilisateur uPat1 = utilisateurRepository.save(new Utilisateur("patient1", DEMO_BCRYPT_HASH, "OBAME Jean-Luc", "jeanluc.obame@mail.ga", Role.PATIENT));
        Utilisateur uPat2 = utilisateurRepository.save(new Utilisateur("patient2", DEMO_BCRYPT_HASH, "NDONG Sylvie", "sylvie.ndong@mail.ga", Role.PATIENT));

        Patient p1 = creerPatient("PAT-2026-0001", "OBAME", "Jean-Luc", LocalDate.of(1985, 4, 12), Sexe.M, "+241 07 45 12 30", "jeanluc.obame@mail.ga", "Quartier Louis, Libreville", uPat1);
        Patient p2 = creerPatient("PAT-2026-0002", "NDONG", "Sylvie", LocalDate.of(1992, 9, 23), Sexe.F, "+241 06 88 21 04", "sylvie.ndong@mail.ga", "Nzeng-Ayong, Libreville", uPat2);
        Patient p3 = creerPatient("PAT-2026-0003", "KOUMBA", "Marc-Aurèle", LocalDate.of(1978, 1, 18), Sexe.M, "+241 07 11 90 45", "marcaurele.koumba@mail.ga", "Akanda, Libreville", null);
        Patient p4 = creerPatient("PAT-2026-0004", "ELLA", "Clarisse", LocalDate.of(1998, 6, 5), Sexe.F, "+241 06 32 77 19", "clarisse.ella@mail.ga", "Owendo, Libreville", null);
        Patient p5 = creerPatient("PAT-2026-0005", "MBADINGA", "Thierry", LocalDate.of(1969, 11, 30), Sexe.M, "+241 07 65 44 82", null, "Glass, Libreville", null);
        Patient p6 = creerPatient("PAT-2026-0006", "MINTSA", "Chantal", LocalDate.of(2001, 2, 14), Sexe.F, "+241 06 54 10 98", "chantal.mintsa@mail.ga", "Lalala, Libreville", null);

        Analyse gly = creerAnalyse("GLY", "Glycémie à jeun", "Biochimie", "3500", 6, "Dosage du glucose sanguin à jeun");
        ajouterRef(gly, "Glucose sérique", "g/L", "TOUS", 0, 120, "0.70", "1.10", "Valeurs adultes à jeun");

        Analyse hb = creerAnalyse("HB", "Hémoglobine", "Hématologie", "4000", 6, "Dosage de l'hémoglobine totale");
        ajouterRef(hb, "Hémoglobine", "g/dL", "M", 15, 120, "13.0", "17.5", "Homme adulte");
        ajouterRef(hb, "Hémoglobine", "g/dL", "F", 15, 120, "12.0", "16.0", "Femme adulte");
        ajouterRef(hb, "Hémoglobine", "g/dL", "TOUS", 0, 14, "11.0", "14.5", "Enfant");

        Analyse creat = creerAnalyse("CREAT", "Créatininémie", "Biochimie", "4500", 12, "Exploration de la fonction rénale");
        ajouterRef(creat, "Créatinine", "mg/L", "M", 0, 120, "7.0", "13.0", "Homme");
        ajouterRef(creat, "Créatinine", "mg/L", "F", 0, 120, "6.0", "11.0", "Femme");

        Analyse crp = creerAnalyse("CRP", "Protéine C-Réactive (CRP)", "Immunologie", "6000", 12, "Marqueur de l'inflammation");
        ajouterRef(crp, "CRP", "mg/L", "TOUS", 0, 120, "0.0", "5.0", "Seuil normal inférieur à 5 mg/L");

        Analyse chol = creerAnalyse("CHOL", "Cholestérol total", "Biochimie", "4500", 12, "Bilan lipidique de base");
        ajouterRef(chol, "Cholestérol total", "g/L", "TOUS", 0, 120, "1.20", "2.00", "Seuil souhaitable");

        Analyse alat = creerAnalyse("ALAT", "Transaminases ALAT (TGP)", "Biochimie", "5000", 12, "Bilan hépatique");
        ajouterRef(alat, "ALAT", "UI/L", "TOUS", 0, 120, "5", "40", "Enzymologie hépatique");

        Analyse uree = creerAnalyse("UREE", "Urée sanguine", "Biochimie", "3500", 12, "Bilan rénal");
        ajouterRef(uree, "Urée", "g/L", "TOUS", 0, 120, "0.15", "0.45", "Valeurs usuelles");

        Analyse acur = creerAnalyse("ACUR", "Acide urique", "Biochimie", "4000", 12, "Bilan métabolique");
        ajouterRef(acur, "Uricémie", "mg/L", "TOUS", 0, 120, "35", "70", "Valeurs usuelles");

        Analyse plq = creerAnalyse("PLQ", "Numération des plaquettes", "Hématologie", "4000", 6, "Contrôle de l'hémostase primaire");
        ajouterRef(plq, "Plaquettes", "G/L", "TOUS", 0, 120, "150", "400", "Numération plaquettaire");

        Analyse gb = creerAnalyse("GB", "Leucocytes (Globules blancs)", "Hématologie", "4000", 6, "Exploration infectieuse et immunitaire");
        ajouterRef(gb, "Leucocytes", "G/L", "TOUS", 0, 120, "4.0", "10.0", "Numération leucocytaire");

        analyseRepository.save(gly);
        analyseRepository.save(hb);
        analyseRepository.save(creat);
        analyseRepository.save(crp);
        analyseRepository.save(chol);
        analyseRepository.save(alat);
        analyseRepository.save(uree);
        analyseRepository.save(acur);
        analyseRepository.save(plq);
        analyseRepository.save(gb);

        // Demande 1 : REMIS (patient1) avec une valeur anormale (Glycémie élevée)
        DemandeAnalyse d1 = creerDemande("DEM-2026-0001", p1, "Dr. MBOUMBA Alain", StatutDemande.REMIS,
                LocalDateTime.now().minusDays(4), LocalDateTime.now().minusDays(3), LocalDateTime.now().minusDays(3), accueil.getUsername());
        ajouterResultat(d1, gly, gly.getValeursReference().get(0), "1.68", null, "0.70", "1.10", "g/L", true, NiveauAlerte.ELEVE, true,
                "Contrôle effectué en double.", "Hyperglycémie à jeun à confirmer par un dosage d'HbA1c.", technicien.getUsername(), biologiste.getUsername());
        ajouterResultat(d1, creat, creat.getValeursReference().get(0), "10.2", null, "7.0", "13.0", "mg/L", false, NiveauAlerte.NORMAL, true,
                null, "Fonction rénale satisfaisante.", technicien.getUsername(), biologiste.getUsername());
        d1.setFacture(creerFacture("FAC-2026-0001", d1, "8000", "8000", StatutPaiement.PAYEE, ModePaiement.AIRTEL_MONEY));
        demandeAnalyseRepository.save(d1);

        // Demande 2 : VALIDE (patient2) prête à être remise (Hémoglobine basse + CRP élevée)
        DemandeAnalyse d2 = creerDemande("DEM-2026-0002", p2, "Dr. NZE Clarisse", StatutDemande.VALIDE,
                LocalDateTime.now().minusDays(2), LocalDateTime.now().minusDays(1), null, accueil.getUsername());
        ajouterResultat(d2, hb, hb.getValeursReference().get(1), "9.8", null, "12.0", "16.0", "g/dL", true, NiveauAlerte.BAS, true,
                "Prélèvement conforme.", "Anémie modérée à explorer.", technicien.getUsername(), biologiste.getUsername());
        ajouterResultat(d2, crp, crp.getValeursReference().get(0), "24.5", null, "0.0", "5.0", "mg/L", true, NiveauAlerte.ELEVE, true,
                null, "Syndrome inflammatoire biologique.", technicien.getUsername(), biologiste.getUsername());
        d2.setFacture(creerFacture("FAC-2026-0002", d2, "10000", "10000", StatutPaiement.PAYEE, ModePaiement.ESPECES));
        demandeAnalyseRepository.save(d2);

        // Demande 3 : EN_COURS (patient1) - 1 résultat validé, 1 résultat saisi en attente de validation biologiste
        DemandeAnalyse d3 = creerDemande("DEM-2026-0003", p1, "Dr. MBOUMBA Alain", StatutDemande.EN_COURS,
                LocalDateTime.now().minusDays(1), null, null, accueil.getUsername());
        ajouterResultat(d3, chol, chol.getValeursReference().get(0), "1.85", null, "1.20", "2.00", "g/L", false, NiveauAlerte.NORMAL, true,
                null, "Bilan lipidique normal.", technicien.getUsername(), biologiste.getUsername());
        ajouterResultat(d3, alat, alat.getValeursReference().get(0), "58", null, "5", "40", "UI/L", true, NiveauAlerte.ELEVE, false,
                "Valeur supérieure à la normale, à valider.", null, technicien.getUsername(), null);
        d3.setFacture(creerFacture("FAC-2026-0003", d3, "9500", "5000", StatutPaiement.PARTIELLE, ModePaiement.MOOV_MONEY));
        demandeAnalyseRepository.save(d3);

        // Demande 4 : EN_COURS (p3) - saisie partielle
        DemandeAnalyse d4 = creerDemande("DEM-2026-0004", p3, "Dr. ASSOUMOU Paul", StatutDemande.EN_COURS,
                LocalDateTime.now().minusHours(12), null, null, accueil.getUsername());
        ajouterResultat(d4, uree, uree.getValeursReference().get(0), "0.32", null, "0.15", "0.45", "g/L", false, NiveauAlerte.NORMAL, false,
                "Analyse terminée.", null, technicien.getUsername(), null);
        ajouterResultat(d4, acur, acur.getValeursReference().get(0), null, null, "35", "70", "mg/L", false, NiveauAlerte.NORMAL, false,
                null, null, null, null);
        d4.setFacture(creerFacture("FAC-2026-0004", d4, "7500", "0", StatutPaiement.EN_ATTENTE, null));
        demandeAnalyseRepository.save(d4);

        // Demande 5 : RECU (p4) - aucune saisie encore
        DemandeAnalyse d5 = creerDemande("DEM-2026-0005", p4, "Dr. NZE Clarisse", StatutDemande.RECU,
                LocalDateTime.now().minusHours(2), null, null, accueil.getUsername());
        ajouterResultat(d5, plq, plq.getValeursReference().get(0), null, null, "150", "400", "G/L", false, NiveauAlerte.NORMAL, false,
                null, null, null, null);
        ajouterResultat(d5, gb, gb.getValeursReference().get(0), null, null, "4.0", "10.0", "G/L", false, NiveauAlerte.NORMAL, false,
                null, null, null, null);
        d5.setFacture(creerFacture("FAC-2026-0005", d5, "8000", "8000", StatutPaiement.PAYEE, ModePaiement.ASSURANCE_CNAMGS));
        demandeAnalyseRepository.save(d5);

        journalActionRepository.save(new JournalAction(admin.getUsername(), "INITIALISATION_DEMO", "Systeme", null,
                "Chargement initial du jeu de données de démonstration LAME Libreville"));
        journalActionRepository.save(new JournalAction(biologiste.getUsername(), "VALIDATION_RESULTAT", "DemandeAnalyse", d2.getId(),
                "Validation complète de la demande DEM-2026-0002"));
        journalActionRepository.save(new JournalAction(accueil.getUsername(), "REMISE_COMPTE_RENDU", "DemandeAnalyse", d1.getId(),
                "Remise officielle du compte rendu DEM-2026-0001"));
    }

    private Patient creerPatient(String code, String nom, String prenom, LocalDate dn, Sexe sexe,
                                 String tel, String email, String adresse, Utilisateur user) {
        Patient p = new Patient();
        p.setCodePatient(code);
        p.setNom(nom);
        p.setPrenom(prenom);
        p.setDateNaissance(dn);
        p.setSexe(sexe);
        p.setTelephone(tel);
        p.setEmail(email);
        p.setAdresse(adresse);
        p.setUtilisateur(user);
        return patientRepository.save(p);
    }

    private Analyse creerAnalyse(String code, String libelle, String categorie, String tarif, int delai, String desc) {
        Analyse a = new Analyse();
        a.setCode(code);
        a.setLibelle(libelle);
        a.setCategorie(categorie);
        a.setTarif(new BigDecimal(tarif));
        a.setDelaiHeures(delai);
        a.setDescription(desc);
        a.setActif(true);
        return a;
    }

    private void ajouterRef(Analyse a, String param, String unite, String sexe, int ageMin, int ageMax,
                            String min, String max, String comm) {
        ValeurReference vr = new ValeurReference();
        vr.setAnalyse(a);
        vr.setParametre(param);
        vr.setUnite(unite);
        vr.setSexeApplicable(sexe);
        vr.setAgeMin(ageMin);
        vr.setAgeMax(ageMax);
        vr.setBorneMin(new BigDecimal(min));
        vr.setBorneMax(new BigDecimal(max));
        vr.setCommentaire(comm);
        a.getValeursReference().add(vr);
    }

    private DemandeAnalyse creerDemande(String ref, Patient p, String medecin, StatutDemande statut,
                                        LocalDateTime dateDem, LocalDateTime dateVal, LocalDateTime dateRem, String creePar) {
        DemandeAnalyse d = new DemandeAnalyse();
        d.setReference(ref);
        d.setPatient(p);
        d.setMedecinPrescripteur(medecin);
        d.setStatut(statut);
        d.setDateDemande(dateDem);
        d.setDateValidation(dateVal);
        d.setDateRemise(dateRem);
        d.setCreePar(creePar);
        return d;
    }

    private void ajouterResultat(DemandeAnalyse d, Analyse a, ValeurReference vr, String valNum, String valTxt,
                                 String min, String max, String unite, boolean anormal, NiveauAlerte alerte,
                                 boolean valide, String commTech, String interp, String saisiPar, String validePar) {
        Resultat r = new Resultat();
        r.setDemandeAnalyse(d);
        r.setAnalyse(a);
        r.setValeurReference(vr);
        r.setValeurNumerique(valNum != null ? new BigDecimal(valNum) : null);
        r.setValeurTexte(valTxt);
        r.setBorneMinSnapshot(new BigDecimal(min));
        r.setBorneMaxSnapshot(new BigDecimal(max));
        r.setUnite(unite);
        r.setAnormal(anormal);
        r.setNiveauAlerte(alerte);
        r.setValide(valide);
        r.setCommentaireTechnique(commTech);
        r.setInterpretationBiologiste(interp);
        r.setSaisiPar(saisiPar);
        r.setDateSaisie(saisiPar != null ? LocalDateTime.now().minusDays(1) : null);
        r.setValidePar(validePar);
        r.setDateValidation(validePar != null ? LocalDateTime.now().minusDays(1) : null);
        d.getResultats().add(r);
    }

    private Facture creerFacture(String num, DemandeAnalyse d, String total, String paye,
                                 StatutPaiement statut, ModePaiement mode) {
        Facture f = new Facture();
        f.setNumero(num);
        f.setDemandeAnalyse(d);
        f.setDateEmission(d.getDateDemande());
        f.setMontantTotal(new BigDecimal(total));
        f.setMontantPaye(new BigDecimal(paye));
        f.setStatutPaiement(statut);
        f.setModePaiement(mode);
        f.setDatePaiement(mode != null ? d.getDateDemande() : null);
        return f;
    }
}
