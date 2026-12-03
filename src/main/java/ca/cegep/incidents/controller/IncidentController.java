package ca.cegep.incidents.controller;
import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.service.IncidentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import ca.cegep.incident.common.Statut;
import ca.cegep.incident.common.Priorite;

import java.util.List;
import java.util.Map;

/** CONTRÔLEUR REST : signalement et suivi des incidents. */
@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService service;

    public IncidentController(IncidentService service) {
        this.service = service;
    }

    @GetMapping
    public List<Incident> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public Incident trouver(@PathVariable Long id) {
    return service.trouver(id);
}

    @GetMapping("/{id}/historique")
    public List<ChangementStatut> historique(@PathVariable Long id) {
    return service.trouver(id).historique();
}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Incident creer(@RequestBody Map<String, Object> corps) {
        String description = (String) corps.get("description");
        Priorite priorite = (Priorite) corps.get("priorite");
        Long posteId = Long.valueOf(corps.get("posteId").toString());
        String technicienAssigne = (String) corps.get("technicienAssigne");
        return service.creer(description, priorite, posteId, technicienAssigne);
    }

    @PutMapping("/{id}")
    public Incident modifier(@PathVariable Long id, @RequestBody Map<String, Object> corps) {
        String description = (String) corps.get("description");
        Priorite priorite = (Priorite) corps.get("priorite");
        Long posteId = Long.valueOf(corps.get("posteId").toString());
        String technicienAssigne = (String) corps.get("technicienAssigne");
        return service.modifier(id, description, priorite, posteId, technicienAssigne);
    }

    @PatchMapping("/{id}/statut")
    public Incident changerStatut(@PathVariable Long id, @RequestBody Map<String, String> corps) {
        Statut statut = Statut.valueOf(corps.get("statut").toUpperCase());
        return service.changerStatut(id, statut);
    }

    @PatchMapping("/{id}/assigner")
    public Incident assignerTechnicien(@PathVariable Long id, @RequestBody Map<String, String> corps) {
        return service.assignerTechnicien(id, corps.get("technicien"));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @GetMapping("/{id}/delai-cible")
    public Map<String, Integer> delaiCible(@PathVariable Long id, @RequestParam int heuresEcoulees) {
        Incident incident = service.trouver(id);
        return Map.of("delaiCibleHeures", service.calculerDelaiCibleHeures(incident.getPriorite(), heuresEcoulees));
    }
    // Télécharger la liste des incidents en CSV
        @GetMapping("/export")
        public ResponseEntity<String> exporterCsv() {return ResponseEntity.ok()
        .header("Content-Disposition", "attachment; filename=incidents.csv")
        .header("Content-Type", "text/csv; charset=UTF-8")
        .body(service.exporterCsv());
}
}
