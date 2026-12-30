
<div align="center">

# 🎓 PRÉINSCRIPTION UY1

### Plateforme numérique de préinscription universitaire

**Université de Yaoundé I**  
Faculté des Sciences — Département d'Informatique  
Année académique 2026-2027

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven)
![MySQL](https://img.shields.io/badge/MySQL-Database-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![H2](https://img.shields.io/badge/H2-Database-09476B?style=for-the-badge)
![Scrum](https://img.shields.io/badge/Methodologie-Scrum-7952B3?style=for-the-badge)

![CI](https://github.com/PREINSCRIPTION-UY1-TEAM/preinscription/actions/workflows/ci.yml/badge.svg)

**Projet académique collaboratif — Équipe de 11 membres**

</div>

---

## 📖 1. Présentation du projet

PREINSCRIPTION UY1 est une application web académique
inspirée de la plateforme de préinscription de
l'Université de Yaoundé I.

Elle vise à simplifier et à numériser le processus
de préinscription des candidats à la Faculté des Sciences,
depuis la création du compte jusqu'au traitement
administratif du dossier.

Le projet est développé en équipe selon la méthodologie
agile Scrum, avec une organisation en sprints et en squads.

> Ce projet est réalisé à des fins pédagogiques.
> Il ne constitue pas une plateforme officielle
> de l'Université de Yaoundé I.

---

## 🎯 2. Objectifs du projet

- Permettre aux candidats de créer un compte personnel.
- Sécuriser l'accès à la plateforme.
- Permettre la saisie des informations de préinscription.
- Faciliter le choix des formations disponibles.
- Permettre le dépôt numérique des pièces justificatives.
- Gérer les justificatifs de paiement.
- Permettre le suivi des dossiers de préinscription.
- Faciliter le traitement administratif des dossiers.
- Informer les candidats des décisions administratives.
- Fournir des statistiques aux administrateurs.

---

## 👥 3. Acteurs du système

### Candidat

Le candidat pourra :

- Créer un compte et se connecter.
- Accéder à son espace personnel.
- Remplir son formulaire de préinscription.
- Choisir une formation.
- Déposer ses pièces justificatives.
- Transmettre son justificatif de paiement.
- Soumettre son dossier.
- Consulter l'état de sa préinscription.
- Consulter les décisions administratives.

### Administrateur

L'administrateur pourra :

- Accéder à un espace sécurisé.
- Gérer les campagnes de préinscription.
- Gérer les formations disponibles.
- Consulter les dossiers soumis.
- Vérifier les pièces justificatives.
- Vérifier les justificatifs de paiement.
- Valider ou rejeter les dossiers.
- Préciser les motifs de rejet.
- Consulter les statistiques de préinscription.

---

## 🛠️ 4. Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Java 21 | Langage de programmation principal |
| Spring Boot 4.2.1 | Framework backend |
| Spring MVC | Gestion des requêtes HTTP |
| Spring Data JPA | Accès aux données |
| Hibernate | Mapping objet-relationnel |
| Spring Security | Authentification et autorisation |
| BCrypt | Hachage des mots de passe |
| Thymeleaf | Génération des pages HTML |
| HTML5 | Structure des interfaces |
| CSS3 | Mise en forme des interfaces |
| JavaScript | Interactivité |
| H2 | Base de données de développement et de test |
| MySQL | Base de données persistante prévue |
| Maven | Gestion des dépendances et compilation |
| JUnit 5 | Tests automatisés |
| Mockito | Simulation des dépendances |
| Git | Gestion des versions |
| GitHub | Collaboration |
| GitHub Actions | Intégration continue |

---

## 🏗️ 5. Architecture du projet

L'application repose sur une architecture en couches
afin de séparer les responsabilités et de faciliter
la maintenance du code.

```mermaid
flowchart TD
    A["Utilisateur / Navigateur"]
    B["Interface Thymeleaf"]
    C["Controller"]
    D["Service"]
    E["Repository"]
    F[("Base de données")]

    A --> B
    B --> C
    C --> D
    D --> E
    E --> F
```

### Responsabilités des différentes couches

| Couche | Responsabilité |
|---|---|
| Controller | Réception et traitement des requêtes HTTP |
| Service | Application des règles métier |
| Repository | Communication avec la base de données |
| Entity | Représentation des données persistantes |
| DTO | Transfert et validation des données |
| Security | Authentification et contrôle des accès |
| Config | Configuration des composants Spring |
| Exception | Gestion des erreurs métier |
| Templates | Interfaces utilisateur |

### Structure des fichiers

```text
preinscription/
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── docs/
│   ├── diagrammes/
│   ├── base-de-donnees/
│   └── sprints/
│
├── src/
│   ├── main/
│   │   ├── java/com/universite/preinscription/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── enums/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   ├── service/
│   │   │   ├── util/
│   │   │   └── PreinscriptionApplication.java
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/
│   │       │   ├── js/
│   │       │   └── images/
│   │       │
│   │       ├── templates/
│   │       │   ├── auth/
│   │       │   ├── candidat/
│   │       │   ├── admin/
│   │       │   ├── fragments/
│   │       │   └── error/
│   │       │
│   │       ├── application.properties
│   │       └── application-dev.properties
│   │
│   └── test/
│       ├── java/com/universite/preinscription/
│       │   ├── controller/
│       │   ├── service/
│       │   │   └── UtilisateurServiceTest.java
│       │   ├── repository/
│       │   ├── security/
│       │   ├── PreinscriptionApplicationTests.java
│       │   └── integration/
│       │       ├── InscriptionIntegrationTest.java
│       │       └── InscriptionConcurrenteTest.java
│       │
│       └── resources/
│           └── application.properties
│
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

---

## 📋 6. Organisation du projet avec Scrum

Le projet est réalisé par une équipe de 11 membres
répartis en cinq squads.

### Répartition des squads

| Squad | Domaine de responsabilité | Effectif |
|---|---|---:|
| A | Utilisateurs et authentification | 2 |
| B | Campagnes, formations et dossiers | 3 |
| C | Documents et paiements | 2 |
| D | Interfaces utilisateur et design | 2 |
| E | Conception, tests et documentation | 2 |
| **Total** | | **11** |

### Sprint 1 — Fondations de l'application

Objectifs :

- Configuration du projet Spring Boot.
- Mise en place de l'architecture commune.
- Configuration des bases de données.
- Gestion des utilisateurs.
- Authentification et autorisation.
- Gestion des campagnes de préinscription.
- Gestion des formations.
- Création des dossiers brouillons.
- Mise en place des tableaux de bord.
- Configuration des tests automatiques.

### Sprint 2 — Processus de préinscription

Objectifs :

- Formulaire de préinscription.
- Informations personnelles du candidat.
- Informations de filiation.
- Informations académiques et diplômes.
- Choix de la formation.
- Dépôt des pièces justificatives.
- Transmission des justificatifs de paiement.
- Soumission des dossiers.
- Génération des codes de suivi.

### Sprint 3 — Administration et finalisation

Objectifs :

- Consultation administrative des dossiers.
- Vérification des documents.
- Vérification des justificatifs de paiement.
- Validation et rejet des dossiers.
- Gestion des motifs de rejet.
- Communication des décisions aux candidats.
- Statistiques administratives.
- Tests fonctionnels et de sécurité.
- Finalisation de la documentation.

La génération d'une attestation de préinscription
pourra être ajoutée après validation des exigences.

---

## 📊 7. État d'avancement

### Sprint 1

- [x] Initialisation du projet Spring Boot
- [x] Création du dépôt GitHub
- [x] Organisation de l'architecture commune
- [x] Configuration de H2
- [x] Configuration du profil MySQL
- [x] Configuration de GitHub Actions
- [x] Implémentation de la gestion des utilisateurs (A1)
- [x] Validation des données d'inscription (A1)
- [x] Hachage des mots de passe avec BCrypt (A1)
- [x] Tests unitaires du service utilisateur (A1)
- [x] Tests d'intégration H2 (A1)
- [x] Protection contre les inscriptions concurrentes (A1)
- [ ] Revue et fusion du travail A1
- [ ] Intégration de l'authentification (A2)
- [ ] Gestion des campagnes (B1)
- [ ] Gestion des formations (B2)
- [ ] Gestion des dossiers (B3)
- [ ] Fondations de la gestion documentaire (C1)
- [ ] Fondations de la gestion des paiements (C2)
- [ ] Interfaces publiques (D1)
- [ ] Tableaux de bord (D2)
- [ ] Documentation de conception (E1)
- [ ] Validation générale du Sprint 1 (E2)

> Les éléments cochés pour A1 correspondent au travail
> implémenté et testé sur la branche
> feature/US-user-management.
> Les autres squads actualiseront leurs états d'avancement.

---

## 🔐 8. Module de gestion des utilisateurs — Squad A1

### Fonctionnalités implémentées

- Création des comptes candidats.
- Validation des informations d'inscription.
- Vérification de l'unicité des adresses email.
- Normalisation des adresses email.
- Vérification de la confirmation du mot de passe.
- Hachage sécurisé avec BCrypt.
- Attribution automatique du rôle CANDIDAT.
- Activation du compte.
- Recherche des utilisateurs.
- Gestion des exceptions métier.
- Protection contre les inscriptions concurrentes.

### Fichiers principaux

| Fichier | Responsabilité |
|---|---|
| Role.java | Définition des rôles |
| Utilisateur.java | Entité JPA représentant un utilisateur |
| UtilisateurRepository.java | Accès aux données utilisateurs |
| InscriptionDTO.java | Validation des données du formulaire |
| EmailDejaUtiliseException.java | Gestion des emails déjà utilisés |
| PasswordConfig.java | Configuration du hachage BCrypt |
| UtilisateurService.java | Gestion des règles métier |

### Modèle de données

```mermaid
classDiagram
    class Utilisateur {
        -Long id
        -String nom
        -String prenom
        -String email
        -String motDePasse
        -String telephone
        -Role role
        -boolean actif
        -LocalDateTime dateCreation
    }

    class Role {
        <<enumeration>>
        CANDIDAT
        ADMIN
    }

    Utilisateur --> Role
```

### Processus de création d'un compte

```mermaid
flowchart TD
    A["Données du formulaire"]
    B["Validation du DTO"]
    C["Normalisation de l'email"]
    D{"Email déjà utilisé ?"}
    E["Refus de l'inscription"]
    F{"Mots de passe valides ?"}
    G["Hachage BCrypt"]
    H["Attribution du rôle CANDIDAT"]
    I[("Enregistrement en BDD")]
    J["Compte créé"]
    K{"Résultat de l’insertion"}
    L["Autre erreur de persistance"]

    A --> B
    B --> C
    C --> D
    D -- Oui --> E
    D -- Non --> F
    F -- Non --> E
    F -- Oui --> G
    G --> H
    H --> I
    I --> K
    K -- Doublon email --> E
    K -- Succès --> J
    K -- Autre erreur --> L
```

### Protection contre les inscriptions concurrentes

Le service utilisateur dispose de deux niveaux de protection :

- Vérification préalable de l'existence de l'adresse email.
- Contrainte SQL UNIQUE nommée `uk_utilisateurs_email`.

Lorsque deux inscriptions utilisent simultanément la même adresse
email, la contrainte SQL empêche la création de deux comptes.

La violation de cette contrainte est transformée en une exception
métier `EmailDejaUtiliseException`, dont la cause technique est conservée.
Les autres erreurs de persistance ne sont pas masquées.

Cette protection a été validée avec H2 par un test d'intégration
utilisant deux threads et deux transactions indépendantes.
La validation sur une instance MySQL réelle reste à effectuer.

### Contrat d'intégration avec le Squad A2

Le service UtilisateurService expose les méthodes suivantes :

```java
Utilisateur inscrire(InscriptionDTO dto);

Optional<Utilisateur> rechercherParEmail(String email);

boolean existeParEmail(String email);

Optional<Utilisateur> rechercherParId(Long id);
```

Le bean PasswordEncoder est déclaré dans PasswordConfig.java.

Il doit être réutilisé par le système d'authentification.
Il ne doit pas être déclaré une deuxième fois dans
SecurityConfig.java.

Les rôles disponibles sont :

- CANDIDAT
- ADMIN

Les données du formulaire d'inscription sont :

| Champ | Type |
|---|---|
| nom | String |
| prenom | String |
| email | String |
| telephone | String |
| motDePasse | String |
| confirmationMotDePasse | String |

Le rôle ne doit jamais être fourni par le formulaire public.

---

## 🚀 9. Installation du projet

### Prérequis

- Java JDK 21
- Git
- Un environnement de développement :
  - Visual Studio Code
  - IntelliJ IDEA
  - Eclipse

Maven est fourni par le Maven Wrapper du projet.

### Vérification des installations

```bash
java -version
git --version
```

### Clonage du dépôt

```bash
git clone https://github.com/PREINSCRIPTION-UY1-TEAM/preinscription.git

cd preinscription
```

Le dépôt étant privé, il est nécessaire d'avoir
accepté l'invitation GitHub et de disposer
des autorisations appropriées.

### Ouverture avec Visual Studio Code

```bash
code .
```

### Démarrage sous Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Démarrage sous Linux ou macOS

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

Le serveur est accessible à l'adresse :

http://localhost:8080

> Les interfaces et l'authentification personnalisée
> seront disponibles progressivement au cours du Sprint 1.
> En attendant, Spring Security utilise sa configuration
> de développement par défaut.

---

## 🗄️ 10. Configuration des bases de données

### H2 — Développement

La configuration par défaut utilise une base H2 en mémoire.

Aucune installation supplémentaire n'est nécessaire.

```properties
spring.datasource.url=jdbc:h2:mem:preinscription
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
```

Les données sont perdues lorsque l'application s'arrête.

### MySQL — Profil dev

Pour utiliser MySQL, créer une base de données :

```sql
CREATE DATABASE preinscription
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

Configurer ensuite les variables d'environnement.

Sous Windows PowerShell :

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/preinscription"
$env:DB_USERNAME="votre_utilisateur"
$env:DB_PASSWORD="votre_mot_de_passe"

.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Sous Linux ou macOS :

```bash
export DB_URL="jdbc:mysql://localhost:3306/preinscription"
export DB_USERNAME="votre_utilisateur"
export DB_PASSWORD="votre_mot_de_passe"

./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Les véritables identifiants de connexion ne doivent
jamais être publiés sur GitHub.

La configuration MySQL est disponible,
mais reste à valider sur une instance réelle.

### Base de données de test

Les tests utilisent une base H2 indépendante :

```properties
spring.datasource.url=jdbc:h2:mem:preinscription_test
spring.jpa.hibernate.ddl-auto=create-drop
```

Cette séparation évite de modifier les données
de développement pendant les tests.

---

## 🧪 11. Tests automatisés

Le projet utilise JUnit 5, Mockito et Spring Boot Test.

### Exécuter les tests sous Windows

```powershell
.\mvnw.cmd clean test
```

### Exécuter les tests sous Linux ou macOS

```bash
./mvnw clean test
```

### Résultats du module A1

Dernière validation locale : 27 décembre 2026.

| Classe de test | Tests réussis |
|---|---:|
| PreinscriptionApplicationTests | 1/1 |
| UtilisateurServiceTest | 13/13 |
| InscriptionIntegrationTest | 5/5 |
| InscriptionConcurrenteTest | 1/1 |
| **Total** | **20/20** |

```text
Tests run: 20
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

Les tests vérifient notamment :

- La création d'un compte candidat.
- Le refus des emails déjà utilisés.
- La validation des mots de passe.
- La normalisation des adresses email.
- Le hachage BCrypt.
- La recherche des utilisateurs.
- La persistance réelle dans H2.
- La validation des contraintes du DTO.
- La reconnaissance des violations de la contrainte email.
- La conservation des autres erreurs de persistance.
- Le refus d'une inscription concurrente avec le même email.

La vérification complète avec `clean verify` a réussi et le fichier JAR
a été généré. MySQL et l'authentification complète restent à vérifier.

---

## ⚙️ 12. Intégration continue — GitHub Actions

Le workflow d'intégration continue est disponible dans :

```text
.github/workflows/ci.yml
```

Il est déclenché lors :

- D'un push sur la branche main.
- D'une Pull Request vers la branche main.

Le workflow réalise automatiquement :

1. La récupération du code source.
2. L'installation de Java 21.
3. La préparation du Maven Wrapper.
4. La compilation du projet.
5. L'exécution des tests.
6. La vérification du build.

Commande utilisée :

```bash
./mvnw -B clean verify
```

Une Pull Request ne doit être fusionnée qu'après
la réussite des vérifications automatiques
et la relecture du code.

Cette règle doit être respectée manuellement tant que
la protection de main n'est pas effectivement imposée
par l'abonnement GitHub de l'organisation.

---

## 🌿 13. Organisation des branches Git

### Branche principale

```text
main
```

La branche main contient le code commun validé.

Aucun développement individuel ne doit être effectué
directement sur cette branche.

### Branches de développement

| Membre | Branche prévue |
|---|---|
| A1 | feature/US-user-management |
| A2 | feature/US-authentication |
| B1 | feature/US-campaign-management |
| B2 | feature/US-formation-management |
| B3 | feature/US-dossier-management |
| C1 | feature/US-document-management |
| C2 | feature/US-payment-management |
| D1 | feature/US-public-interface |
| D2 | feature/US-dashboards |
| E1 | docs/US-conception |
| E2 | test/US-sprint-1-validation |

### Processus de contribution

```mermaid
flowchart TD
    A["main"]
    B["Branche individuelle"]
    C["Développement"]
    D["Tests locaux"]
    E["Commit et Push"]
    F["Pull Request"]
    G["GitHub Actions"]
    H["Relecture du code"]
    I["Fusion dans main"]

    A --> B
    B --> C
    C --> D
    D --> E
    E --> F
    F --> G
    G --> H
    H --> I
```

### Création d'une branche

```bash
git switch main
git pull origin main

git switch -c feature/nom-fonctionnalite

git push -u origin feature/nom-fonctionnalite
```

### Synchronisation avec main

Depuis sa branche individuelle :

```bash
git fetch origin
git merge origin/main
```

### Publication du travail

```bash
git status
git add chemin/du/fichier
git commit -m "feat: description de la fonctionnalite"
git push
```

---

## 📝 14. Convention des commits

| Préfixe | Signification |
|---|---|
| feat | Nouvelle fonctionnalité |
| fix | Correction d'un problème |
| docs | Modification de la documentation |
| test | Ajout ou modification de tests |
| refactor | Réorganisation du code |
| style | Modification de la présentation |
| chore | Maintenance et configuration |
| ci | Intégration continue |

Exemples :

```text
feat: add user registration service
fix: correct email validation
docs: update project README
test: add registration integration tests
ci: configure automated build
```

---

## 📐 15. Règles de développement

Chaque membre de l'équipe doit :

- Respecter l'architecture commune du projet.
- Travailler sur sa branche individuelle.
- Utiliser des noms de classes et de méthodes explicites.
- Commenter les classes et les méthodes importantes.
- Utiliser JavaDoc pour documenter les composants métier.
- Respecter les responsabilités des différentes couches.
- Tester les fonctionnalités développées.
- Réaliser des commits réguliers et explicites.
- Synchroniser régulièrement sa branche avec main.
- Soumettre son travail par Pull Request.
- Ne jamais publier de mots de passe ou de données sensibles.
- Communiquer avec les autres squads en cas de dépendance.

---

## 📚 16. Documentation

Les documents de conception et de suivi du projet
seront disponibles dans le dossier docs/.

```text
docs/
├── diagrammes/
├── base-de-donnees/
└── sprints/
```

Documents prévus :

- Cahier des charges.
- Product Backlog.
- Sprint Backlogs.
- Diagrammes de cas d'utilisation.
- Diagrammes de classes.
- Diagrammes de séquence.
- Modèle conceptuel de données.
- Modèle logique de données.
- Rapports de tests.
- Documentation technique.
- Guide utilisateur.

### Ressources techniques

- [Documentation Java](https://docs.oracle.com/en/java/)
- [Documentation Spring Boot](https://docs.spring.io/spring-boot/4.2.1/reference/)
- [Spring Boot Maven Plugin](https://docs.spring.io/spring-boot/4.2.1/maven-plugin)
- [Spring Security](https://docs.spring.io/spring-security/reference/)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/)
- [Thymeleaf](https://www.thymeleaf.org/documentation.html)
- [Apache Maven](https://maven.apache.org/guides/index.html)
- [MySQL](https://dev.mysql.com/doc/)
- [JUnit](https://junit.org/)
- [Mockito](https://site.mockito.org/)
- [Git](https://git-scm.com/doc)
- [GitHub Actions](https://docs.github.com/en/actions)
- [Spring Guides](https://spring.io/guides)

---

## 👨‍💻 17. Équipe de développement

| Membre | Responsabilité |
|---|---|
| A1 | Gestion des utilisateurs |
| A2 | Authentification et sécurité |
| B1 | Gestion des campagnes |
| B2 | Gestion des formations |
| B3 | Gestion des dossiers |
| C1 | Gestion des documents |
| C2 | Gestion des paiements |
| D1 | Interfaces publiques |
| D2 | Tableaux de bord |
| E1 | Conception et documentation |
| E2 | Tests et validation |

Organisation GitHub :

[PREINSCRIPTION-UY1-TEAM](https://github.com/PREINSCRIPTION-UY1-TEAM)

---

<div align="center">

### Université de Yaoundé I

**Faculté des Sciences — Département d'Informatique**

Projet académique collaboratif — 2026-2027

Développé avec Java, Spring Boot et la méthodologie Scrum.

</div>
