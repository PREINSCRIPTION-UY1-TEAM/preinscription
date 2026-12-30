# Conception et Donnees - Squad E (Sprint 1)

## 1. Entites et attributs reels (constates dans src/main/java)

### Utilisateur (table : utilisateurs)
- id : Long (PK, AUTO_INCREMENT)
- nom : String (NOT NULL, length 100)
- prenom : String (NOT NULL, length 100)
- email : String (NOT NULL, length 254, contrainte UNIQUE uk_utilisateurs_email)
- motDePasse : String (NOT NULL, length 255, hache BCrypt)
- telephone : String (NOT NULL, length 20)
- role : Role ENUM STRING (NOT NULL, length 20, defaut CANDIDAT)
- actif : boolean (NOT NULL, defaut true)
- dateCreation : LocalDateTime (NOT NULL, updatable = false)

### DossierPreinscription (table : dossiers_preinscription)
- id : Long (PK, AUTO_INCREMENT)
- Note d'audit : entite pivot minimaliste en Sprint 1 ; les attributs metier et la FK vers utilisateurs seront ajoutes par les taches B1/B2/B3.

### Document (table : documents)
- id : Long (PK, AUTO_INCREMENT)
- dossier : DossierPreinscription (ManyToOne LAZY, NOT NULL, FK dossier_id)
- type : TypeDocument ENUM STRING (NOT NULL, length 30) : ACTE_NAISSANCE, DIPLOME, RELEVE_NOTES, PHOTO_IDENTITE, AUTRE
- nomOriginal : String (NOT NULL, length 255)
- cheminStockage : String (NOT NULL, length 500, genere via UUID dans documents/)
- typeMime : String (NOT NULL, length 100 ; autorises : application/pdf, image/jpeg, image/png)
- taille : Long (NOT NULL ; max 10 Mo via DocumentService.TAILLE_MAX_DOCUMENT)
- dateDepot : LocalDateTime (NOT NULL, updatable = false)
- statut : StatutDocument ENUM STRING (NOT NULL, length 20, defaut EN_ATTENTE) : EN_ATTENTE, VALIDE, REJETE

## 2. Relations et cardinalites
- Implementee dans le code : DossierPreinscription (1,1) -- (0,N) Document (ManyToOne obligatoire via dossier_id).
- Prevues (non encore codees dans DossierPreinscription) :
  - Utilisateur (1,1) -- (0,N) DossierPreinscription
  - Cibles Sprints suivants : Campagne, Formation (B1/B2), Paiement (C2).

## 3. Regles metier verifiees dans les services
- UtilisateurService (A1) : normalisation de l'email, verification d'unicite, controle de confirmation et limite BCrypt, hachage via PasswordEncoder.
- DocumentService (C1) : controle strict du dossier_id, filtrage MIME (pdf, jpeg, png), taille maximale 10 Mo, generation automatique du cheminStockage.

## 4. Diagrammes prevus dans la repartition (E1)
- Diagramme de classes reel : docs/diagrammes/classes-sprint-1.md

### Formation (table : formations) - B2 (PR #11)

- id : Long (PK, AUTO_INCREMENT)

- code : String (NOT NULL, length 20, contrainte UNIQUE uk_formations_code)

- nom : String (NOT NULL, length 100)

- niveau : String (NOT NULL, length 50)

- actif : boolean (NOT NULL, defaut true)

- dateCreation : LocalDateTime (NOT NULL, updatable = false)
