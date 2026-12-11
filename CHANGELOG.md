# Changelog [2.0.1]
- Corrigé 8 bogues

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
