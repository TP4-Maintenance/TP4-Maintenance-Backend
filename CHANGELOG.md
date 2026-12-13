# Changelog [2.0.1]

### Corrections

- **Incident fermé** : un incident au statut `FERME` ne peut plus être rouvert (`changerStatut`) ni réassigné (`assignerTechnicien`). L'API répond `409` au lieu de `200`.
- **Poste inexistant** : la création et la modification d'un incident vérifient maintenant que le `posteId` existe. L'API répond `404` au lieu d'enregistrer une référence invalide.
- **Création d'un poste avec un état** : `POST /api/postes` accepte `etat: "FONCTIONNEL"` ou `"HORS_SERVICE"` (texte JSON converti en enum) au lieu de répondre `500`.
- **Changement d'état d'un poste** : `PATCH /api/postes/{id}/etat` lit la clé `etat` (et non `statut`), ce qui corrige le `500`.
- **Champs obligatoires manquants** : l'absence de `localId` (création d'un poste), de `etat` (changement d'état d'un poste) ou de `statut` (changement de statut d'un incident) répond `400` au lieu de `500`. Un état ou un statut invalide répond aussi `400`.
- **Suppressions** : un local contenant des postes et un poste lié à des incidents ne peuvent plus être supprimés (`409`), ce qui évite les références orphelines.
- **Commentaires** : un commentaire sans `texte` ou sans `auteur` est refusé (`400`) au lieu d'être enregistré avec des valeurs `null`.
- **Délai cible** : le calcul de `Priorite` se fait en `long` avant l'application du plafond. Une très grande valeur d'heures ne produit plus un délai négatif (dépassement d'`int`).

# Changelog [2.0.0]

### Ajouts

- Tests unitaires pour les réusinages.
- Tests unitaires pour les fichiers : 
  - `IncidentService`,
  - `IncidentController`,
  - `LocalService`, 
  - `LocalController`,
  - `PosteService`,
  - `PosteController`;

### Changements
- Transformation des champs `Etat`, `Priorite` et `Statut` en type enum.
- Remplacement des longues listes de paramètres par un objet DTO de requête dans les routes `/api/incidents/creer` et `/api/incidents/modifier`.
- Création des constantes nommées pour les valeurs de `calculerDelaiCibleHeures`.
- Simplification de `calculerDelaiCibleHeures` et déplacement de la logique vers l'enum `Priorite`.
- Simplification de la fonction `transitionStatut` et délégation des fonctions dans `assignerTechnicien` aux méthodes dédiées.
- Activation de la règle de couverture JaCoCo (minimum 75 % des lignes et 60 % des branches).

# Changelog [1.1.0]

### Ajouts
- Historique des changements de statut.
- Filtres des incidents par priorité, statut, local et dates.
- Export des incidents au format CSV.
- Ajout et consultation des commentaires.
- Tests unitaires et de contrôleur pour les nouvelles fonctionnalités.
- Amélioration de la couverture JaCoCo.

## [1.0.0]

- Version initiale de l'API.

# Changelog [2.0.0]

### Ajouts

- Tests unitaires pour les réusinages.
- Tests unitaires pour les fichiers : 
  - `IncidentService`,
  - `IncidentController`,
  - `LocalService`, 
  - `LocalController`,
  - `PosteService`,
  - `PosteController`;

### Changements
- Transformation des champs `Etat`, `Priorite` et `Statut` en type enum.
- Remplacement des longues listes de paramètres par un objet DTO de requête dans les routes `/api/incidents/creer` et `/api/incidents/modifier`.
- Création des constantes nommées pour les valeurs de `calculerDelaiCibleHeures`.
- Simplification de `calculerDelaiCibleHeures` et déplacement de la logique vers l'enum `Priorite`.
- Simplification de la fonction `transitionStatut` et délégation des fonctions dans `assignerTechnicien` aux méthodes dédiées.
- Activation de la règle de couverture JaCoCo (minimum 75 % des lignes et 60 % des branches).

# Changelog [1.1.0]

### Ajouts
- Historique des changements de statut.
- Filtres des incidents par priorité, statut, local et dates.
- Export des incidents au format CSV.
- Ajout et consultation des commentaires.
- Tests unitaires et de contrôleur pour les nouvelles fonctionnalités.
- Amélioration de la couverture JaCoCo.

## [1.0.0]

- Version initiale de l'API.
