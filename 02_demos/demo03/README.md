# StockManager

Gestion d’une boutique : chaque package compare un comportement problématique (`Vulnerable`) et sa correction (`Secure`) sur des données identiques.

## Portée — `ScopeDemo`
Une variable locale masque le stock réel : la livraison est perdue. Modifier explicitement l’attribut et limiter la portée des variables évite cette erreur.

## Encapsulation — `StockDemo`
Un champ public permet de rendre le stock négatif. Un champ privé et un retrait contrôlé préservent la quantité.

## Accessibilité — `AccessibilityDemo`
Un éditeur de prix public contourne la validation du catalogue. Rendre la classe interne privée interdit l’accès direct ; la méthode publique contrôlée reste disponible.

### Différence entre l'accessibilité et l'encapsulation

- **L'accessibilité** : définir qui a le droit d'accéder à une classe, un attribut ou une méthode (`public`, `private`, `protected`, package-private).

- **L'encapsulation** : protéger l'état interne d'un objet en imposant des opérations contrôlées pour le consulter ou le modifier.

L'accessibilité répond à la question **« Qui peut accéder ? »**,
tandis que l'encapsulation répond à la question **« Comment protéger mes données et garantir leur cohérence ? »**.

L'accessibilité est donc l'un des mécanismes permettant de mettre en œuvre l'encapsulation.

## Héritage — `DiscountDemo`
Une sous-classe neutralise le contrôle des remises. Une méthode `final` interdit de redéfinir ce contrôle.

## Collections — `OrderDemo`
La liste d’origine ou le getter permet de modifier une commande. `List.copyOf()` protège la structure ; les éléments doivent également être immuables.

## Immutabilité — `ProductDemo`
Une modification du catalogue change le prix d’une commande déjà validée. Un instantané immuable conserve le prix convenu.

## État statique — `CartDemo`
Un champ `static` partage les achats entre clients. Un champ d’instance isole chaque panier.

## Comparaison — `ComparisonDemo`
Deux instances du même produit créent des doublons. `equals()` et `hashCode()` utilisent la référence métier ; un contrôle de type compare les classes plutôt que leur seul nom.

## Génériques — `GenericsDemo`
Une liste brute accepte un entier et provoque une erreur de conversion. Une liste typée interdit cette insertion ; masquer un avertissement ne corrige pas le problème.

## Mémoire — `MemoryDemo`
Un import accumule des références inutiles. Limiter les lots et éviter leur conservation réduit le risque de saturation. Le nombre de références conservées ne mesure pas directement la RAM.


