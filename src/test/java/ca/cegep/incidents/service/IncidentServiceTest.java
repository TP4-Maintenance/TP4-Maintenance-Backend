package ca.cegep.incidents.service;

import ca.cegep.incidents.repository.IncidentRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ca.cegep.incidents.model.Commentaire;

/**
 * Squelettes de tests à compléter (voir ENONCE_PROJET.md).
 * Implémentez les 3 tests ci-dessous : 1 simple (sans mock), 1 sur une exception
 * (assertThrows), 1 avec mock (Mockito, vérifiez les interactions avec verify(...)).
 */
@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository repository;

    @Test
    @Disabled("À implémenter : calculerDelaiCibleHeures HAUTE avec plafond (4h)")
    void calculerDelaiCibleHeures_prioriteHaute_estPlafonneA4Heures() {
        // Arrange : service sans dépendance à mocker pour ce test
        // Act : appeler calculerDelaiCibleHeures("HAUTE", ...) avec une valeur qui dépasse le plafond
        // Assert : le résultat ne doit jamais dépasser 4
    }

    @Test
    @Disabled("À implémenter : changerStatut sur un incident déjà FERME doit lever une exception (bogue à corriger avant ce test)")
    void changerStatut_incidentDejaFerme_lanceIllegalStateException() {
        // Arrange : mock repository.findById(...) retournant un incident avec statut FERME
        // Act + Assert : assertThrows(IllegalStateException.class, () -> ...)
        // Vérifiez aussi que repository.save(...) n'est jamais appelé (verify(repository, never())...)
    }

    @Test
    @Disabled("À implémenter : creer() doit enregistrer l'incident via le repository (mock)")
    void creer_incidentValide_estSauvegardeParLeRepository() {
        // Arrange : when(repository.save(any())).thenAnswer(...) pour retourner l'argument
        // Act : service.creer(...)
        // Assert : verify(repository).save(any())
    }
    @Test
    void ajouterCommentaire_estEnregistre() {
    // Arrange : préparer le service
    IncidentRepository depot = new IncidentRepository();
    IncidentService service = new IncidentService(depot);
    // Act : ajouter un commentaire
    service.ajouterCommentaire(1L, "Le problème persiste", "Etudiant");
    // Assert : vérifier que le commentaire est enregistré
    assertEquals(1, service.listerCommentaires(1L).size());
}
}
