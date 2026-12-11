package ca.cegep.incidents.service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import ca.cegep.incidents.common.Priorite;
import ca.cegep.incidents.common.Statut;
import ca.cegep.incidents.common.request.IncidentRequest;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Commentaire;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;
/** Logique métier des incidents. */
@Service
public class IncidentService {

    private final IncidentRepository repository;
    private final PosteRepository posteRepository;

    public IncidentService(IncidentRepository repository,
                           PosteRepository posteRepository) {
        this.repository = repository;
        this.posteRepository = posteRepository;
    }

    public List<Incident> lister() {
        return repository.findAll();
    }

    public Incident trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Incident", id));
    }

    // NOTE (bogue connu, à corriger) : posteId n'est jamais validé ici contre PosteRepository.
    // Un incident peut donc être créé avec un posteId qui ne correspond à aucun poste existant.
    public Incident creer(IncidentRequest requete) {
        valider(requete);
        Incident incident = new Incident(null, requete.description(), requete.priorite(), Statut.OUVERT,
                requete.posteId(), LocalDateTime.now(), requete.technicienAssigne());
        return repository.save(incident);
    }

    public Incident modifier(Long id, IncidentRequest requete) {
        Incident incident = trouver(id);
        valider(requete);
        incident.setDescription(requete.description());
        incident.setPriorite(requete.priorite());
        incident.setPosteId(requete.posteId());
        incident.setTechnicienAssigne(requete.technicienAssigne());
        return repository.save(incident);
    }

    private void valider(IncidentRequest requete) {
        if (requete == null) {
            throw new IllegalArgumentException("Les données de l'incident sont obligatoires");
        }
        if (requete.description() == null || requete.description().isBlank()) {
            throw new IllegalArgumentException("La description est obligatoire");
        }
        if (requete.priorite() == null) {
            throw new IllegalArgumentException("La priorité est obligatoire");
        }
        if (requete.posteId() == null) {
            throw new IllegalArgumentException("Le posteId est obligatoire");
        }
        posteRepository.findById(requete.posteId())
            .orElseThrow(() -> new RessourceIntrouvableException("Poste", requete.posteId()));
    }

    public void supprimer(Long id) {
        trouver(id);
        repository.deleteById(id);
    }

    private void verifierNonFerme(Incident incident) {
        if (incident.getStatut() == Statut.FERME) {
            throw new IllegalStateException("Un incident fermé ne peut plus être modifié");
        }
    }

    public Incident changerStatut(Long id, Statut nouveauStatut) {
        Incident incident = trouver(id);
        verifierNonFerme(incident);
        incident.setStatut(nouveauStatut);
        return repository.save(incident);
    }

    /**
     * Assigne un technicien à un incident et met à jour son statut.
     * Code smell volontaire (semaine 6) : Long Method — cette méthode mélange validation,
     * mise en forme du nom, journalisation et transition de statut, au lieu de déléguer
     * chacune de ces responsabilités à une méthode dédiée.
     */
    public Incident assignerTechnicien(Long id, String technicien) {
        Incident incident = trouver(id);
        verifierNonFerme(incident);

        // validation
        validerTechnicien(technicien);

        // mise en forme du nom
        StringBuilder nomMisEnForme = formaterNom(technicien);

        // assignation du technicien
        incident.setTechnicienAssigne(nomMisEnForme.toString());

        // transition de statut
        transitionStatut(incident);

        // journalisation
        logAssignation(incident);

        return repository.save(incident);
    }

    public void validerTechnicien(String technicien) {
        if (technicien == null || technicien.isBlank()) {
            throw new IllegalArgumentException("Le nom du technicien est obligatoire");
        }
    }

    public StringBuilder formaterNom(String technicien) {
        String nomNettoye = technicien.trim();
        StringBuilder nomFormater = new StringBuilder();
        for (int i = 0; i < nomNettoye.length(); i++) {
            char caractere = nomNettoye.charAt(i);
            if (i == 0) {
                nomFormater.append(Character.toUpperCase(caractere));
            } else {
                nomFormater.append(Character.toLowerCase(caractere));
            }
        }
        return nomFormater;
    }

    public void transitionStatut(Incident incident) {
        if (incident.getStatut().equals(Statut.EN_COURS)) incident.setStatut(Statut.EN_COURS);
        else incident.setStatut(Statut.ASSIGNE);
    }

    public void logAssignation(Incident incident) {
        System.out.println("Technicien " + incident.getTechnicienAssigne()
                + " assigné à l'incident #" + incident.getId());
    }

    /**
     * Calcule le délai cible de résolution (en heures) selon la priorité, plafonné.
     * Deux smells volontaires (semaine 6) : nombres magiques (plafonds/facteurs codés en dur)
     * et chaîne de conditions répétée sur une String (la même structure « facteur × heures,
     * plafonné » est répétée 3 fois). À réusiner avec des constantes nommées et un enum Priorite
     * (voir aussi le smell Primitive Obsession documenté sur {@link ca.cegep.incidents.model.Incident}).
     */
    public int calculerDelaiCibleHeures(Priorite priorite, int heuresEcoulees) {
        return priorite.delaiCible(heuresEcoulees);
    }

    // Ajouter un commentaire
    public void ajouterCommentaire(Long id, String texte, String auteur) {
        Incident incident = trouver(id);
        if (texte == null || texte.isBlank()) {
            throw new IllegalArgumentException("Le texte du commentaire est obligatoire");
        }

        if (auteur == null || auteur.isBlank()) {
            throw new IllegalArgumentException("L'auteur du commentaire est obligatoire");
        }
        
        Commentaire commentaire = new Commentaire(texte, Instant.now(), auteur);
        incident.ajouterCommentaire(commentaire);
        repository.save(incident);
    }
  
    // Récupérer les commentaires
    public List<Commentaire> listerCommentaires(Long id) {
        return trouver(id).getCommentaires();
    }
  
    public String exporterCsv() {
        // Entête du fichier CSV
        // Format compatible avec Excel ;
        StringBuilder csv = new StringBuilder(
                "\uFEFFid;description;priorite;statut\n");
        // Parcourir les incidents
        for (Incident incident : repository.findAll()) {
            csv.append(incident.getId() + ";");
            csv.append("\"" + incident.getDescription().replace("\"", "\"\"") + "\";");
            csv.append(incident.getPriorite() + ";");
            csv.append(incident.getStatut() + "\n");
        }
        // Retourner le contenu du CSV
        return csv.toString();
        }
    // Filtrer les incidents par priorité
    public List<Incident> filtrerIncidents(Priorite priorite) {

        List<Incident> resultat = new ArrayList<>();

        // Parcourir tous les incidents
        for (Incident incident : repository.findAll()) {

            // Vérifier la priorité
            if (incident.getPriorite() == priorite) {
                resultat.add(incident);
            }
        }

        return resultat;
    }
    // Filtrer les incidents par statut
public List<Incident> filtrerParStatut(Statut statut) {

    List<Incident> resultat = new ArrayList<>();

    // Parcourir les incidents
    for (Incident incident : repository.findAll()) {

        // Vérifier le statut
        if (incident.getStatut() == statut) {
            resultat.add(incident);
        }
    }

    return resultat;
}
// Filtrer les incidents par local
public List<Incident> filtrerParLocal(Long localId) {

    List<Incident> resultat = new ArrayList<>();

    // Parcourir les postes du local
    for (Poste poste : posteRepository.findByLocalId(localId)) {

        // Parcourir les incidents
        for (Incident incident : repository.findAll()) {

            if (poste.getId().equals(incident.getPosteId())) {
                resultat.add(incident);
            }
        }
    }

    return resultat;
}
// Filtrer les incidents entre deux dates
public List<Incident> filtrerParDate(LocalDateTime debut,
                                   LocalDateTime fin) {

    List<Incident> resultat = new ArrayList<>();

    // Parcourir les incidents
    for (Incident incident : repository.findAll()) {

        LocalDateTime date = incident.getDateSignalement();

        // Vérifier si la date est dans l'intervalle
        if (!date.isBefore(debut) && !date.isAfter(fin)) {
            resultat.add(incident);
        }
    }

    return resultat;
}
// Combiner les filtres sélectionnés
public List<Incident> filtrerIncidents(Priorite priorite,
        Statut statut, Long localId,
        LocalDateTime debut, LocalDateTime fin) {

    List<Incident> resultat = repository.findAll();

    if (priorite != null) {
        resultat.retainAll(filtrerIncidents(priorite));
    }

    if (statut != null) {
        resultat.retainAll(filtrerParStatut(statut));
    }

    if (localId != null) {
        resultat.retainAll(filtrerParLocal(localId));
    }

    if (debut != null || fin != null) {
        if (debut == null) {
            debut = LocalDateTime.MIN;
        }
        if (fin == null) {
            fin = LocalDateTime.MAX;
        }
        resultat.retainAll(filtrerParDate(debut, fin));
    }

    return resultat;
}

}
