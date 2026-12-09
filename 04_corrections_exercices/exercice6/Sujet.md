# Exercice 6 bis — Sécurisation d'un service d'expéditions
## Mission
Une entreprise prépare les expéditions de commandes par lots. Avant de confirmer un lot, son API doit vérifier auprès des transporteurs Nord et Sud que chaque colis est éligible. Un incident a montré qu'une destination non prévue pouvait être demandée, et que les erreurs partenaires devaient être mieux traitées. Le responsable exige un traitement fiable et des traces d'audit sans données personnelles.
Le projet est autonome : les deux partenaires sont simulés par un serveur local, les consultations ne créent aucune expédition distante. Le stockage local atomique, les DTO JSON, le contrôleur, l'interface et les entrées/sorties réseau de bas niveau sont fournis.
## Contrat métier
- Un lot contient 1 à 5 colis distincts, références EXP- suivies de quatre chiffres, poids de 1 à 30000 grammes. Transporteurs nord ou sud. Contact et token de 200 caractères maximum, non nuls. Destination de 500 caractères maximum. Les validations de format et la détection préliminaire des doublons sont fournies.
- Chaque transporteur a une URI exacte issue de `Partenaires.destination`. Les destinations sont validées pour tout le lot avant tout appel. Une URL syntaxiquement correcte ne suffit pas. Le client ne doit jamais suivre une redirection.
- Le partenaire reçoit un GET avec l'en-tête numérique X-Poids-Grammes. Le délai de connexion et le délai de requête sont chacun d'une seconde. HTTP 200 signifie éligible ; 422 signifie refus métier ; toute autre réponse signifie erreur partenaire. Les erreurs réseau et interruptions sont converties par la méthode fournie `envoyer` ; un dépassement de délai donne 504.
- Enregistrer le lot en une seule opération après toutes les vérifications. Aucune confirmation partielle, aucun faux succès. Un doublon détecté au moment de l'enregistrement doit aussi être refusé.
- Le journal contient un identifiant de corrélation généré côté serveur, un début et un résultat (succès avec nombre de colis, ou échec avec code stable). Ne pas enregistrer contact, token, URL, contenu brut ou détails d'exception. La réponse d'erreur reprend le même identifiant que le journal lorsque le traitement a débuté.
## Travail demandé
Q1 — Examiner les composants fournis et dessiner les frontières de confiance. Identifier pourquoi le serveur ne doit pas faire confiance aux destinations fournies par le client.
Q2 — Implémenter `verifierDestination` : appliquer la politique exacte liée au transporteur ; traiter les URI incorrectes. Vérifier qu'un refus ne déclenche aucun appel.
Q3 — Implémenter `creerClient` et `verifierEligibilite` : configurer les délais et redirections, construire la requête, interpréter les statuts. La méthode `envoyer` fournit la gestion bas niveau et retourne le statut HTTP.
Q4 — Implémenter `confirmer` : organiser toutes les étapes, utiliser le registre fourni, ne confirmer qu'après succès. Traiter les erreurs métier et inattendues sans annoncer un succès.
Q5 — Dans `confirmer` et `GestionErreurs`, produire des journaux sûrs et des réponses HTTP stables. Utiliser un UUID serveur et les codes de `Erreur.Code`. Ne jamais renvoyer une trace technique. `ReponseErreur` fournit le format JSON. Le contrôleur retourne 201 en cas de succès.
Q6 — Exécuter les tests, ajouter au moins trois cas distincts (ex. destination mal formée, conflit, lot mixte, données libres dans les logs), puis rédiger une courte synthèse expliquant les risques OWASP A01, A09 et A10, les protections et leurs limites.
## Critères d'acceptation
| Situation | HTTP attendu | Effet |
|---|---:|---|
| Lot valide | 201 | Tous les colis enregistrés |
| Entrée invalide ou JSON mal formé | 400 | Aucun ajout |
| Destination non autorisée ou mauvais transporteur | 403 | Aucun appel partenaire |
| Référence existante | 409 | Aucun ajout |
| Refus du second colis (poids 7001) | 422 | Aucun ajout |
| Indisponibilité (7002) | 502 | Aucun ajout |
| Redirection (7003) | 502 | Aucun accès interne |
| Délai (7004) | 504 | Aucun ajout |
| Erreur inattendue | 500 | Pas de détail technique |
Les scénarios de l'interface permettent de modifier le JSON. Les compteurs sont cumulatifs : comparer avant et après. Les tests de contrat démarrent un partenaire isolé à chaque cas.



