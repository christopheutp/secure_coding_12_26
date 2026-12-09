# Exercice 7 — Audit avant mise en production d'une billetterie

## Mission
La société Scène Locale prépare une billetterie en ligne. L'application passe les parcours fonctionnels de base, mais la direction exige une revue de sécurité avant sa mise en service. Vous intervenez en tant que développeur chargé d'établir un diagnostic, de corriger les défauts et de démontrer que les règles métier restent respectées.

Le projet est autonome. Il contient un serveur Spring Boot, un catalogue, des réservations, un circuit de remboursement, une base H2 en mémoire et l'inventaire Maven d'un connecteur partenaire non déployé. Aucun service externe ni donnée réelle n'est nécessaire. Les seules requêtes à effectuer concernent le serveur local. Aucun test de charge, aucune recherche de cibles externes.

## Règles fonctionnelles (contrat de référence)

### Catalogue et achat
Le catalogue présente exclusivement les événements publiés. La recherche est insensible à la casse et correspond à une sous-chaîne littérale : apostrophe, `%`, `_` et `!` sont des caractères ordinaires. Le client choisit un événement, une référence de réservation unique, 1 à 4 places, un courriel de contact et une note facultative. Le serveur fixe le prix à partir du catalogue en centimes ; un total fourni par un client ne doit jamais changer le prix réel. Un événement non publié ne peut être acheté (404). Un événement complet ou une référence déjà utilisée doit produire un conflit (409). Une tentative échouée ne doit modifier ni stock ni réservations. Une réservation valide diminue le stock exactement une fois et retourne 201. Les entrées invalides retournent 400.

### Droits et responsabilités
| Opération | Client | Agent | Administrateur |
|---|---|---|---|
| Catalogue | Oui | Oui | Oui |
| Consulter une réservation | Les siennes | Toutes | Toutes |
| Acheter | Oui | Non | Non |
| Initier un remboursement | Non | Oui | Non |
| Approuver un remboursement | Non | Oui, autre agent | Non |
| Informations internes de supervision | Non | Non | Oui |

Un accès interdit retourne 403 ; une ressource inexistante retourne 404. Un remboursement suit uniquement `CONFIRMEE → EN_ATTENTE → REMBOURSEE`. Il nécessite deux agents distincts : l'agent qui initie ne peut pas approuver. Les places ne sont restituées qu'à la validation, une seule fois, en même temps que le changement d'état. Toute transition incompatible retourne 409. Un motif non vide de 200 caractères maximum est requis.

### Exploitation et confidentialité
L'état de santé minimal peut être public ; les informations internes sont réservées à l'administration. Les erreurs ne doivent pas retourner de détails techniques. Les actions d'achat, les demandes et validations de remboursement parvenues au service métier, ainsi que les refus de consultation de ressources, doivent être traçables : identité authentifiée, type d'action, résultat et identifiant d'événement généré côté serveur. Un événement doit occuper une seule ligne de journal, sans courriel, note, motif libre, identifiant de session ou secret. Les journaux ne doivent pas prétendre qu'une action a réussi avant sa validation effective.

## Travail demandé
1. **Cartographie** Lancer l'application, essayer un achat et un remboursement légitimes avec les comptes fournis. Dessiner les frontières de confiance (navigateur, application, base, supervision, connecteur). Identifier les actifs, les rôles et les menaces prioritaires (STRIDE si pertinent). Définir les critères de sécurité à vérifier.
2. **Audit** Examiner code, configuration, SQL, traitement des échecs et dépendances. Comparer les résultats HTTP, les lignes en base et les journaux au contrat. Effectuer des vérifications négatives contrôlées avec les comptes fictifs ; ne pas modifier la configuration pour rendre les tests plus faciles. Lancer SAST, puis SCA si la base NVD est prête. Documenter les constats et classer les risques selon OWASP Top 10:2025 et CWE lorsque pertinent. Les outils ne constituent pas une preuve d'exhaustivité.
3. **Remédiation** Corriger les écarts identifiés, en préservant les interfaces REST, les données fictives, les parcours légitimes et la protection CSRF. Justifier les décisions de conception, les limites et la priorité de correction. Ne pas neutraliser des fonctionnalités ni masquer les tests pour les faire réussir. Ne pas ajouter de dépendance vulnérable au serveur.
4. **Validation et restitution** Exécuter `Tests`. Les tests fournis couvrent une partie du contrat et ne remplacent pas vos propres vérifications. Ajouter au moins trois tests pertinents (journalisation, limites des droits, état/stock ou entrée limite). Relancer les analyses ; comparer les constats avant/après et distinguer un résultat non vérifié d'un résultat réellement obtenu.


## Ressources et interfaces
Lancer le projet selon `README.md`. Les comptes et mots de passe locaux y sont indiqués. Le navigateur suffit aux parcours ordinaires ; la console permet de lire les journaux. Les tests MockMvc permettent de construire des requêtes plus précises. Ne désactivez pas CSRF pour les tests ; utiliser `csrf()` pour les opérations d'écriture.

| Méthode | Route | Entrée |
|---|---|---|
| GET | `/api/session` | Identité et jeton CSRF |
| GET | `/api/evenements?q=...` | Terme de recherche facultatif |
| GET | `/api/reservations` | Liste selon le rôle |
| GET | `/api/reservations/{reference}` | Référence |
| POST | `/api/achats` | JSON : reference, evenementId, quantite, courriel, note facultative ; totalCentimes éventuellement transmis par un ancien client |
| POST | `/api/remboursements/{reference}/demande` | JSON : motif |
| POST | `/api/remboursements/{reference}/validation` | JSON : motif |
| GET | `/actuator/health` | Santé minimale |
| GET | `/actuator/info` | Informations internes |

Données initiales : EV-100 Jazz du vendredi (2500 centimes, 20 places), EV-200 L'atelier des cordes (1800, 12 places), EV-300 Répétition privée (non publié), EV-400 Concert complet. RES-ALICE appartient à Alice, RES-BOB à Bob. Le redémarrage du processus réinitialise la base.

Références : [OWASP Top 10:2025](https://top10.owasp.org/2025/), [CWE](https://cwe.mitre.org/), [NVD](https://nvd.nist.gov/), [avis Apache Commons Text](https://commons.apache.org/proper/commons-text/security.html).


