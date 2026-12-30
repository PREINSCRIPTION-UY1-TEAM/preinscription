# Diagramme de classes (etat reel Sprint 1 - Squad E)

```mermaid
classDiagram
  class Utilisateur {
    +Long id
    +String nom
    +String prenom
    +String email
    +String motDePasse
    +String telephone
    +Role role
    +boolean actif
    +LocalDateTime dateCreation
  }
  class DossierPreinscription {
    +Long id
  }
  class Document {
    +Long id
    +TypeDocument type
    +String nomOriginal
    +String cheminStockage
    +String typeMime
    +Long taille
    +LocalDateTime dateDepot
    +StatutDocument statut
  }
  class Formation {
    +Long id
    +String code
    +String nom
    +String niveau
    +boolean actif
    +LocalDateTime dateCreation
  }
  class TypeDocument {
    <<enumeration>>
    ACTE_NAISSANCE
    DIPLOME
    RELEVE_NOTES
    PHOTO_IDENTITE
    AUTRE
  }
  class StatutDocument {
    <<enumeration>>
    EN_ATTENTE
    VALIDE
    REJETE
  }
  DossierPreinscription "1" --> "0..*" Document : contient (dossier_id)
  Document --> TypeDocument : type
  Document --> StatutDocument : statut
  Utilisateur "1" ..> "0..*" DossierPreinscription : prevu (Sprint 2)
  Formation "1" ..> "0..*" DossierPreinscription : prevu (Sprint 2)
```
