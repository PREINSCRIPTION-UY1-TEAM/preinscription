# Conception & Donnees - Squad E (Sprint 1)

## Entites presentes dans src/main/java
- Utilisateur (lie a Role, contrainte unique sur email)
- DossierPreinscription (entite pivot)
- Document (lie a TypeDocument et StatutDocument)

## Points a figer cote conception
- Cardinalites exactes entre Utilisateur, DossierPreinscription et Document
- Integration future des entites Campagne, Formation et Paiement
- Validation du schema et de la contrainte unique sur MySQL reel
