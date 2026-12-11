package ca.cegep.incidents.service;

import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.common.Etat;
import ca.cegep.incidents.common.Priorite;
import ca.cegep.incidents.common.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.LocalRepository;
import ca.cegep.incidents.repository.PosteRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests du service des postes : 1 simple (sans mock), des tests d'exception
 * (assertThrows) et des tests avec mock (Mockito, vérification avec verify(...)).
 */
@ExtendWith(MockitoExtension.class)
class PosteServiceTest {

    @Mock
    private PosteRepository repository;

    @Mock
    private LocalRepository localRepository;

    @Mock
    private IncidentRepository incidentRepository;

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "   "})
    void creer_numeroVideOuNull_lanceIllegalArgumentException(String numero) {
        // Arrange : service avec les repositories mockés
        PosteService service = new PosteService(repository, localRepository, incidentRepository);

        // Act + Assert : un numéro invalide doit lancer une exception
        assertThrows(IllegalArgumentException.class, () -> service.creer(numero, Etat.FONCTIONNEL, 1L));

        // Aucun accès aux repositories
        verify(localRepository, never()).findById(any());
        verify(repository, never()).save(any());
    }

    @Test
    void creer_localInexistant_lanceRessourceIntrouvableException() {
        // Arrange : le local 99 n'existe pas
        PosteService service = new PosteService(repository, localRepository, incidentRepository);
        when(localRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.creer("Poste 1", Etat.FONCTIONNEL, 99L));
        verify(repository, never()).save(any());
    }

    @Test
    void creer_posteValide_estSauvegardeParLeRepository() {
        // Arrange : le local existe et save retourne l'argument
        PosteService service = new PosteService(repository, localRepository, incidentRepository);
        when(localRepository.findById(1L)).thenReturn(Optional.of(new Local(1L, "S-021", "S")));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Poste poste = service.creer("Poste 4", Etat.FONCTIONNEL, 1L);

        // Assert
        assertAll(
            () -> assertEquals("Poste 4", poste.getNumero()),
            () -> assertEquals(Etat.FONCTIONNEL, poste.getEtat()),
            () -> assertEquals(1L, poste.getLocalId())
        );
        verify(repository).save(any(Poste.class));
    }

    @Test
    void changerEtat_posteExistant_metAJourEtat() {
        // Arrange
        PosteService service = new PosteService(repository, localRepository, incidentRepository);
        Poste existant = new Poste(1L, "Poste 1", Etat.FONCTIONNEL, 1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Poste modifie = service.changerEtat(1L, Etat.HORS_SERVICE);

        // Assert
        assertEquals(Etat.HORS_SERVICE, modifie.getEtat());
        verify(repository).save(existant);
    }

    @Test
    void supprimer_posteInexistant_neSupprimeRien() {
        // Arrange
        PosteService service = new PosteService(repository, localRepository, incidentRepository);
        when(repository.findById(42L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.supprimer(42L));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void listerParLocal_repositoriesReels_retourneLesPostesDuLocal() {
        // Arrange : vrais repositories en mémoire (sans mock)
        PosteService service = new PosteService(new PosteRepository(), new LocalRepository(), incidentRepository);

        // Act
        List<Poste> postes = service.listerParLocal(1L);

        // Assert : le local 1 (S-021) contient 3 postes
        assertEquals(3, postes.size());
        assertTrue(postes.stream().allMatch(p -> p.getLocalId().equals(1L)));
    }

    // Bogue 5 - Ne pas supprimer un poste lié à des incidents

    @Test
    void supprimerPoste_avecIncidents_lanceIllegalStateException() {
        PosteService service = new PosteService(repository, localRepository, incidentRepository);
        lenient().when(repository.findById(5L))
                .thenReturn(Optional.of(new Poste(5L, "Poste 5", Etat.FONCTIONNEL, 1L)));
        lenient().when(incidentRepository.findAll()).thenReturn(List.of(
                new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.OUVERT, 5L, LocalDateTime.now(), null)));

        assertThrows(IllegalStateException.class, () -> service.supprimer(5L));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void supprimerPoste_sansIncidents_estSupprime() {
        PosteService service = new PosteService(repository, localRepository, incidentRepository);
        lenient().when(repository.findById(5L))
                .thenReturn(Optional.of(new Poste(5L, "Poste 5", Etat.FONCTIONNEL, 1L)));
        lenient().when(incidentRepository.findAll()).thenReturn(List.of(
                new Incident(1L, "Autre poste", Priorite.BASSE, Statut.OUVERT, 7L, LocalDateTime.now(), null)));

        service.supprimer(5L);

        verify(repository).deleteById(5L);
    }
}