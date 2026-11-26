package com.inptic.labomedical.integration;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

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
}
