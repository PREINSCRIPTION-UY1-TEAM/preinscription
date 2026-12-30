# Contrat API — A2 Authentification

Toutes les requêtes POST utilisent `Content-Type: application/json` et nécessitent la protection CSRF.
Le client doit d'abord appeler `GET /csrf`, conserver le cookie `XSRF-TOKEN`, puis renvoyer le jeton reçu dans l'en-tête `X-XSRF-TOKEN` pour les requêtes POST. Le cookie de session `JSESSIONID` doit être conservé entre les requêtes.

## GET /csrf
Retourne le nom de l'en-tête CSRF et le jeton à transmettre.

## POST /inscription
Corps JSON conforme à `InscriptionDTO` : `nom`, `prenom`, `email`, `telephone`, `motDePasse`, `confirmationMotDePasse`.
Réussite : HTTP 201, compte candidat créé. Email déjà utilisé : HTTP 409. Données invalides : HTTP 400.

## POST /connexion
Corps JSON : `email`, `motDePasse`.
Réussite : HTTP 200 et création d'une session. La réponse indique `role` et `redirection` (`/candidat/dashboard` ou `/admin/dashboard`). Identifiants incorrects ou compte désactivé : HTTP 401.

## POST /deconnexion
Nécessite une session authentifiée et un jeton CSRF valide. Invalide la session. Réussite : HTTP 200.

Les réponses publiques ne contiennent jamais le mot de passe ni son hash BCrypt.
