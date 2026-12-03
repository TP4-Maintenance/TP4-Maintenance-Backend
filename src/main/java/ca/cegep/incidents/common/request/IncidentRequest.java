package ca.cegep.incidents.dto;

import ca.cegep.incident.common.Priorite;

public record IncidentRequest(
        String description,
        Priorite priorite,
        Long posteId,
        String technicienAssigne) {
}