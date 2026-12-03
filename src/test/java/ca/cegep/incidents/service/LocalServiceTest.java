package ca.cegep.incidents.service;

import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.repository.LocalRepository;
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
 * Tests du service des locaux : 1 simple (sans mock), des tests d'exception
 * (assertThrows) et des tests avec mock (Mockito, vérification avec verify(...)).
 */
@ExtendWith(MockitoExtension.class)
class LocalServiceTest {

    @Mock
    private LocalRepository repository;

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "   "})
    void creer_nomVideOuNull_lanceIllegalArgumentException(String nom) {
        // Arrange : service avec le repository mocké
        LocalService service = new LocalService(repository);

        // Act + Assert : un nom invalide doit lancer une exception
        assertThrows(IllegalArgumentException.class, () -> service.creer(nom, "S"));

        // Le repository ne doit jamais être appelé
        verify(repository, never()).save(any());
    }

    @Test
    void trouver_localInexistant_lanceRessourceIntrouvableException() {
        // Arrange : mock repository.findById(...) retournant un Optional vide
        LocalService service = new LocalService(repository);
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.trouver(99L));
        verify(repository).findById(99L);
    }

    @Test
    void creer_localValide_estSauvegardeParLeRepository() {
        // Arrange : le save retourne l'argument reçu
        LocalService service = new LocalService(repository);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Local local = service.creer("S-030", "S");

        // Assert
        assertAll(
            () -> assertEquals("S-030", local.getNom()),
            () -> assertEquals("S", local.getBatiment())
        );
        verify(repository).save(any(Local.class));
    }

    @Test
    void modifier_localExistant_metAJourNomEtBatiment() {
        // Arrange : un local existant
        LocalService service = new LocalService(repository);
        Local existant = new Local(1L, "S-021", "S");
        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Local modifie = service.modifier(1L, "R-200", "R");

        // Assert
        assertAll(
            () -> assertEquals(1L, modifie.getId()),
            () -> assertEquals("R-200", modifie.getNom()),
            () -> assertEquals("R", modifie.getBatiment())
        );
        verify(repository).save(existant);
    }

    @Test
    void supprimer_localInexistant_neSupprimeRien() {
        // Arrange
        LocalService service = new LocalService(repository);
        when(repository.findById(42L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.supprimer(42L));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void lister_repositoryReel_retourneLesCinqLocauxInitiaux() {
        // Arrange : vrai repository en mémoire (sans mock)
        LocalService service = new LocalService(new LocalRepository());

        // Act
        List<Local> locaux = service.lister();

        // Assert
        assertEquals(5, locaux.size());
        assertEquals("S-021", locaux.get(0).getNom());
    }
}