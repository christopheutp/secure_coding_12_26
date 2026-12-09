# Demo 7 — Sécurité applicative

Java 21, Spring Boot 3.5.8, IntelliJ IDEA et Maven (3.8.9 ou supérieur recommandé). Ouvrir le pom.xml racine et sélectionner le JDK 21. Lancer `fr.securelab.Demo7Application` puis ouvrir http://127.0.0.1:8087/. Le serveur écoute uniquement sur localhost. Les comptes et données sont fictifs.


Les tests HTTP sont dans `src/test`. Les deux versions utilisent des données éphémères, sans modification persistante. Ne pas exposer ce serveur à un réseau.
