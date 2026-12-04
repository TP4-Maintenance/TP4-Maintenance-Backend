package ca.cegep.incidents.common.request;

import ca.cegep.incidents.common.Priorite;

public record IncidentRequest(
        String description,
        Priorite priorite,
        Long posteId,
        String technicienAssigne) {
}