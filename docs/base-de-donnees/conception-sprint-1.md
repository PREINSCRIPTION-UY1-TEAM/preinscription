# Conception et Donnees - Squad E (Sprint 1)

## 1. Entites et attributs (etat constate)
- Utilisateur (entity/Utilisateur.java) : id (Long), nom (String), prenom (String), email (String, contrainte UNIQUE uk_utilisateurs_email), motDePasse (String, BCrypt), telephone (String), role (Role : CANDIDAT, ADMIN), actif (boolean), dateCreation (LocalDateTime).
- DossierPreinscription (entity/DossierPreinscription.java) : present dans src/main/java ; attributs detailles a verifier dans le fichier source.
- Document (entity/Document.java) : lie a TypeDocument et StatutDocument ; attributs detailles a verifier dans le fichier source.

## 2. Relations et cardinalites prevues
- Utilisateur (1,1) -- (0,N) DossierPreinscription : soumet / rattache (a confirmer avec B3).
- DossierPreinscription (1,1) -- (0,N) Document : contient (a confirmer avec C1).
- Utilisateur (N,1) -- (1,1) Role : enumere le role.
- Document (N,1) -- (1,1) TypeDocument / StatutDocument : enumere le type et le statut.
- Cibles Sprint 2/3 (non encore presentes dans src/) : Campagne, Formation (B1/B2), Paiement (C2).

## 3. Diagrammes prevus dans la repartition (E1)
- Cas d'utilisation : a deposer dans docs/diagrammes/ (Candidat, Administrateur).
- Classes / MCD-MLD : base posee ci-dessus ; schema relationnel complet a completer des fusion de B1-B3 et C2.
- Sequence : inscription/authentification (A1/A2) et depot de document (C1) a ajouter dans docs/diagrammes/.
