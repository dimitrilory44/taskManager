# Task Manager

API REST de gestion de projets et de tâches : Java 21, Spring Boot, Spring Security (JWT), Spring Data JPA, MySQL, MapStruct, Lombok, Maven. Le code est dans `backend/`. Les routes et la configuration sont décrites dans le [README](README.md).

C'est un projet de portfolio : le code doit pouvoir être lu et expliqué en entretien. Préfère une solution simple et propre à une solution savante.

Réponds en français et explique tes choix techniques en une ou deux phrases.

## Commandes

À lancer depuis `backend/` :

```bash
./mvnw spring-boot:run                  # démarrer l'API (MySQL, ADMIN_PASSWORD et JWT_SECRET requis)
./mvnw test                             # tous les tests, sur H2, sans configuration
./mvnw test -Dtest=ProjectApiTest       # une seule classe de test
./mvnw -B verify                        # tests et couverture, comme la CI
```

Lance `./mvnw -B verify` avant de pousser.

## Architecture

Le code est rangé par domaine : `auth`, `user`, `project`, `task`. Un nouveau domaine reprend la même structure : `controller`, `service` et `service/impl`, `repository`, `entity`, `mapper`, `exception`, `response/input`, `response/output`.

- **Contrôleur** : reçoit la requête, valide avec `@Valid`, appelle le service, renvoie la réponse. Pas de règle métier ni d'accès à un repository.
- **Service** : porte les règles métier et les transactions (`@Transactional`).
- **Entre domaines** : passe par le service de l'autre domaine, jamais par son repository. `auth` utilise `UserRepository` : c'est une exception à ne pas reproduire.
- **DTO** : une entité JPA ne sort jamais de l'API. Les entrées et les sorties sont des `record`, convertis par MapStruct.
- **Écriture** : pour modifier ou supprimer, charge l'entité depuis la base et travaille sur elle. Ne la reconstruis jamais à partir d'un DTO, car les champs absents du DTO seraient perdus.
- **Erreurs** : elles passent par `GlobalExceptionHandler`, avec le bon code HTTP et un texte pris dans `error-messages.properties`.
- **Droits** : l'utilisateur connecté vient du token, jamais du corps de la requête. Vérifie ses droits sur la ressource, pas seulement qu'il est connecté.

## Code

- Noms en anglais, qui disent l'intention. Messages, commentaires et commits en français.
- Une méthode fait une seule chose et reste courte. Des retours anticipés plutôt que des `if` imbriqués.
- Pas de duplication, de code mort, de code commenté ni de valeur magique.
- Injection par constructeur, avec des champs `final`.
- Un commentaire explique un pourquoi. Si le code a besoin d'un commentaire pour être compris, simplifie-le d'abord.
- Pas de `@Data` sur une nouvelle entité JPA : utilise `@Getter` et `@Setter`.
- Aucun mot de passe, token ou donnée personnelle dans le code, les commits ou les logs.
- Conserve les fins de ligne d'un fichier existant : certains fichiers Java sont en CRLF.

## Tests

- Toute fonctionnalité et toute correction arrive avec ses tests, dans la même pull request. Pour une correction, le test échoue avant et passe après.
- Règles métier : tests unitaires du service avec JUnit 5 et Mockito.
- Routes : tests HTTP avec MockMvc et H2, dans le package `api`, qui héritent de `ApiIntegrationTest`.
- Pour chaque route, couvre au minimum : le cas normal, les données invalides (400), l'absence de token (401), la ressource d'un autre utilisateur (403) et la ressource introuvable (404).
- Après une écriture, relis la base. Une réponse 200 ne prouve pas que la donnée a changé.
- Nomme les tests `should_Resultat_When_Condition` et sépare Given, When, Then.
- Ne désactive, n'ignore et n'affaiblis jamais un test pour faire passer la CI. Les minimums de couverture de `pom.xml` peuvent monter, jamais baisser.

## Façon de travailler

- Pars de `develop`, une branche par sujet, et ouvre la pull request vers `develop`. Dimitri relit et fusionne.
- Commits courts et préfixés : `feat:`, `fix:`, `refactor:`, `test:`, `build:`, `docs:`.
- Dans chaque pull request, indique ce qui est testé et ce qui ne l'est pas.
- Reste dans le périmètre demandé. Signale le reste sans le mélanger au changement en cours.
- Pour un changement important, propose d'abord un plan court.
- Demande avant d'ajouter une dépendance, de déplacer des packages ou de changer une route existante.
- Aucune solution payante, ni service, ni API, ni hébergement.
- Mets le README à jour quand une route, une commande ou la feuille de route change.
