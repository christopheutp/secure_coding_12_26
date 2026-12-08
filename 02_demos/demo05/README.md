# Catalogue de produits — Sécurité web

Le catalogue présente quatre fonctionnalités et leurs versions vulnérables et sécurisées. Les produits et commentaires sont fictifs, les données restent en mémoire. L'application est volontairement vulnérable et réservée à un usage local.

## 01 — `fr.catalogue.sql` : injection SQL

La recherche doit retourner uniquement les produits publiés dont le nom correspond à la saisie. Si le nom est ajouté directement au texte SQL, il peut changer les conditions de recherche.

- Avec `Clavier`, les deux versions retrouvent le même produit.
- Avec `' OR '1'='1`, la version vulnérable retrouve aussi le prototype confidentiel. La version sécurisée ne retrouve aucun produit.
- La même saisie dans la fonction de remise modifie les trois prix dans la version vulnérable, et aucun dans la version sécurisée. Les deux versions utilisent des tables séparées pour que leurs effets ne se mélangent pas.

`JdbcTemplate` avec un paramètre `?` utilise une requête préparée : le texte saisi est transmis comme une valeur, et ne peut plus changer les conditions SQL. Les méthodes `searchVulnerable` / `searchSecure` et `priceVulnerable` / `priceSecure` montrent cette différence.

## 02 — `fr.catalogue.xss` : XSS réfléchi et stocké

Un utilisateur peut saisir du code HTML contenant du JavaScript. Si la page affiche ce code sans protection, le navigateur l'exécute.

- Recherche : saisir `<script>alert('XSS')</script>` dans la version vulnérable. Une alerte apparaît immédiatement (XSS réfléchi).
- Commentaire : enregistrer la même saisie. L'alerte apparaît à chaque consultation vulnérable, même après avoir quitté la page (XSS stocké).
- Dans la version sécurisée, le navigateur affiche la saisie comme du texte. Le commentaire enregistré est le même dans les deux versions.

La différence est dans `templates/xss.html` : `th:utext` insère du HTML brut, alors que `th:text` transforme les caractères HTML spéciaux en texte. Cette protection concerne l'affichage de texte HTML, pas tous les contextes JavaScript ou URL.

## 03 — `fr.catalogue.validation` : validation côté serveur

Un formulaire peut être contourné. Le serveur doit vérifier lui-même que le prix et la quantité respectent les règles métier. Le prix -10 ou la quantité -5 sont acceptés par la version vulnérable et refusés par la version sécurisée. Un prix de 49,90 € et un stock de 10 sont acceptés par les deux versions.

## 04 — `fr.catalogue.commandes` : injection de commandes

Ajouter une saisie à une commande permet au shell d'interpréter une seconde instruction. La demande normale affiche le rapport de stock ; la demande contenant un séparateur affiche également `ACTION_IMPREVUE` dans la version vulnérable.

La version sécurisée utilise la saisie uniquement pour choisir une commande fixe parmi les rapports autorisés. Elle refuse la demande modifiée. Les scénarios sont prédéfinis et ne font qu'afficher du texte ; aucun fichier n'est modifié. Le séparateur est adapté à Windows ou Linux.
