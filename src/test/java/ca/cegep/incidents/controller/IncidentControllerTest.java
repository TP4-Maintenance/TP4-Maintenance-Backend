package ca.cegep.incidents.controller;

import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.service.IncidentService;
import ca.cegep.incidents.common.Statut;
import ca.cegep.incidents.exception.GestionnaireErreurs;
import ca.cegep.incidents.common.Priorite;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ca.cegep.incidents.model.Commentaire;
import java.time.Instant;
import java.util.List;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@ExtendWith(MockitoExtension.class)
class IncidentControllerTest {

        @Mock
        private IncidentService service;
        private MockMvc mockMvc;

        @BeforeEach
        void preparerControleur() {
                IncidentController controller = new IncidentController(service);
                mockMvc = MockMvcBuilders.standaloneSetup(controller)
                                .setControllerAdvice(new GestionnaireErreurs())
                                .build();
        }

        @Test
        void historique_incidentExistant_retourneLaTransition() throws Exception {
                // Arrange : préparer l'incident retourné
                Incident incident = new Incident(
                                1L, "Écran en panne", Priorite.HAUTE, Statut.OUVERT, 3L,
                                LocalDateTime.of(2026, 12, 2, 10, 0), null);
                incident.setStatut(Statut.ASSIGNE);

                given(service.trouver(1L)).willReturn(incident);

                // Act : appeler la route.
                // Assert : vérifier le http & json
                mockMvc.perform(get("/api/incidents/1/historique"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(1)))
                                .andExpect(jsonPath("$[0].ancienStatut").value(Statut.OUVERT.name()))
                                .andExpect(jsonPath("$[0].nouveauStatut").value(Statut.ASSIGNE.name()))
                                .andExpect(jsonPath("$[0].horodatage").exists());
                // verify: si donne le meme chiffre
                verify(service).trouver(1L);
        }

        @Test
        void ajouterCommentaire_retourne201() throws Exception {
                // Arrange : préparer le commentaire
                String json = "{\"texte\": \"Test commentaire\",\"auteur\": \"Etudiant\"}";
                // Act : envoyer la requête POST
                mockMvc.perform(post("/api/incidents/1/commentaires")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                // Assert : vérifier le code HTTP
                                .andExpect(status().isCreated());
                // Assert : vérifier l'appel au service
                verify(service).ajouterCommentaire(1L, "Test commentaire", "Etudiant");
        }

        @Test
        void listerCommentaires_retourneLesCommentaires() throws Exception {
                // Arrange : préparer un commentaire
                Commentaire commentaire = new Commentaire(
                                "Test commentaire", Instant.now(), "Etudiant");
                given(service.listerCommentaires(1L)).willReturn(List.of(commentaire));
                // Act et Assert : appeler la route et vérifier le résultat
                mockMvc.perform(get("/api/incidents/1/commentaires"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(1)))
                                .andExpect(jsonPath("$[0].texte").value("Test commentaire"))
                                .andExpect(jsonPath("$[0].auteur").value("Etudiant"));
                verify(service).listerCommentaires(1L);
        }

        @Test
        void exporterCsv_retourneLeFichier() throws Exception {
                // Arrange : préparer le contenu CSV
                String csv = "\uFEFFid;description;priorite;statut\n";
                given(service.exporterCsv()).willReturn(csv);

                // Act et Assert : vérifier si la route http retourne le bon file, header et
                // content type
                mockMvc.perform(get("/api/incidents/export"))
                                .andExpect(status().isOk())
                                .andExpect(header().string("Content-Disposition",
                                                "attachment; filename=incidents.csv"))
                                .andExpect(content().string(csv));
                // verify que le service a été appelé
                verify(service).exporterCsv();
        }

        @Test
        void delaiCible_incidentPrioriteHaute_retourneLeDelaiCalcule() throws Exception {
                // Arrange : préparer l'incident et le délai calculé par le service
                Incident incident = new Incident(
                                1L, "Écran en panne", Priorite.HAUTE, Statut.OUVERT, 3L,
                                LocalDateTime.of(2026, 12, 2, 10, 0), null);
                given(service.trouver(1L)).willReturn(incident);
                given(service.calculerDelaiCibleHeures(Priorite.HAUTE, 3)).willReturn(4);

                // Act et Assert : appeler la route avec le paramètre et vérifier le json
                mockMvc.perform(get("/api/incidents/1/delai-cible").param("heuresEcoulees", "3"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.delaiCibleHeures").value(4));
                // verify : la priorité de l'incident et les heures sont transmises au service
                verify(service).trouver(1L);
                verify(service).calculerDelaiCibleHeures(Priorite.HAUTE, 3);
        }

        @Test
        void assignerTechnicien_technicienValide_retourneIncidentAssigne() throws Exception {
                // Arrange : préparer l'incident retourné après l'assignation
                Incident incident = new Incident(
                                1L, "Écran en panne", Priorite.HAUTE, Statut.ASSIGNE, 3L,
                                LocalDateTime.of(2026, 12, 2, 10, 0), "Alice");
                given(service.assignerTechnicien(1L, "alice")).willReturn(incident);

                // Act et Assert : envoyer le technicien dans le corps json
                mockMvc.perform(patch("/api/incidents/1/assigner")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"technicien\": \"alice\"}"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.technicienAssigne").value("Alice"))
                                .andExpect(jsonPath("$.statut").value("ASSIGNE"));
                // verify : le nom reçu est transmis tel quel au service
                verify(service).assignerTechnicien(1L, "alice");
        }

        @Test
        void changerStatut_statutEnMinuscules_estConvertiEnEnum() throws Exception {
                // Arrange : préparer l'incident retourné après le changement
                Incident incident = new Incident(
                                1L, "Écran en panne", Priorite.HAUTE, Statut.EN_COURS, 3L,
                                LocalDateTime.of(2026, 12, 2, 10, 0), "Alice");
                given(service.changerStatut(1L, Statut.EN_COURS)).willReturn(incident);

                // Act et Assert : le contrôleur doit convertir "en_cours" en Statut.EN_COURS
                mockMvc.perform(patch("/api/incidents/1/statut")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"statut\": \"en_cours\"}"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.statut").value("EN_COURS"));
                // verify : le service reçoit bien l'enum
                verify(service).changerStatut(1L, Statut.EN_COURS);
        }

        @Test
        void filtrerIncidents_prioriteHaute_retourne200() throws Exception {

                // Arrange : préparer un incident
                Incident incident = new Incident(
                                1L, "Écran noir", Priorite.HAUTE, Statut.OUVERT,
                                3L, LocalDateTime.now(), null);

                given(service.filtrerIncidents(
                                Priorite.HAUTE, null, null, null, null))
                                .willReturn(List.of(incident));

                // Act et Assert : vérifier la route et le résultat
                mockMvc.perform(get("/api/incidents")
                                .param("priorite", "HAUTE"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(1)))
                                .andExpect(jsonPath("$[0].priorite").value("HAUTE"));

                // Vérifier que le service a été appelé
                verify(service).filtrerIncidents(
                                Priorite.HAUTE, null, null, null, null);
        }

        // Bogue 1 & 6 - côté HTTP 409 incident ferme & 400 statut absent

        @Test
        void changerStatut_sansStatut_retourne400() throws Exception {
                mockMvc.perform(patch("/api/incidents/1/statut").contentType(MediaType.APPLICATION_JSON)
                                .content("{}"))
                                .andExpect(status().isBadRequest());
                verify(service, never()).changerStatut(any(), any());
        }

        @Test
        void changerStatut_statutInvalide_retourne400() throws Exception {
                mockMvc.perform(patch("/api/incidents/1/statut").contentType(MediaType.APPLICATION_JSON)
                                .content("{\"statut\":\"INCONNU\"}"))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void changerStatut_incidentFerme_retourne409() throws Exception {
                given(service.changerStatut(1L, Statut.OUVERT))
                                .willThrow(new IllegalStateException("Un incident fermé ne peut plus être modifié"));

                mockMvc.perform(patch("/api/incidents/1/statut").contentType(MediaType.APPLICATION_JSON)
                                .content("{\"statut\":\"OUVERT\"}"))
                                .andExpect(status().isConflict());
        }

        @Test
        void changerStatut_statutBlanc_retourne400() throws Exception {
                mockMvc.perform(patch("/api/incidents/1/statut")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"statut\":\"   \"}"))
                                .andExpect(status().isBadRequest());
                verify(service, never()).changerStatut(any(), any());
        }

        @Test
        void assignerTechnicien_incidentFerme_retourne409() throws Exception {
                given(service.assignerTechnicien(1L, "bob"))
                                .willThrow(new IllegalStateException("Un incident fermé ne peut plus être modifié"));

                mockMvc.perform(patch("/api/incidents/1/assigner").contentType(MediaType.APPLICATION_JSON)
                                .content("{\"technicien\":\"bob\"}"))
                                .andExpect(status().isConflict());
        }
}