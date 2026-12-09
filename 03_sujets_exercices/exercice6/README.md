# Gestion des expéditions
Application REST de vérification d'éligibilité et de confirmation locale de lots.
## Lancement
Java 21, Maven et IntelliJ IDEA. Ouvrir le pom.xml, sélectionner le JDK 21, lancer `fr.logistique.expedition.Application` (configuration Expeditions).
Interface : http://127.0.0.1:8196/. Le serveur partenaire est démarré automatiquement sur un port local libre. Aucun service externe n'est nécessaire.
Choisir un scénario, préparer la demande JSON, puis confirmer le lot. La réponse HTTP, le registre et les compteurs sont actualisés. Les journaux sont visibles dans la console IntelliJ. Le redémarrage réinitialise les données. Le bouton de préparation génère de nouvelles références ; renvoyer le même JSON permet de vérifier les doublons.
Tests : lancer `ContratTest` et `ApiTest` dans IntelliJ ou utiliser le cycle Maven test.
Les consultations partenaires sont sans effet métier distant. Les données et jetons sont fictifs. L'application n'est pas destinée à être exposée sur un réseau.
