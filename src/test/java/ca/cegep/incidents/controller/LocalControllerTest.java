package ca.cegep.incidents.controller;

import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.service.LocalService;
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
class LocalControllerTest {

    @Mock
    private LocalService service;
    private MockMvc mockMvc;

    @BeforeEach
    void preparerControleur() {
        LocalController controller = new LocalController(service);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void lister_retourneTousLesLocaux() throws Exception {
        // Arrange : préparer la liste retournée par le service
        given(service.lister()).willReturn(List.of(
                new Local(1L, "S-021", "S"),
                new Local(2L, "R-105Lab", "R")));

        // Act : appeler la route
        // Assert : vérifier le http & json
        mockMvc.perform(get("/api/locaux"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nom").value("S-021"))
                .andExpect(jsonPath("$[1].batiment").value("R"));
        // verify : le service a été appelé
        verify(service).lister();
    }

    @Test
    void trouver_localExistant_retourneLeLocal() throws Exception {
        // Arrange : préparer le local retourné
        given(service.trouver(1L)).willReturn(new Local(1L, "S-021", "S"));

        // Act et Assert : vérifier le statut et le contenu json
        mockMvc.perform(get("/api/locaux/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("S-021"))
                .andExpect(jsonPath("$.batiment").value("S"));
        // verify : le bon id a été transmis au service
        verify(service).trouver(1L);
    }
}