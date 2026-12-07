# E01 — Contrôle d'accès au portail de frais

Durée indicative : 20 minutes. Java 21, Spring Boot, IntelliJ IDEA.

## Contexte

Un portail interne permet aux salariés de consulter leurs notes de frais. Les responsables peuvent consulter toutes les notes et accéder à la page de gestion. L'authentification existe déjà, mais les autorisations sont insuffisantes.

## Démarrage

Ouvrir le projet Maven dans IntelliJ, puis lancer `E01 - Portail de frais` (ou `ExpenseApplication.main`). Ouvrir http://127.0.0.1:8085/. Les comptes sont indiqués dans le README. Les données sont fictives et en mémoire.

Connecte-toi avec `lea`, ouvre sa note, puis constate le comportement des URL `/expenses/102` et `/management`. Ne réalise ces manipulations que sur cette application locale.

## Travail demandé

**Q1 — Accès aux notes individuelles.** Un salarié ne doit consulter que ses propres notes. Un responsable peut consulter toutes les notes. Appliquer le contrôle côté serveur à chaque demande, à partir de l'identité authentifiée et du propriétaire enregistré. Une note existante interdite doit renvoyer HTTP 403 ; une note inexistante doit conserver HTTP 404. Examiner `ExpenseController`.

**Q2 — Accès à la gestion.** Réserver `/management` au rôle `MANAGER`, même en saisissant directement l'URL. Examiner `SecurityConfiguration`. Un salarié authentifié doit recevoir HTTP 403.

**Q3 — Vérification.** Conserver l'authentification obligatoire, la déconnexion et les accès légitimes. Vérifier les scénarios ci-dessous et exécuter `ExpenseAccessTest` dans IntelliJ. Ne pas modifier les tests pour les faire réussir. Masquer un lien dans l'interface ne suffit pas à protéger une ressource.

| Compte | `/expenses/101` | `/expenses/102` | `/management` |
|---|---|---|---|
| lea | 200 | 403 | 403 |
| nicolas | 403 | 200 | 403 |
| sophie | 200 | 200 | 200 |
| Non connecté | Redirection login | Redirection login | Redirection login |

## Critère de réussite

Les sept tests doivent réussir. Aucun changement de base de données, de modèle ou de technologie n'est nécessaire. Les contrôles doivent être valables pour toute note et tout utilisateur, sans coder en dur les identifiants des comptes ou des notes dans les règles d'autorisation.
