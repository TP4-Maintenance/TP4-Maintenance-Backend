package ca.cegep.incidents.service;

import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;
import ca.cegep.incidents.service.IncidentService;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.common.Statut;
import ca.cegep.incidents.common.Etat;
import ca.cegep.incidents.common.PlafondDelai;
import ca.cegep.incidents.common.Priorite;
import ca.cegep.incidents.common.request.IncidentRequest;
import ca.cegep.incidents.exception.RessourceIntrouvableException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.List;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Squelettes de tests à compléter (voir ENONCE_PROJET.md).
 * Implémentez les 3 tests ci-dessous : 1 simple (sans mock), 1 sur une exception
 * (assertThrows), 1 avec mock (Mockito, vérifiez les interactions avec verify(...)).
 */
@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository repository;

    @Mock
    private PosteRepository posteRepository;

    private IncidentService serviceMock;

    @BeforeEach()
    void prepare() {
        serviceMock = new IncidentService(repository, posteRepository);
    }

    private Incident incident(Statut statut) {
        return new Incident(1L, "Panne réseau", Priorite.HAUTE, statut, 10L,
                LocalDateTime.now(), "Alice");
    }
    
    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5})
    void calculerDelaiCibleHeures_prioriteHaute_estPlafonneA4Heures(int valeur) {
        // Arrange : vrai service (le repository n'est pas utilisé par ce calcul)
        IncidentService service = new IncidentService(repository, posteRepository);

        // Act : appeler calculerDelaiCibleHeures(Priorite.HAUTE, ...)
        int delai = service.calculerDelaiCibleHeures(Priorite.HAUTE, valeur);

        // Assert : le résultat ne doit jamais dépasser le plafond de 4
        assertTrue(delai <= PlafondDelai.PLAFONDS_HAUTE);
        assertEquals(Math.min(valeur * 2, PlafondDelai.PLAFONDS_HAUTE), delai);
    }

    @ParameterizedTest
    @CsvSource({
        "HAUTE, 0", 
        "MOYENNE, -10", 
        "BASSE, -500"
    })
    void calculerDelaiCibleHeures_peuImporteLaPriorite_est0(String statut, int valeur) {
        // Arrange : vrai service (le repository n'est pas utilisé par ce calcul)
        IncidentService service = new IncidentService(repository, posteRepository);

        // Act : appeler calculerDelaiCibleHeures(...)
        int delai = service.calculerDelaiCibleHeures(Priorite.valueOf(statut), valeur);

        // Assert : le résultat doit toujours etre 0
        assertEquals(0, delai);
    }

    @Test
    void changerStatut_incidentDejaFerme_lanceIllegalStateException() {
        // Arrange : mock repository.findById(...) retournant un incident avec statut FERME
        IncidentService serviceInc = new IncidentService(repository, new PosteRepository());
        Incident incidentFerme = new Incident(1L, "Panne réseau", Priorite.HAUTE, Statut.FERME, 10L, LocalDateTime.now(), "Alice");
        IncidentRequest requete = new IncidentRequest(null, null, null, null);
        when(repository.findById(1L)).thenReturn(Optional.of(incidentFerme));

        // Act + Assert : assertThrows(IllegalStateException.class, () -> ...)
        assertThrows(IllegalArgumentException.class, () -> serviceInc.modifier(1L, requete));

        // Vérifiez aussi que repository.save(...) n'est jamais appelé (verify(repository, never())...)
        verify(repository, times(0)).save(any());
    }

    // Bogue 1 - incident ferme ne doit pas poucoir changer de statut

    @Test
    void changerStatutEtAssigner_incidentFerme_lanceIllegalStateException() {
        IncidentService service = new IncidentService(repository, posteRepository);
        Incident ferme = new Incident(1L, "Panne réseau", Priorite.HAUTE, Statut.FERME, 10L, LocalDateTime.now(), "Alice");
        when(repository.findById(1L)).thenReturn(Optional.of(ferme));

        assertThrows(IllegalStateException.class, () -> service.changerStatut(1L, Statut.OUVERT));
        assertThrows(IllegalStateException.class, () -> service.assignerTechnicien(1L, "bob"));

        verify(repository, never()).save(any());
    }

    @Test
    void creer_incidentValide_estSauvegardeParLeRepository() {
        // Arrange : when(repository.save(any())).thenAnswer(...) pour retourner l'argument
        IncidentService serviceInc = new IncidentService(repository, new PosteRepository());
        IncidentRequest requete = new IncidentRequest("Écran noir", Priorite.HAUTE, 1L, "John Doe");
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act : service.creer(...)
        Incident incident = serviceInc.creer(requete);

        // Assert : verify(repository).save(any())
        assertAll(
            () -> assertEquals(incident.getDescription(), "Écran noir"),
            () -> assertEquals(incident.getPriorite(), Priorite.HAUTE),
            () -> assertEquals(incident.getPosteId(), 1L),
            () -> assertEquals(incident.getTechnicienAssigne(), "John Doe")
        );
        verify(repository).save(any(Incident.class));
    }

    @Test
    void exporterCsv_description_estConserver() {
        // Arrange : créer un incident en mémoire
        IncidentRepository depot = new IncidentRepository();
        depot.save(new Incident(null, "Écran figé",Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now(), null));
        IncidentService service = new IncidentService(depot, new PosteRepository());

        // Act : exporter les incidents
        String csv = service.exporterCsv();

        // Assert : vérifier la description
        assertTrue(csv.contains("\"Écran figé\""));
    }
  
    @Test
    void ajouterCommentaire_estEnregistre() {
        // Arrange : préparer le service
        IncidentRepository depot = new IncidentRepository();
        IncidentService service = new IncidentService(depot, new PosteRepository());
        // Act : ajouter un commentaire
        service.ajouterCommentaire(1L, "Le problème persiste", "Etudiant");
        // Assert : vérifier que le commentaire est enregistré
        assertEquals(1, service.listerCommentaires(1L).size());
    }

    @Test
    void assignerTechnicien_incidentOuvert_formateNomEtPasseAAssigne() {
        // Arrange : incident OUVERT, nom avec espaces et casse mélangée
        IncidentService serviceInc = new IncidentService(repository, posteRepository);
        Incident incident = new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now(), null);
        when(repository.findById(1L)).thenReturn(Optional.of(incident));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Incident resultat = serviceInc.assignerTechnicien(1L, "  jEAN  ");

        // Assert : nom nettoyé et mis en forme, statut passé à ASSIGNE
        assertAll(
            () -> assertEquals("Jean", resultat.getTechnicienAssigne()),
            () -> assertEquals(Statut.ASSIGNE, resultat.getStatut())
        );
        verify(repository).save(incident);
    }

    @Test
    void assignerTechnicien_incidentEnCours_resteEnCours() {
        // Arrange : incident déjà EN_COURS
        IncidentService serviceInc = new IncidentService(repository, posteRepository);
        Incident incident = new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.EN_COURS, 1L, LocalDateTime.now(), null);
        when(repository.findById(1L)).thenReturn(Optional.of(incident));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Incident resultat = serviceInc.assignerTechnicien(1L, "alice");

        // Assert : le statut ne change pas
        assertAll(
            () -> assertEquals("Alice", resultat.getTechnicienAssigne()),
            () -> assertEquals(Statut.EN_COURS, resultat.getStatut())
        );
        verify(repository).save(incident);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void assignerTechnicien_nomVideOuNull_lanceIllegalArgumentException(String technicien) {
        // Arrange : l'incident existe (trouver est appelé avant la validation)
        IncidentService serviceInc = new IncidentService(repository, posteRepository);
        Incident incident = new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now(), null);
        when(repository.findById(1L)).thenReturn(Optional.of(incident));

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> serviceInc.assignerTechnicien(1L, technicien));

        // Rien n'est sauvegardé
        verify(repository, never()).save(any());
    }
  
    @Test
        void filtrerIncidents_prioriteHaute_retourneIncidentsHaute() {

        // Arrange : préparer le service
        IncidentRepository depot = new IncidentRepository();
        IncidentService service = new IncidentService(depot, new PosteRepository());

        // Act : filtrer les incidents
        List<Incident> resultat = service.filtrerIncidents(Priorite.HAUTE);

        // Assert : vérifier le résultat
        assertEquals(1, resultat.size());
        assertEquals(Priorite.HAUTE, resultat.get(0).getPriorite());
    }
  
    @Test
    void filtrerIncidents_statutOuvert_retourneIncidentsOuverts() {

        // Arrange : préparer le service
        IncidentRepository depot = new IncidentRepository();
        IncidentService service = new IncidentService(depot, new PosteRepository());

        // Act : filtrer les incidents
        List<Incident> resultat = service.filtrerParStatut(Statut.OUVERT);

        // Assert : vérifier le résultat
        assertEquals(2, resultat.size());
        assertEquals(Statut.OUVERT, resultat.get(0).getStatut());
        assertEquals(Statut.OUVERT, resultat.get(1).getStatut());
    }
  
    @Test
    void filtrerParLocal_local1_retourneSesIncidents() {

        // Arrange
        IncidentRepository depot = new IncidentRepository();
        IncidentService service = new IncidentService(depot, new PosteRepository());

        // Act
        List<Incident> resultat = service.filtrerParLocal(1L);

        // Assert
        assertEquals(2, resultat.size());


    }
  
    @Test
    void filtrerParDate_intervalleValide_retourneLesIncidents() {

        // Arrange
        IncidentRepository depot = new IncidentRepository();
        IncidentService service = new IncidentService(depot, new PosteRepository());

        LocalDateTime debut = LocalDateTime.now().minusDays(3);
        LocalDateTime fin = LocalDateTime.now();

        // Act
        List<Incident> resultat = service.filtrerParDate(debut, fin);

        // Assert
        assertEquals(2, resultat.size());
    }
  
    @Test
    void filtrerIncidents_prioriteEtStatut_retourneIncident() {

        // Arrange
        IncidentRepository depot = new IncidentRepository();
        IncidentService service = new IncidentService(depot, new PosteRepository());

        // Act
        List<Incident> resultat = service.filtrerIncidents(
                Priorite.HAUTE, Statut.OUVERT, null, null, null);

        // Assert
        assertEquals(1, resultat.size());
        assertEquals(Priorite.HAUTE, resultat.get(0).getPriorite());
        assertEquals(Statut.OUVERT, resultat.get(0).getStatut());
    }
  
    @Test
    void filtrerIncidents_dateDebut_retourneIncidents() {
        // Arrange
        IncidentRepository depot = new IncidentRepository();
        IncidentService service = new IncidentService(depot, new PosteRepository());
        LocalDateTime debut = LocalDateTime.now().minusDays(1);

        // Act
        List<Incident> resultat = service.filtrerIncidents(
                null, null, null, debut, null);

        // Assert
        assertEquals(1, resultat.size());
    }
  
    @Test
    void changerStatut_incident_estAssigne() {
        // Arrange
        IncidentRepository depot = new IncidentRepository();
        IncidentService service = new IncidentService(depot, new PosteRepository());

        // Act
        Incident incident = service.changerStatut(1L, Statut.ASSIGNE);

        // Assert
        assertEquals(Statut.ASSIGNE, incident.getStatut());
    }
  
    @Test
    void assignerTechnicien_incident_estAssigne() {
        // Arrange
        IncidentRepository depot = new IncidentRepository();
        IncidentService service = new IncidentService(depot, new PosteRepository());

        // Act
        Incident incident = service.assignerTechnicien(1L, "alice");

        // Assert
        assertEquals("Alice", incident.getTechnicienAssigne());
        assertEquals(Statut.ASSIGNE, incident.getStatut());
    }
  
    @Test
    void assignerTechnicien_nomVide_lanceException() {
        // Arrange
        IncidentRepository depot = new IncidentRepository();
        IncidentService service = new IncidentService(depot, new PosteRepository());

        // Act et Assert
        assertThrows(IllegalArgumentException.class,
                () -> service.assignerTechnicien(1L, ""));
    }

    // Bogue 1 - un incident FERME
    @ParameterizedTest
    @EnumSource(Statut.class)
    void changerStatut_incidentFerme_lanceIllegalStateException() {
        Incident ferme = incident(Statut.FERME);
        when(repository.findById(1L)).thenReturn(Optional.of(ferme));

        assertThrows(IllegalStateException.class,
                () -> serviceMock.changerStatut(1L, Statut.OUVERT));

        verify(repository, never()).save(any());
    }

    @Test
    void assignerTechnicien_incidentFerme_lanceIllegalStateException() {
        Incident ferme = incident(Statut.FERME);
        lenient().when(repository.findById(1L)).thenReturn(Optional.of(ferme));

        assertThrows(IllegalStateException.class, () -> serviceMock.assignerTechnicien(1L, "bob"));

        assertEquals(Statut.FERME, ferme.getStatut());
        verify(repository, never()).save(any());
    }

    @Test
    void changerStatut_incidentNonFerme_resteAutorise() {
        Incident ouvert = incident(Statut.OUVERT);
        lenient().when(repository.findById(1L)).thenReturn(Optional.of(ouvert));
        lenient().when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Incident resultat = serviceMock.changerStatut(1L, Statut.EN_COURS);

        assertEquals(Statut.EN_COURS, resultat.getStatut());
        verify(repository).save(ouvert);
    }

    // Bogue 2 - Poste existant

    @Test
    void creer_posteInexistant_lanceRessourceIntrouvableException() {
        lenient().when(posteRepository.findById(99999L)).thenReturn(Optional.empty());
        IncidentRequest requete = new IncidentRequest("Écran noir", Priorite.HAUTE, 99999L, null);

        assertThrows(RessourceIntrouvableException.class, () -> serviceMock.creer(requete));
        verify(repository, never()).save(any());
    }

    @Test
    void modifier_posteInexistant_lanceRessourceIntrouvableException() {
        lenient().when(repository.findById(1L)).thenReturn(Optional.of(incident(Statut.OUVERT)));
        lenient().when(posteRepository.findById(99999L)).thenReturn(Optional.empty());
        IncidentRequest requete = new IncidentRequest("Écran noir", Priorite.HAUTE, 99999L, null);

        assertThrows(RessourceIntrouvableException.class, () -> serviceMock.modifier(1L, requete));
        verify(repository, never()).save(any());
    }

    @Test
    void creer_posteExistant_estSauvegarde() {
        lenient().when(posteRepository.findById(1L))
                .thenReturn(Optional.of(new Poste(1L, "Poste 1", Etat.FONCTIONNEL, 1L)));
        lenient().when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Incident cree = serviceMock.creer(new IncidentRequest("Écran noir", Priorite.HAUTE, 1L, null));

        assertEquals(1L, cree.getPosteId());
        assertEquals(Statut.OUVERT, cree.getStatut());
        verify(repository).save(any(Incident.class));
    }

    // Bogue 7 - commentaire doit contenir un texte et un auteur

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void ajouterCommentaire_texteVideOuNull_lanceIllegalArgumentException(String texte) {
        Incident incident = incident(Statut.OUVERT);
        lenient().when(repository.findById(1L)).thenReturn(Optional.of(incident));

        assertThrows(IllegalArgumentException.class,
                () -> serviceMock.ajouterCommentaire(1L, texte, "Étudiant"));

        assertTrue(incident.getCommentaires().isEmpty());
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void ajouterCommentaire_auteurVideOuNull_lanceIllegalArgumentException(String auteur) {
        Incident incident = incident(Statut.OUVERT);
        lenient().when(repository.findById(1L)).thenReturn(Optional.of(incident));

        assertThrows(IllegalArgumentException.class,
                () -> serviceMock.ajouterCommentaire(1L, "Le problème persiste", auteur));

        assertTrue(incident.getCommentaires().isEmpty());
        verify(repository, never()).save(any());
    }

    @Test
    void ajouterCommentaire_valide_estEnregistre() {
        Incident incident = incident(Statut.OUVERT);
        lenient().when(repository.findById(1L)).thenReturn(Optional.of(incident));

        serviceMock.ajouterCommentaire(1L, "Le problème persiste", "Étudiant");

        assertEquals(1, incident.getCommentaires().size());
        verify(repository).save(incident);
    }
}
