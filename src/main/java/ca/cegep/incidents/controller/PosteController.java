package ca.cegep.incidents.controller;

import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.common.Etat;
import ca.cegep.incidents.service.PosteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** CONTRÔLEUR REST : gestion des postes informatiques. */
@RestController
@RequestMapping("/api/postes")
public class PosteController {

    private final PosteService service;

    public PosteController(PosteService service) {
        this.service = service;
    }

    @GetMapping
    public List<Poste> lister(@RequestParam(required = false) Long localId) {
        if (localId != null) {
            return service.listerParLocal(localId);
        }
        return service.lister();
    }

    @GetMapping("/{id}")
    public Poste trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Poste creer(@RequestBody Map<String, Object> corps) {
        String numero = (String) corps.get("numero");
        Object localIdBrut = corps.get("localId");

        if (localIdBrut == null) {
            throw new IllegalArgumentException("Le localId est obligatoire");
        }
        Long localId;
        try {
            localId = Long.valueOf(localIdBrut.toString());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Le localId doit être un nombre");
        }

        Etat etat = lireEtat(corps.get("etat"), Etat.FONCTIONNEL);
        return service.creer(numero, etat, localId);
    }

    @PatchMapping("/{id}/etat")
    public Poste changerEtat(@PathVariable Long id, @RequestBody Map<String, String> corps) {
        Etat etat = lireEtat(corps.get("etat"), null);
        if (etat == null) {
            throw new IllegalArgumentException("L'état est obligatoire");
        }
        return service.changerEtat(id, etat);
    }

    private Etat lireEtat(Object brut, Etat parDefaut){
        if (brut == null) return parDefaut;
        try {
            return Etat.valueOf(brut.toString().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("État invalide : " + brut);
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
