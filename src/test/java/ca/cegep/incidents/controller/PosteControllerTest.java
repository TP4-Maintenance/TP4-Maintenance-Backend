package ca.cegep.incidents.controller;

import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.service.PosteService;
import ca.cegep.incidents.common.Etat;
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
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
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
}