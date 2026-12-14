package ca.cegep.incidents.controller;

import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.service.IncidentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ca.cegep.incidents.common.Priorite;
import ca.cegep.incidents.common.Statut;
import ca.cegep.incidents.common.request.IncidentRequest;
import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.model.Commentaire;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.service.IncidentService;

/** CONTRÔLEUR REST : signalement et suivi des incidents. */
@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService service;

    public IncidentController(IncidentService service) {
        this.service = service;
    }

    // Lister les incidents avec des filtres optionnels
    @GetMapping
    public List<Incident> lister(
            @RequestParam(required = false) Priorite priorite,
            @RequestParam(required = false) Statut statut,
            @RequestParam(required = false) Long localId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {

        return service.filtrerIncidents(
                priorite, statut, localId,
                dateDebut == null ? null : dateDebut.atStartOfDay(),
                dateFin == null ? null : dateFin.atTime(LocalTime.MAX));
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
    public Incident creer(@RequestBody IncidentRequest requete) {
        return service.creer(requete);
    }

    @PutMapping("/{id}")
    public Incident modifier(@PathVariable Long id,
            @RequestBody IncidentRequest requete) {
        return service.modifier(id, requete);
    }

    @PatchMapping("/{id}/statut")
    public Incident changerStatut(@PathVariable Long id,
            @RequestBody Map<String, String> corps) {
        String brut = corps.get("statut");
        if (brut == null || brut.isBlank()) {
            throw new IllegalArgumentException("Le statut est obligatoire");
        }

        Statut statut;
        try {
            statut = Statut.valueOf(brut.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Statut invalide : " + brut);
        }

        return service.changerStatut(id, statut);
    }

    @PatchMapping("/{id}/assigner")
    public Incident assignerTechnicien(@PathVariable Long id,
            @RequestBody Map<String, String> corps) {

        return service.assignerTechnicien(id, corps.get("technicien"));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @GetMapping("/{id}/delai-cible")
    public Map<String, Integer> delaiCible(@PathVariable Long id,
            @RequestParam int heuresEcoulees) {

        Incident incident = service.trouver(id);

        return Map.of("delaiCibleHeures",
                service.calculerDelaiCibleHeures(
                        incident.getPriorite(), heuresEcoulees));
    }

    // Récupérer les commentaires
    @GetMapping("/{id}/commentaires")
    public List<Commentaire> listerCommentaires(@PathVariable Long id) {
        return service.listerCommentaires(id);
    }

    // Ajouter un commentaire
    @PostMapping("/{id}/commentaires")
    @ResponseStatus(HttpStatus.CREATED)
    public void ajouterCommentaire(@PathVariable Long id,
            @RequestBody Map<String, String> corps) {

        service.ajouterCommentaire(id, corps.get("texte"), corps.get("auteur"));
    }

    // Télécharger la liste des incidents en CSV
    @GetMapping("/export")
    public ResponseEntity<String> exporterCsv() {
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=incidents.csv")
                .header("Content-Type", "text/csv; charset=UTF-8")
                .body(service.exporterCsv());
    }
}
