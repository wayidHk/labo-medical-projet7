package com.inptic.labomedical.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Vérifie le rendu sans session JPA ouverte (spring.jpa.open-in-view=false) de tous les écrans principaux.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class WebPagesRenderingIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void tousLesEcransAdminEtPersonnel_sAffichentSansErreur500() throws Exception {
        String[] urls = {
                "/dashboard",
                "/patients",
                "/patients/1",
                "/patients/nouveau",
                "/analyses",
                "/analyses/1",
                "/analyses/nouveau",
                "/demandes",
                "/demandes/1",
                "/demandes/1/compte-rendu",
                "/demandes/nouveau",
                "/resultats/technicien",
                "/resultats/technicien/demande/4",
                "/resultats/biologiste",
                "/resultats/biologiste/demande/3",
                "/factures",
                "/factures/1",
                "/factures/1/recu",
                "/factures/3/paiement",
                "/journal",
                "/utilisateurs",
                "/utilisateurs/nouveau"
        };

        for (String url : urls) {
            mockMvc.perform(get(url).with(user("admin").roles("ADMIN")))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void exportsPdfEtEspacePatient_sAffichentSansErreur500() throws Exception {
        mockMvc.perform(get("/demandes/1/compte-rendu/pdf").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));

        mockMvc.perform(get("/factures/1/pdf").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));

        mockMvc.perform(get("/espace-patient").with(user("patient1").roles("PATIENT")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/espace-patient/demandes/1").with(user("patient1").roles("PATIENT")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/espace-patient/demandes/1/pdf").with(user("patient1").roles("PATIENT")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    @Test
    void connexionTousLesProfilsDemo_avecCookieCsrfSansSessionPrealable_reussitSans405() throws Exception {
        Pattern csrfPattern = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"");
        Map<String, String> profils = Map.of(
                "admin", "/dashboard",
                "accueil", "/dashboard",
                "technicien", "/dashboard",
                "biologiste", "/dashboard",
                "patient1", "/espace-patient",
                "patient2", "/espace-patient"
        );

        for (Map.Entry<String, String> entry : profils.entrySet()) {
            MvcResult loginPage = mockMvc.perform(get("/login"))
                    .andExpect(status().isOk())
                    .andReturn();

            Cookie xsrfCookie = loginPage.getResponse().getCookie("XSRF-TOKEN");
            assertThat(xsrfCookie).as("Cookie XSRF-TOKEN doit être émis sur GET /login").isNotNull();

            Matcher matcher = csrfPattern.matcher(loginPage.getResponse().getContentAsString());
            assertThat(matcher.find()).as("Champ caché _csrf doit être présent dans le formulaire").isTrue();
            String csrfToken = matcher.group(1);

            // Simule un redémarrage de conteneur (aucune HttpSession / JSESSIONID réutilisée)
            mockMvc.perform(post("/login")
                            .cookie(xsrfCookie)
                            .param("username", entry.getKey())
                            .param("password", "Labo2026!")
                            .param("_csrf", csrfToken))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl(entry.getValue()));
        }
    }

    @Test
    void accesRapideDemo_enUnClicPourLesSixProfils_connecteEtRedirigeCorrectement() throws Exception {
        Pattern csrfPattern = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"");
        Map<String, String> profils = Map.of(
                "admin", "/dashboard",
                "accueil", "/dashboard",
                "technicien", "/dashboard",
                "biologiste", "/dashboard",
                "patient1", "/espace-patient",
                "patient2", "/espace-patient"
        );

        for (Map.Entry<String, String> entry : profils.entrySet()) {
            MvcResult loginPage = mockMvc.perform(get("/login"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("/login/demo")))
                    .andExpect(content().string(containsString("value=\"" + entry.getKey() + "\"")))
                    .andReturn();

            Cookie xsrfCookie = loginPage.getResponse().getCookie("XSRF-TOKEN");
            Matcher matcher = csrfPattern.matcher(loginPage.getResponse().getContentAsString());
            assertThat(matcher.find()).isTrue();
            String csrfToken = matcher.group(1);

            MvcResult quickLogin = mockMvc.perform(post("/login/demo")
                            .cookie(xsrfCookie)
                            .param("username", entry.getKey())
                            .param("_csrf", csrfToken))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl(entry.getValue()))
                    .andReturn();

            MockHttpSession session = (MockHttpSession) quickLogin.getRequest().getSession(false);
            assertThat(session).isNotNull();

            mockMvc.perform(get(entry.getValue()).session(session))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString(entry.getKey())));
        }

        // Un identifiant hors liste blanche démo est refusé proprement
        MvcResult loginPage = mockMvc.perform(get("/login")).andReturn();
        Cookie xsrfCookie = loginPage.getResponse().getCookie("XSRF-TOKEN");
        Matcher matcher = csrfPattern.matcher(loginPage.getResponse().getContentAsString());
        assertThat(matcher.find()).isTrue();

        mockMvc.perform(post("/login/demo")
                        .cookie(xsrfCookie)
                        .param("username", "inconnu")
                        .param("_csrf", matcher.group(1)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));
    }
}
