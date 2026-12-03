package ca.cegep.incidents.controller;

import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.service.IncidentService;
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

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;


@ExtendWith(MockitoExtension.class)
class IncidentControllerTest {

    @Mock
    private IncidentService service;
    private MockMvc mockMvc;

    @BeforeEach
    void preparerControleur() {
        IncidentController controller = new IncidentController(service);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void historique_incidentExistant_retourneLaTransition() throws Exception {
        // Arrange : préparer l'incident retourné 
        Incident incident = new Incident(
                1L, "Écran en panne", "HAUTE", "OUVERT", 3L,
                LocalDateTime.of(2026, 12, 2, 10, 0), null);
        incident.setStatut("ASSIGNE");

        given(service.trouver(1L)).willReturn(incident);

        // Act : appeler la route. 
        // Assert : vérifier le http & json
        mockMvc.perform(get("/api/incidents/1/historique"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].ancienStatut").value("OUVERT"))
                .andExpect(jsonPath("$[0].nouveauStatut").value("ASSIGNE"))
                .andExpect(jsonPath("$[0].horodatage").exists());
        //verify: si donne le meme chiffre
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
    
}