# E02 — Fiabiliser un portail d'export documentaire

**Durée indicative : 15 minutes.**

Un portail documentaire normalise les références de documents, vérifie les identifiants de révision et décide si un utilisateur peut exporter un document. Trois comportements ne respectent pas les règles métier.

## Travail demandé

1. Ouvrir le projet Maven dans IntelliJ, puis lancer `E02 - Export documentaire`. Observer les résultats affichés.
2. Modifier uniquement `ExportPolicy.java` pour satisfaire les exigences suivantes. Les entrées de référence et les tableaux sont non nuls ; les tableaux représentent des identifiants publics de révision, pas des secrets.

### Q1 — Normalisation

Une référence doit être débarrassée de ses espaces périphériques, sans modifier son contenu interne. Une référence déjà normalisée doit rester identique.

### Q2 — Comparaison de révisions

Deux tableaux représentant une révision doivent être considérés identiques si leurs longueurs et leurs éléments, dans le même ordre, sont identiques. Deux instances distinctes peuvent représenter la même révision.

### Q3 — Autorisation d'export

Un export n'est autorisé que si le compte est actif et si l'utilisateur est propriétaire du document ou responsable. Un compte suspendu ne peut jamais exporter, quel que soit son rôle. Un tiers actif sans habilitation doit également être refusé.

## Validation

Relancer l'application et vérifier les résultats suivants :

| Contrôle | Résultat attendu |
|---|---|
| Référence `  DOC-104  ` | `[DOC-104]` |
| Révisions `[2, 4]` et `[2, 4]` | true |
| Révisions `[2, 4]` et `[2, 5]` | false |
| Propriétaire actif | AUTORISÉ |
| Responsable actif | AUTORISÉ |
| Responsable suspendu | REFUSÉ |
| Tiers actif | REFUSÉ |

Exécuter tous les tests de `ExportPolicyTest` depuis IntelliJ. Les dix tests doivent réussir après correction, sans modifier les tests ni les signatures des méthodes. Expliquer brièvement l'origine de chaque anomalie.
