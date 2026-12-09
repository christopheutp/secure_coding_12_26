# Billetterie

Application de réservation et gestion des remboursements, sur données fictives locales.

## Démarrage

Java 21, IntelliJ IDEA et Maven. Ouvrir le `pom.xml` principal, puis lancer `Billetterie` ou
`fr.billetterie.Application.main`. Accéder à http://127.0.0.1:8097/. La base H2 en mémoire retrouve ses données
initiales à chaque redémarrage du processus.

| Compte | Mot de passe local | Rôle           |
|--------|--------------------|----------------|
| alice  | alice-local        | Client         |
| bob    | bob-local          | Client         |
| clara  | clara-local        | Agent          |
| david  | david-local        | Agent          |
| admin  | admin-local        | Administrateur |

Le bouton « Changer de compte » ferme la session. Les montants sont exprimés en centimes. Les journaux sont visibles
dans la console IntelliJ. L'interface web utilise la session Spring Security et le jeton CSRF ; aucun outil HTTP externe
n'est nécessaire.

## Vérification

- Configuration `Tests` : tests Maven/MockMvc.
- Configuration `SAST` : rapport `target/spotbugsXml.xml` (et autres rapports selon le plugin).
- Configuration `SCA - preparer la base` puis `SCA - partenaire` : inventaire séparé dans `analyses/partenaire`, rapport
  `analyses/partenaire/target/dependency-check-report.html`. La base NVD est partagée avec Demo 7. La mise à jour
  nécessite une connexion et peut nécessiter la variable d'environnement `NVD_API_KEY`. Ne pas inscrire cette clé dans
  le projet.

Les dépendances du connecteur partenaire ne sont pas chargées par le serveur de billetterie. Toutes les manipulations
sont réservées au serveur local et aux comptes fictifs.
