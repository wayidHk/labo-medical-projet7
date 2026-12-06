package com.inptic.labomedical.integration;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.inptic.labomedical.entity.Analyse;
import com.inptic.labomedical.entity.DemandeAnalyse;
import com.inptic.labomedical.entity.Patient;
import com.inptic.labomedical.entity.Resultat;
import com.inptic.labomedical.entity.Utilisateur;
import com.inptic.labomedical.entity.enums.NiveauAlerte;
import com.inptic.labomedical.entity.enums.Role;
import com.inptic.labomedical.entity.enums.Sexe;
import com.inptic.labomedical.entity.enums.StatutDemande;
import com.inptic.labomedical.repository.AnalyseRepository;
import com.inptic.labomedical.repository.DemandeAnalyseRepository;
import com.inptic.labomedical.repository.PatientRepository;
import com.inptic.labomedical.repository.UtilisateurRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LaboMedicalIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UtilisateurRepository utilisateurRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private AnalyseRepository analyseRepository;
    @Autowired
    private DemandeAnalyseRepository demandeAnalyseRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void initData() {
        String encoded = passwordEncoder.encode("TestPass123!");
        Utilisateur uPat1 = utilisateurRepository.save(
                new Utilisateur("pat_test_1", encoded, "OBAME Test", "pat1@test.ga", Role.PATIENT));

        Patient p1 = new Patient();
        p1.setCodePatient("PAT-TEST-0001");
        p1.setNom("OBAME");
        p1.setPrenom("Test");
        p1.setDateNaissance(LocalDate.of(1990, 3, 15));
        p1.setSexe(Sexe.M);
        p1.setTelephone("+241 07 00 00 01");
        p1.setUtilisateur(uPat1);
        p1 = patientRepository.save(p1);

        Patient p2 = new Patient();
        p2.setCodePatient("PAT-TEST-0002");
        p2.setNom("NDONG");
        p2.setPrenom("Autre");
        p2.setDateNaissance(LocalDate.of(1988, 7, 20));
        p2.setSexe(Sexe.F);
        p2.setTelephone("+241 06 00 00 02");
        p2 = patientRepository.save(p2);

        Analyse gly = new Analyse();
        gly.setCode("GLY-T");
        gly.setLibelle("Glycémie test");
        gly.setCategorie("Biochimie");
        gly.setTarif(new BigDecimal("3500"));
        gly.setDelaiHeures(6);
        gly = analyseRepository.save(gly);

        DemandeAnalyse d1 = new DemandeAnalyse();
        d1.setReference("DEM-TEST-0001");
        d1.setPatient(p1);
        d1.setDateDemande(LocalDateTime.now());
        d1.setStatut(StatutDemande.EN_COURS);
        d1.setCreePar("accueil");

        Resultat rValide = new Resultat();
        rValide.setDemandeAnalyse(d1);
        rValide.setAnalyse(gly);
        rValide.setValeurNumerique(new BigDecimal("1.50"));
        rValide.setUnite("g/L");
        rValide.setAnormal(true);
        rValide.setNiveauAlerte(NiveauAlerte.ELEVE);
        rValide.setValide(true);

        Resultat rNonValide = new Resultat();
        rNonValide.setDemandeAnalyse(d1);
        rNonValide.setAnalyse(gly);
        rNonValide.setValeurNumerique(new BigDecimal("0.90"));
        rNonValide.setValide(false);

        d1.getResultats().add(rValide);
        d1.getResultats().add(rNonValide);
        demandeAnalyseRepository.save(d1);

        DemandeAnalyse d2 = new DemandeAnalyse();
        d2.setReference("DEM-TEST-OTHER");
        d2.setPatient(p2);
        d2.setDateDemande(LocalDateTime.now());
        d2.setStatut(StatutDemande.VALIDE);
        d2.setCreePar("accueil");
        demandeAnalyseRepository.save(d2);
    }

    @Test
    void pageLogin_estAccessiblePubliquement() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("LAME Libreville")));
    }

    @Test
    void dashboard_sansAuthentification_redirigeVersLogin() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void controleAccesParRole_patientRefuseSurPatients_biologisteAutoriseSurDashboard() throws Exception {
        mockMvc.perform(get("/patients").with(user("pat_test_1").roles("PATIENT")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/resultats/biologiste").with(user("tech").roles("TECHNICIEN")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/dashboard").with(user("bio").roles("BIOLOGISTE")))
                .andExpect(status().isOk());
    }

    @Test
    void apiRest_sansAuth_retourne401_avecPatient_retourneUniquementResultatsValides() throws Exception {
        mockMvc.perform(get("/api/v1/resultats/mes-resultats"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/resultats/mes-resultats")
                        .with(httpBasic("pat_test_1", "TestPass123!")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].reference").value("DEM-TEST-0001"))
                .andExpect(jsonPath("$[0].resultats", hasSize(1)))
                .andExpect(jsonPath("$[0].resultats[0].valide").value(true));
    }

    @Test
    void apiRest_patientNePeutPasConsulterDemandeAutrePatient() throws Exception {
        mockMvc.perform(get("/api/v1/demandes/DEM-TEST-OTHER/resultats")
                        .with(httpBasic("pat_test_1", "TestPass123!")))
                .andExpect(status().isForbidden());
    }

    @Test
    void postLoginEtLogout_avecCsrfExpire_redirigeVersLoginSansErreur405() throws Exception {
        mockMvc.perform(post("/login")
                        .param("username", "pat_test_1")
                        .param("password", "TestPass123!")
                        .param("_csrf", "jeton-invalide"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?expired=true"));

        mockMvc.perform(post("/logout")
                        .param("_csrf", "jeton-invalide"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?expired=true"));
    }

    @Test
    void postSurRouteInterdite_retourne403EtJamais405() throws Exception {
        mockMvc.perform(post("/patients")
                        .with(user("pat_test_1").roles("PATIENT"))
                        .with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/erreur/403"));

        mockMvc.perform(post("/erreur/403")
                        .with(user("pat_test_1").roles("PATIENT"))
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void accesRapideDemo_estDesactiveHorsProfilDemo() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("/login/demo"))));

        mockMvc.perform(post("/login/demo")
                        .param("username", "admin")
                        .with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/login/demo")
                        .param("username", "admin")
                        .param("_csrf", "jeton-invalide"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?expired=true"));
    }
}
