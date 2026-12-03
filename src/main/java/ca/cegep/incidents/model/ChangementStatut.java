package ca.cegep.incidents.model;

import java.time.Instant;

public class ChangementStatut {

    private String ancienStatut;
    private String nouveauStatut;
    private Instant horodatage;

    // Constructeur
    public ChangementStatut(String ancienStatut, String nouveauStatut,
                            Instant horodatage) {
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.horodatage = horodatage;
    }

    // Getters
    public String getAncienStatut() {
        return ancienStatut;
    }

    public String getNouveauStatut() {
        return nouveauStatut;
    }

    public Instant getHorodatage() {
        return horodatage;
    }
}