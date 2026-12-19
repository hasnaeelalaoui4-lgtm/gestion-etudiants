# Atelier 5 : réponses aux questions

## Partie 1.5

**Pourquoi utiliser `db` comme nom d'hôte PostgreSQL dans Docker Compose, et non `localhost` ?**
Dans un conteneur, `localhost` désigne le conteneur lui-même : le conteneur Java n'y trouverait pas PostgreSQL. Compose crée un réseau (`reseau_interne`) avec un DNS interne où chaque service est joignable par son nom : `db` résout vers le conteneur PostgreSQL, d'où `jdbc:postgresql://db:5432/universite`.

## Partie 2

**1. Différence entre une image Docker et un conteneur ?**
L'image est un modèle figé en lecture seule (couches : système, JRE, JAR, commande de démarrage). Le conteneur est une instance en cours d'exécution de cette image, avec sa propre couche inscriptible, son réseau et son cycle de vie. Une même image peut lancer plusieurs conteneurs.

**2. Pourquoi le stage Maven n'est-il pas conservé dans l'image finale ?**
Maven, le JDK complet, le code source et le cache des dépendances ne servent qu'à compiler. Seul le JAR est copié dans une image JRE (`eclipse-temurin:21-jre-jammy`) : l'image est beaucoup plus légère, se télécharge plus vite et expose moins de surface d'attaque (pas d'outils de build, pas de sources).

**3. Intérêt de copier `pom.xml` avant `src/` ?**
Le cache de couches Docker. Tant que `pom.xml` ne change pas, la couche `mvn dependency:go-offline` est réutilisée : une modification du code Java ne relance que la compilation, sans retélécharger toutes les dépendances.

**4. Impact de la suppression de `target` du contexte de build (.dockerignore) ?**
Le contexte envoyé au démon Docker est plus petit, donc le build est plus rapide. Surtout, on évite qu'un ancien JAR compilé sur le poste se retrouve dans l'image : le JAR est toujours reconstruit dans le stage `build`, ce qui rend le build reproductible. Cela évite aussi d'invalider le cache à chaque compilation locale.

## Courte analyse de l'image (livrable)
- `docker image ls` : l'image finale ne contient que le JRE 21 et le JAR (quelques centaines de Mo au lieu de près d'un Go pour l'image Maven).
- `docker history gestion-etudiants:1.0` : seules les couches du stage `runtime` apparaissent (useradd, COPY du JAR, USER, EXPOSE, ENTRYPOINT).
- `docker image inspect` : `User` vaut `10001:10001` (pas root), port exposé `8080/tcp`, commande `java -jar /app/app.jar`.
