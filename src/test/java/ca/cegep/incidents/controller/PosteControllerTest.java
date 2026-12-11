package ca.cegep.incidents.controller;

import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.service.PosteService;
import org.springframework.http.MediaType;
import ca.cegep.incidents.common.Etat;
import ca.cegep.incidents.exception.GestionnaireErreurs;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PosteControllerTest {

    @Mock
    private PosteService service;
    private MockMvc mockMvc;

    @BeforeEach
    void preparerControleur() {
        PosteController controller = new PosteController(service);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
        .setControllerAdvice(new GestionnaireErreurs())
        .build();
    
    }

    @Test
    void lister_retourneTousLesPostes() throws Exception {
        // Arrange : préparer la liste retournée par le service
        given(service.lister()).willReturn(List.of(
                new Poste(1L, "Poste 1", Etat.FONCTIONNEL, 1L),
                new Poste(2L, "Poste 2", Etat.HORS_SERVICE, 1L)));

        // Act : appeler la route
        // Assert : vérifier le http & json
        mockMvc.perform(get("/api/postes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].numero").value("Poste 1"))
                .andExpect(jsonPath("$[1].etat").value(Etat.HORS_SERVICE.name()));
        // verify : le service a été appelé
        verify(service).lister();
    }

    @Test
    void trouver_posteExistant_retourneLePoste() throws Exception {
        // Arrange : préparer le poste retourné
        given(service.trouver(3L)).willReturn(new Poste(3L, "Poste 3", Etat.HORS_SERVICE, 1L));

        // Act et Assert : vérifier le statut et le contenu json
        mockMvc.perform(get("/api/postes/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.numero").value("Poste 3"))
                .andExpect(jsonPath("$.etat").value(Etat.HORS_SERVICE.name()))
                .andExpect(jsonPath("$.localId").value(1));
        // verify : le bon id a été transmis au service
        verify(service).trouver(3L);
    }

    @Test
    void creer_etatEnTexte_retourne201() throws Exception {
        given(service.creer("Poste 9", Etat.FONCTIONNEL, 1L))
                .willReturn(new Poste(9L, "Poste 9", Etat.FONCTIONNEL, 1L));

        mockMvc.perform(post("/api/postes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numero\":\"Poste 9\",\"etat\":\"FONCTIONNEL\",\"localId\":1}"))
                    .andExpect(status().isCreated());
    }

    @Test
    void creer_sansLocalId_retourne400() throws Exception {
        mockMvc.perform(post("/api/postes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numero\":\"Poste 9\"}"))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void changerEtat_cleEtat_retourne200() throws Exception {
        given(service.changerEtat(1L, Etat.HORS_SERVICE))
                .willReturn(new Poste(1L, "Poste 1", Etat.HORS_SERVICE, 1L));
        mockMvc.perform(patch("/api/postes/1/etat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"etat\":\"HORS_SERVICE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etat").value("HORS_SERVICE"));
    }

    @Test
    void changerEtat_sansEtat_retourne400() throws Exception {
        mockMvc.perform(patch("/api/postes/1/etat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}