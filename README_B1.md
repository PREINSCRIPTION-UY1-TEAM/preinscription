# B1 — Gestion des campagnes de préinscription

## 1. Présentation

Projet : Système de préinscription universitaire
Université de Yaoundé I — Faculté des Sciences
Année académique : 2026-2027

Le module B1 permet aux administrateurs de gérer les
campagnes de préinscription et aux candidats de consulter
la campagne actuellement active.

## 2. Fonctionnalités

### Administrateur

- Créer une campagne.
- Consulter toutes les campagnes.
- Consulter une campagne précise.
- Modifier une campagne.
- Ouvrir une campagne.
- Fermer une campagne.
- Remplacer automatiquement une campagne ouverte.

### Candidat

- Consulter la campagne active.
- Connaître la période de préinscription.

## 3. Technologies utilisées

- Java 21
- Spring Boot
- Spring Data JPA
- Spring Security
- Hibernate
- Jakarta Validation
- H2
- Maven
- JUnit 5
- Mockito
- MockMvc

## 4. Architecture du module

Le module respecte une architecture en couches.

    Requête HTTP
         |
    Controller
         |
      Service
         |
    Repository
         |
    Base de données

### Principales classes

| Classe | Responsabilité |
|---|---|
| Campagne | Entité persistante |
| StatutCampagne | États possibles |
| CampagneDTO | Validation des données entrantes |
| CampagneRepository | Accès à la base |
| CampagneService | Règles métier |
| CampagneController | API administrative |
| CampagneCandidatController | API candidat |
| CampagneExceptionHandler | Gestion des erreurs HTTP |
| CampagneInexistanteException | Campagne introuvable |
| CampagneOuvertureConcurrenteException | Conflit d'ouverture |

## 5. Cycle de vie d'une campagne

Une campagne possède trois états :

- BROUILLON : campagne créée mais non ouverte.
- OUVERTE : campagne ouverte aux préinscriptions
  pendant sa période de validité.
- FERMEE : campagne définitivement clôturée.

Transitions autorisées :

    BROUILLON
        |
        | Ouverture
        v
     OUVERTE
        |
        | Fermeture
        v
     FERMEE

Une campagne fermée ne peut pas être rouverte.

## 6. Règles métier

1. Le libellé est obligatoire.
2. Le libellé contient au maximum 150 caractères.
3. L'année académique respecte le format AAAA-AAAA.
4. Les deux années académiques sont consécutives.
5. Les dates de début et de fin sont obligatoires.
6. La date de début précède la date de fin.
7. Toute nouvelle campagne commence en BROUILLON.
8. Une campagne future ne peut pas être ouverte.
9. Une campagne expirée ne peut pas être ouverte.
10. Une seule campagne peut être ouverte à la fois.
11. Ouvrir une nouvelle campagne ferme l'ancienne.
12. Une campagne fermée ne peut plus être modifiée.
13. Une campagne fermée ne peut pas être rouverte.
14. Une campagne en brouillon ne peut pas être
    directement fermée.
15. Une campagne ouverte doit conserver une période
    incluant la date du jour.
16. Les dates limites sont incluses dans la période
    de validité.

Les dates métier utilisent le fuseau Africa/Douala.

Une campagne dont la date de fin est dépassée
n'est plus considérée comme active, même si son
statut enregistré reste OUVERTE.

## 7. Routes API

### Routes administratives

Toutes ces routes nécessitent le rôle ADMIN.

| Méthode | Route | Description |
|---|---|---|
| GET | /admin/campagnes | Lister les campagnes |
| GET | /admin/campagnes/{id} | Consulter une campagne |
| POST | /admin/campagnes | Créer une campagne |
| POST | /admin/campagnes/{id}/modifier | Modifier |
| POST | /admin/campagnes/{id}/ouvrir | Ouvrir |
| POST | /admin/campagnes/{id}/fermer | Fermer |

### Route candidat

Cette route nécessite le rôle CANDIDAT.

| Méthode | Route | Description |
|---|---|---|
| GET | /candidat/campagnes/active | Campagne active |

En l'absence de campagne active, cette route
retourne HTTP 404.

## 8. Exemple de création

Requête :

    POST /admin/campagnes
    Content-Type: application/json

Corps JSON :

```json
{
    "libelle": "Préinscription Faculté des Sciences",
    "anneeAcademique": "2026-2027",
    "dateDebut": "2026-12-01",
    "dateFin": "2027-01-31"
}
```

Réponse HTTP 201 Created.

Exemple de réponse JSON :

```json
{
    "id": 1,
    "libelle": "Préinscription Faculté des Sciences",
    "anneeAcademique": "2026-2027",
    "dateDebut": "2026-12-01",
    "dateFin": "2027-01-31",
    "statut": "BROUILLON",
    "dateCreation": "2026-12-29T12:00:00",
    "dateModification": "2026-12-29T12:00:00",
    "version": 0
}
```

Les identifiants, horodatages et versions sont
générés automatiquement.

Les dates ci-dessus sont illustratives et doivent
être adaptées à la période réelle de préinscription.

## 9. Codes HTTP

| Code | Signification |
|---|---|
| 200 | Opération réussie |
| 201 | Campagne créée |
| 400 | Données invalides |
| 401 | Authentification requise |
| 403 | Accès interdit ou jeton CSRF invalide |
| 404 | Campagne introuvable ou aucune campagne active |
| 409 | Conflit métier ou concurrent contrôlé |

## 10. Sécurité

Le module utilise la configuration Spring Security
du projet.

Les routes administratives sont réservées aux
administrateurs.

Les routes candidat sont réservées aux candidats.

Les opérations POST nécessitent un jeton CSRF valide.

Le frontend doit :

1. Récupérer le jeton depuis GET /csrf.
2. Conserver les cookies de session.
3. Authentifier l'utilisateur via POST /connexion.
4. Récupérer un nouveau jeton après la connexion.
5. Transmettre le jeton dans les requêtes POST,
   avec le nom d'en-tête fourni par GET /csrf.

## 11. Protection contre la concurrence

Trois mécanismes complémentaires sont utilisés.

### Verrouillage optimiste

L'annotation @Version empêche une ancienne version
d'une entité d'écraser une modification concurrente.

### Verrouillage pessimiste

Le verrou PESSIMISTIC_WRITE protège les lignes
sélectionnées lors d'une ouverture de campagne.

### Contrainte d'unicité SQL

La colonne interne cle_ouverture contient :

- 1 pour une campagne OUVERTE.
- NULL pour les autres campagnes.

La contrainte uk_campagnes_cle_ouverture interdit
deux valeurs identiques à 1.

La clé est synchronisée automatiquement par JPA.

La fermeture de l'ancienne campagne est transmise
à la base avant l'ouverture de la nouvelle grâce
à flush().

Les opérations appartiennent à une même transaction.

## 12. Tests

### Tests unitaires

CampagneServiceTest : 24 tests.

Vérification des règles métier, des validations,
des changements de statut et des consultations.

### Tests d'intégration HTTP

CampagneApiIntegrationTest : 22 tests.

Vérification des routes, des rôles, du CSRF,
des réponses HTTP et de la persistance.

### Tests de persistance et de concurrence

CampagneConcurrenteTest : 8 tests.

Vérification de la contrainte d'unicité,
du verrouillage optimiste et des ouvertures
concurrentes.

### Bilan

- Tests spécifiques au module B1 : 54.
- Tests globaux sur la branche : 91.
- Échecs : 0.
- Erreurs : 0.
- Tests ignorés : 0.

Dernière vérification globale : 29 décembre 2026.

## 13. Exécution des tests

Sous Windows :

```powershell
.\mvnw.cmd clean verify
```

Sous Linux :

```bash
./mvnw clean verify
```

Tests spécifiques au module :

```powershell
.\mvnw.cmd "-Dtest=CampagneServiceTest,CampagneApiIntegrationTest,CampagneConcurrenteTest" test
```

## 14. Intégration avec les autres modules

### B2 — Gestion des formations

Les formations pourront être associées aux campagnes
selon les règles retenues par l'équipe.

### B3 — Gestion des dossiers

Avant d'autoriser une préinscription, le module B3
devra vérifier l'existence d'une campagne active.

Le service B1 fournit notamment :

- rechercherCampagneActive()
- rechercherCampagne(Long id)
- estOuverte(Long id)

### Frontend

Le frontend doit utiliser les routes REST documentées
et ne doit pas modifier directement la base de données.

## 15. Limites et améliorations futures

- Intégration avec les interfaces administratives.
- Intégration complète avec B2 et B3.
- Vérification des transactions sur MySQL.
- Migration des données si une ancienne base existe.
- Vérification de la version envoyée par le frontend
  pour détecter les formulaires obsolètes.
- Test forcé du rollback après fermeture de
  l'ancienne campagne.
- Protection complémentaire contre les écritures SQL
  directes contournant les mécanismes JPA.

Les tests actuels utilisent H2 et ne constituent
pas une validation complète sur MySQL.

## 16. Branche Git

feature/US-campaign-management

Le module doit être soumis à une revue de code
avant sa fusion dans main.