# Gestionnaire de factures

Une entreprise archive les factures de ses clients et importe des quantités depuis un logiciel partenaire. Le calcul des factures doit rester exact, et les documents doivent rester confidentiels et disponibles.

## Exigences

1. **Calcul des lignes et du sous-total.** Les quantités sont strictement positives, les prix en centimes et les lignes du sous-total sont positifs ou nuls. Si un résultat ne tient pas dans un `int`, le calcul doit être refusé par `ArithmeticException`.
2. **Échanges avec le logiciel partenaire.** Une quantité importée est un entier positif représentable dans un `int`. Une quantité exportée doit tenir dans un `short` positif. Refuser les dépassements, sans modifier la valeur. L’import hors capacité de `int` déclenche `ArithmeticException` ; les autres quantités invalides déclenchent `IllegalArgumentException`.
3. **Contrôle des saisies.** Le poids doit être strictement positif et inférieur ou égal à 1 000 kg ; la remise doit être comprise entre 0 et 100 %. Les valeurs qui ne sont pas des nombres finis sont refusées.
4. **Facturation.** Conserver exactement les prix décimaux saisis sous forme de texte et refuser les prix négatifs. Arrondir séparément la remise puis la TVA au centime le plus proche (une moitié est arrondie vers le haut). La TVA porte sur le montant après remise. Deux montants égaux doivent être reconnus comme tels, même si leur nombre de décimales diffère. L’export en centimes doit refuser tout montant non représentable exactement dans un `int`.
5. **Consultation.** Un client ne peut lire que des fichiers situés réellement dans son dossier autorisé, y compris lorsqu’un chemin contient `..`. Un fichier extérieur existant est refusé par `IllegalArgumentException`. Le dossier est géré par l’application, sans modification concurrente par un tiers.
6. **Archivage.** Un nom de nouvelle facture doit désigner un fichier directement dans le dossier du client (pas de chemin absolu ni de sous-dossier). Une facture existante doit rester intacte (`FileAlreadyExistsException`).
7. **Imports.** Les flux transmis appartiennent à l’importateur : ils doivent être fermés après utilisation, même en cas d’erreur. Un import ne peut dépasser 4 096 octets ; la lecture ne doit pas dépasser 4 097 octets avant le refus. L’import de quantité respecte également les exigences 2 et 7. Un texte non numérique ou un fichier trop volumineux est refusé par `IllegalArgumentException` (ou une sous-classe) ; les erreurs d’entrée/sortie sont propagées.

## Travail attendu

Corriger le code de l’application dans `src/main/java` sans modifier, supprimer ou désactiver les tests de `src/test/java`, ni retirer de fonctionnalités. Les signatures publiques restent inchangées. Les exceptions prévues par les exigences doivent être conservées. Les tests vérifient les opérations légitimes et les cas limites ; tous les tests doivent réussir.
