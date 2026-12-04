package ca.cegep.incidents.model;

import ca.cegep.incidents.common.Statut;
import ca.cegep.incidents.common.Priorite;
import java.time.LocalDateTime;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * MODÈLE : un incident signalé par un étudiant sur un {@link Poste} d'un local.
 * Code smell volontaire (semaine 6) : Primitive Obsession — {@code priorite} et {@code statut}
 * sont représentés par de simples {@code String} partout dans le code (modèle, service,
 * contrôleur) plutôt que par des enums, ce qui autorise des valeurs invalides et disperse la
 * logique de validation/transition. À réusiner avec des enums (ex. {@code Priorite}, {@code Statut}).
 */
public class Incident {

    private Long id;
    private String description;
    private Priorite priorite; // BASSE, MOYENNE ou HAUTE
    private Statut statut; // OUVERT, ASSIGNE, EN_COURS, RESOLU ou FERME
    private final List<ChangementStatut> historique = new ArrayList<>();
    private final List<Commentaire> commentaires = new ArrayList<>();
    private Long posteId;
    private LocalDateTime dateSignalement;
    private String technicienAssigne;
    

    public Incident() {
    }

    public Incident(Long id, String description, Priorite priorite, Statut statut, Long posteId,
            LocalDateTime dateSignalement, String technicienAssigne) {
        this.id = id;
        this.description = description;
        this.priorite = priorite;
        this.statut = statut;
        this.posteId = posteId;
        this.dateSignalement = dateSignalement;
        this.technicienAssigne = technicienAssigne;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public void setPriorite(Priorite priorite) {
        this.priorite = priorite;
    }

      public Statut getStatut() {
        return statut;
    }

    public void setStatut(Statut statut) {
        if (!Objects.equals(this.statut, statut)) {
            historique.add(new ChangementStatut(
                    this.statut == null ? null : this.statut.name(),
                    statut == null ? null : statut.name(),
                    Instant.now()));
        }
        this.statut = statut;
    }

    public List<ChangementStatut> historique() {
        return List.copyOf(historique);
    }
    

    public Long getPosteId() {
        return posteId;
    }

    public void setPosteId(Long posteId) {
        this.posteId = posteId;
    }

    public LocalDateTime getDateSignalement() {
        return dateSignalement;
    }

    public void setDateSignalement(LocalDateTime dateSignalement) {
        this.dateSignalement = dateSignalement;
    }

    public String getTechnicienAssigne() {
        return technicienAssigne;
    }

    public void setTechnicienAssigne(String technicienAssigne) {
        this.technicienAssigne = technicienAssigne;
    }
    // Ajouter un commentaire à l'incident
    public void ajouterCommentaire(Commentaire commentaire) {
        commentaires.add(commentaire);}
    // Récupérer les commentaires de l'incident
    public List<Commentaire> getCommentaires() {
        return commentaires;
}
}
