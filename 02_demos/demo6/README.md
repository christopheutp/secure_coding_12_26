# Demo 6 — Sécurité applicative

Service local de comparaison d'implémentations vulnérables et corrigées : XXE, XPath, SSRF, exceptions et journalisation.

## Prérequis et lancement

- JDK 21, IntelliJ IDEA, Maven (import initial des dépendances).
- Ouvrir le `pom.xml` comme projet Maven et sélectionner le JDK 21.
- Exécuter `Demo6Application.main()` (ou la configuration **Demo 6**).
- Ouvrir **http://127.0.0.1:8086/** dans un navigateur.

## Utilisation

Sélectionner une notion, lire les explications, comparer le cas normal puis le cas anormal. Les réponses affichent les vrais statuts HTTP et les résultats des opérations. Le code se trouve dans `src/main/java/fr/securelab`, une classe par mécanisme, méthodes `vulnerable` et `corrige`. Pour les exceptions, consulter aussi `GestionErreurs.java`.

Les cas sont prédéfinis, les fichiers temporaires supprimés et le mini-serveur cible SSRF arrêté après chaque appel. Aucune URL ni aucun XML arbitraire n'est accepté. Ne pas exposer ce service hors de la boucle locale. Les références en ligne sont facultatives pour l'utilisation.

## Vérification

Exécuter `LaboratoireHttpTest` avec JUnit depuis IntelliJ. `verification/VerificationJava.java` permet également de vérifier les mécanismes Java sans dépendances Spring. Les tests contrôlent les résultats anormaux et les comportements légitimes.
