# Contrat API — B2 Gestion des formations

## 1. Présentation

Projet : Préinscription à l'Université de Yaoundé I  
Module : B2 — Gestion des formations

Ce module permet à l'administrateur de gérer les formations proposées aux candidats lors de leur préinscription.

## 2. Fonctionnalités

- Création d'une formation.
- Consultation des formations actives.
- Consultation de toutes les formations par l'administrateur.
- Recherche d'une formation par identifiant.
- Modification d'une formation.
- Désactivation et réactivation d'une formation.
- Vérification de l'unicité des codes.
- Contrôle des accès selon le rôle de l'utilisateur.

## 3. Routes API

| Méthode | Route | Accès |
|---|---|---|
| POST | /api/formations | ADMIN |
| GET | /api/formations | ADMIN, CANDIDAT |
| GET | /api/formations/toutes | ADMIN |
| GET | /api/formations/{id} | ADMIN, CANDIDAT |
| PUT | /api/formations/{id} | ADMIN |
| PATCH | /api/formations/{id}/desactiver | ADMIN |
| PATCH | /api/formations/{id}/reactiver | ADMIN |

Un candidat peut uniquement consulter les formations actives.

## 4. Création d'une formation

POST /api/formations

Content-Type: application/json

Exemple de requête :

```json
{
    "code": "INFO-L1",
    "nom": "Informatique",
    "niveau": "Licence 1"
}
```

Réponse HTTP 201 :

```json
{
    "id": 1,
    "code": "INFO-L1",
    "nom": "Informatique",
    "niveau": "Licence 1",
    "actif": true
}
```

## 5. Modification d'une formation

PUT /api/formations/1

```json
{
    "code": "INFO-L1",
    "nom": "Informatique générale",
    "niveau": "Licence 1"
}
```

Réponse HTTP 200 : formation mise à jour.

La modification ne change pas automatiquement l'état actif ou inactif de la formation.

## 6. Désactivation et réactivation

PATCH /api/formations/1/desactiver

PATCH /api/formations/1/reactiver

Ces requêtes ne nécessitent pas de corps JSON.

Réponse HTTP 200 : formation mise à jour.

Une formation désactivée reste enregistrée dans la base de données, mais n'est plus proposée aux candidats.

## 7. Règles de validation

| Champ | Règle |
|---|---|
| code | Obligatoire, unique, maximum 20 caractères |
| nom | Obligatoire, maximum 100 caractères |
| niveau | Obligatoire, maximum 50 caractères |
| id | Généré automatiquement |
| actif | Géré par le serveur |

Le code accepte uniquement les lettres non accentuées, les chiffres, les tirets et les underscores.

Il est automatiquement converti en majuscules.

Toute nouvelle formation est active par défaut.

Les champs id et actif sont en lecture seule dans les échanges JSON.

## 8. Authentification et sécurité

L'API utilise le système d'authentification par session développé dans le module A2.

Le client doit :

1. Récupérer un jeton CSRF avec GET /csrf.
2. Se connecter avec POST /connexion.
3. Conserver le cookie de session JSESSIONID.
4. Récupérer un jeton CSRF valide après la connexion.
5. Transmettre ce jeton dans l'en-tête X-XSRF-TOKEN pour les requêtes POST, PUT et PATCH.

La protection CSRF ne doit pas être désactivée.

## 9. Codes HTTP

| Code | Signification |
|---|---|
| 200 | Opération réussie |
| 201 | Formation créée |
| 400 | Données invalides |
| 401 | Authentification nécessaire |
| 403 | Accès interdit ou jeton CSRF invalide |
| 404 | Formation introuvable |
| 409 | Code de formation déjà utilisé |
| 500 | Erreur interne du serveur |

Exemple de réponse pour un doublon :

```json
{
    "horodatage": "2026-12-29T09:00:00Z",
    "statut": 409,
    "erreur": "Conflit",
    "message": "Une formation avec ce code existe déjà."
}
```

## 10. Architecture technique

- Formation.java : entité JPA.
- FormationDTO.java : transfert et validation des données.
- FormationRepository.java : accès à la base de données.
- FormationService.java : règles métier.
- FormationController.java : routes REST.
- FormationDataInitializer.java : données de démonstration.
- FormationIntrouvableException.java : gestion des formations introuvables.
- CodeFormationDejaUtiliseException.java : gestion des doublons.

## 11. Tests automatisés

Le module B2 dispose de 34 tests automatisés :

- FormationServiceTest : 15 tests unitaires.
- FormationApiIntegrationTest : 18 tests d'intégration HTTP.
- FormationConcurrenteTest : 1 test de concurrence.

Commande de validation générale sous Windows :

```powershell
.\mvnw.cmd clean verify
```

Résultat obtenu le 29 décembre 2026 :

```text
Tests run: 71
Failures: 0
Errors: 0
Skipped: 0
BUILD SUCCESS
```

Les tests d'intégration et de concurrence ont été exécutés avec H2.

## 12. Intégrations futures

- Association des formations aux dossiers de préinscription.
- Intégration avec les campagnes de préinscription.
- Connexion aux interfaces administrateur et candidat.
- Validation sur la base MySQL.


## 13. Activation des données de démonstration

Les données de démonstration sont désactivées par défaut.

Pour démarrer l'application avec les formations de démonstration, utiliser le profil Spring `demo` :

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Les formations suivantes sont initialisées si leurs codes n'existent pas déjà :

| Code | Formation | Niveau |
|---|---|---|
| INFO-L1 | Informatique | Licence 1 |
| MATH-L1 | Mathématiques | Licence 1 |
| PHY-L1 | Physique | Licence 1 |
| CHIM-L1 | Chimie | Licence 1 |
| BIO-L1 | Biologie | Licence 1 |

Le profil `demo` est réservé aux démonstrations et aux essais locaux. Il ne doit pas être activé en production.