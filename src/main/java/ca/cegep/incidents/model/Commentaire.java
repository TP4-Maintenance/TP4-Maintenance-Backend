package ca.cegep.incidents.model;
import java.time.Instant;

public class Commentaire {
    private String texte;
    private Instant horodatage;
    private String auteur;

    // Constructeur
    public Commentaire(String texte, Instant horodatage, String auteur) {
        this.texte = texte;
        this.horodatage = horodatage;
        this.auteur = auteur;
    }

    // Getters et Setters
    public String getTexte() {
        return texte;
    }

    public void setTexte(String texte) {
        this.texte = texte;
    }

    public Instant getHorodatage() {
        return horodatage;
    }

    public void setHorodatage(Instant horodatage) {
        this.horodatage = horodatage;
    }

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }
}
