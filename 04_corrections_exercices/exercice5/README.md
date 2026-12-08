# Comptoir Pro — Gestion commerciale

L'entreprise gère son catalogue, ses clients, ses commandes et ses factures dans une même application. Les avis clients sont publics dans le portail local et les rapports sont destinés à l'équipe commerciale. Le prototype interne ne fait pas partie du catalogue publié.

## Mission

Corriger les anomalies du logiciel afin de respecter les exigences ci-dessous. Conserver toutes les fonctionnalités. Les tests sont des critères de recette : modifier uniquement le code de l'application et ses vues, sans modifier, supprimer ou désactiver les tests. Les données sont fictives ; l'application est réservée à un usage local.

## Exigences métier

### Commandes et tarifs
- Une remise ne peut être modifiée directement et doit rester comprise entre 0 et 30 %.
- Les lignes d'une commande ne doivent pas pouvoir être modifiées par la liste fournie à sa création ni par la liste retournée à l'appelant.
- Le prix accepté dans un devis doit rester identique après un changement de tarif du catalogue.
- Les prix saisis doivent conserver leur valeur décimale exacte. Le total TTC inclut une TVA de 20 % après remise, arrondie au centime le plus proche (demi-centime arrondi vers le haut).
- Une quantité doit être comprise entre 1 et la capacité maximale d'un entier Java, et le poids total calculé ne doit jamais être faussé par un dépassement de capacité.
- Le poids déclaré doit être un nombre fini, strictement positif et inférieur ou égal à 500 kg.
- Le serveur doit refuser les produits invalides : référence de 1 à 20 caractères (majuscules, chiffres, tirets), nom non vide de 100 caractères au plus, prix positif de 100 000 € au plus avec deux décimales au maximum, stock entre 0 et 100 000.
- Une commande doit comporter une quantité positive qui ne dépasse pas le stock disponible.

### Catalogue et clients
- Une recherche par nom exact ne doit retourner que les produits publiés. Le texte saisi ne doit pas changer les critères de recherche.
- Une modification de prix ou une suppression ne doit affecter que le produit publié dont la référence est demandée.
- Les noms et villes des clients peuvent contenir des apostrophes, qui doivent être conservées sans modifier l'opération d'enregistrement.

### Documents
- La consultation doit rester dans le dossier des factures. La note interne ne doit jamais être consultable depuis cette fonction.
- Une facture existante doit rester intacte si sa création est demandée une nouvelle fois.
- Le flux d'un document importé doit être fermé même en cas d'erreur ; l'aperçu accepte au maximum 8 192 octets.

### Pages et rapports
- Le texte recherché et les avis doivent être affichés comme du texte, même s'ils contiennent des balises HTML. Les avis sont conservés sans transformation en base.
- Seuls les rapports de stock et de ventes sont autorisés. Une demande modifiée ne doit pas exécuter une instruction supplémentaire.

## Recette

Les tests couvrent les objets métier, les calculs, les fichiers et les opérations web avec la base H2. Les cas normaux doivent continuer à fonctionner. Vérifier également le parcours client → commande → facture dans l'interface et les résultats des opérations sur le catalogue.
