# incidents-labo-api — Backend

L'API est déployée à l'adresse suivante : https://itlab-tp.northcentralus.cloudapp.azure.com/api

> Exemple : `https://itlab-tp.northcentralus.cloudapp.azure.com/api/incidents`

API REST de signalement et de suivi des incidents sur les postes informatiques des locaux du Cégep.

## Démarrer le projet

```bash
./mvnw spring-boot:run
```

L'API démarre sur `http://localhost:8080`. La documentation interactive Swagger est disponible à
`http://localhost:8080/swagger-ui.html`.

## Lancer les tests

```bash
./mvnw test
```

## Architecture (packages)

| Package | Rôle |
|---|---|
| `model` | Entités du domaine (`Local`, `Poste`, `Incident`) |
| `repository` | Accès aux données, en mémoire (`Map`), avec données d'exemple préchargées |
| `service` | Logique métier et règles de validation |
| `controller` | Points d'entrée REST (`@RestController`) |
| `common` | Classes utilisées par d'autres fichiers (`Etat`, `Priorite`, `Statut`) |
| `common/request` | Validation du format des requêtes HTTP (`IncidentRequest`) |
| `exception` | Exceptions métier et gestion centralisée des erreurs (`@RestControllerAdvice`) |

## Points d'entrée (endpoints) principaux

| Méthode | URL | Description |
|---|---|---|
| GET | `/api/locaux` | Liste des locaux |
| GET | `/api/locaux/{id}` | Détail d'un local |
| POST | `/api/locaux` | Créer un local |
| PUT | `/api/locaux/{id}` | Modifier un local |
| DELETE | `/api/locaux/{id}` | Supprimer un local |
| GET | `/api/postes?localId=` | Liste des postes (filtre optionnel par local) |
| GET | `/api/postes/{id}` | Détail d'un poste |
| POST | `/api/postes` | Créer un poste |
| PATCH | `/api/postes/{id}/etat` | Changer l'état d'un poste |
| DELETE | `/api/postes/{id}` | Supprimer un poste |
| GET | `/api/incidents` | Liste des incidents |
| GET | `/api/incidents/{id}` | Détail d'un incident |
| POST | `/api/incidents` | Signaler un incident |
| PUT | `/api/incidents/{id}` | Modifier un incident |
| PATCH | `/api/incidents/{id}/statut` | Changer le statut d'un incident |
| PATCH | `/api/incidents/{id}/assigner` | Assigner un technicien |
| DELETE | `/api/incidents/{id}` | Supprimer un incident |
| GET | `/api/incidents/export` | Télécharger les incidents en CSV |
| GET | `/api/incidents/{id}/historique` | Consulter l'historique des statuts |
| GET | `/api/incidents/{id}/commentaires` | Consulter les commentaires |
| POST | `/api/incidents/{id}/commentaires` | Ajouter un commentaire |
| GET | `/api/incidents?priorite=&statut=&localId=&dateDebut=&dateFin=` | Filtrer les incidents |


## Fonctionnalités ajoutées

- Historique : conservation des changements de statut avec horodatage.
- Filtres : recherche des incidents par priorité, statut, local et dates.
- Export CSV : téléchargement de la liste des incidents.
- Commentaires : ajout et consultation des commentaires de suivi.

## Bogues corrigés

Huit bogues du code hérité ont été reproduits avec un test qui échoue, puis corrigés (version `v2.0.1`).

| # | Bogue | Comportement avant | Comportement après | Où |
|---|---|---|---|---|
| 1 | Incident fermé modifiable | Un incident `FERME` pouvait être rouvert (`PATCH /statut`) ou réassigné (`PATCH /assigner`) : réponse `200` | Un incident `FERME` est immuable : réponse `409` | `IncidentService` : `changerStatut()`, `assignerTechnicien()` |
| 2 | Poste inexistant accepté | `posteId: 99999` acceptée à la création (`201`) et à la modification (`200`) | Le poste doit exister : réponse `404` | `IncidentService` : `valider()` |
| 3 | Création d'un poste avec un état | `POST /api/postes` avec `etat: "FONCTIONNEL"` : `500` (cast d'un texte JSON en enum) | L'état est converti et validé; valeur absente = `FONCTIONNEL`, valeur invalide = `400` | `PosteController` : `creer()`, `lireEtat()` |
| 4 | Changement d'état d'un poste | `PATCH /api/postes/{id}/etat` cherchait la clé `statut` au lieu de `etat` : `500` | La clé `etat` est lue correctement | `PosteController` : `changerEtat()` |
| 5 | Références orphelines | La suppression d'un local avec des postes, ou d'un poste lié à un incident, répondait `204` et laissait des identifiants invalides | La suppression est refusée : réponse `409` | `LocalService`, `PosteService` : `supprimer()` |
| 6 | Champs obligatoires manquants | `localId` absent (création d'un poste) ou `statut` absent (changement de statut) : `500` (NPE) | Réponse `400` avec un message clair | `PosteController`, `IncidentController` |
| 7 | Commentaire vide | `POST /commentaires` avec `{}` : `201`, commentaire enregistré avec `texte` et `auteur` à `null` | `texte` et `auteur` sont obligatoires : réponse `400` | `IncidentService` : `ajouterCommentaire()` |
| 8 | Dépassement d'entier | Le délai cible d'une priorité haute avec un très grand nombre d'heures devenait négatif (`heures * 2` dépassait la capacité d'un `int` avant le plafond de 4 h) | Le calcul se fait en `long` avant le plafond | `Priorite` : `delaiCible()` |

Chaque bogue est couvert par au moins un test (`IncidentServiceTest`, `IncidentControllerTest`, `PosteControllerTest`, `LocalServiceTest`, `PosteServiceTest`, `PrioriteTest`).

## Code smells réusinés

Le comportement de l'API est préservé; les tests existants servent de filet de sécurité.

| Smell | Réusinage |
|---|---|
| Primitive Obsession | `Etat`, `Priorite` et `Statut` transformés en `enum` au lieu de chaînes de caractères |
| Long Parameter List | Les longues listes de paramètres des routes de création et de modification d'incident sont remplacées par un objet DTO (`IncidentRequest`) |
| Magic Numbers | Les valeurs de `calculerDelaiCibleHeures` sont extraites dans des constantes nommées (`PlafondDelai`) |
| Long Method / logique conditionnelle | `calculerDelaiCibleHeures` simplifiée, sa logique déplacée dans l'enum `Priorite` |
| Long Method | `transitionStatut` simplifiée; `assignerTechnicien` délègue à des méthodes dédiées |

## Justification SemVer

Le projet passe de la version `v1.0.0` à `v1.1.0` (MINOR), car de nouvelles fonctionnalités ont été ajoutées sans introduire de changements incompatibles avec l'API existante.

Le projet passe de la version `v1.1.0` à `v2.0.0` (MAJOR), car le nouveau contrat d'API introduit des changements incompatibles avec l'API existante.

Les corrections de bogues faites ensuite font passer le projet de `v2.0.0` à `v2.0.1` (PATCH), car elles corrigent des comportements incorrects sans ajouter de fonctionnalité ni modifier le contrat d'API (voir `CHANGELOG.md`).

## État du build

![Build](https://github.com/KevinEJean/TP4-Maintenance-Backend/actions/workflows/pipeline-ci.yml/badge.svg)

## Modèle de données

Voir `ENONCE_PROJET.md` à la racine du projet pour le détail du modèle `Local` / `Poste` / `Incident`
et le backlog de fonctionnalités à implémenter.
