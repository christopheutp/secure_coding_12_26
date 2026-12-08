# Gestion d’agences de location automobile

Une entreprise de location automobile dispose d’une application pour gérer ses agences, ses véhicules, ses clients et ses contrats.

Chaque agence possède son parc, ses clients, ses contrats et son historique. Un véhicule est identifié par son immatriculation ; un client par son identifiant. Les véhicules peuvent être loués, restitués, transférés ou placés en maintenance. Les contrats peuvent être prolongés jusqu’à 90 jours et conservent le tarif, le nom du client et les options convenus à la signature.

Les imports sont limités à 100 véhicules par opération. L’historique conserve les 200 derniers événements. Une ligne d’import sans immatriculation doit être refusée.

Plusieurs anomalies ont été constatées. Une suite de tests vérifie le fonctionnement attendu, mais certains tests échouent actuellement.

## Travail demandé

Exécuter les tests, identifier les anomalies et corriger le code. Tous les tests doivent réussir sans modification des tests existants ni suppression de fonctionnalités.
