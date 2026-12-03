package ca.cegep.incidents.model;
import java.time.Instant;

public record ChangementStatut(
        String ancienStatut,
        String nouveauStatut,
        Instant horodatage
) {
}