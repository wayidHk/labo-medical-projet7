package com.inptic.labomedical.integration;

import static org.assertj.core.api.Assertions.assertThat;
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
}
