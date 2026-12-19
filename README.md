# gestion-etudiants

![CI](https://github.com/hasnaeelalaoui4-lgtm/gestion-etudiants/actions/workflows/ci.yml/badge.svg)

API REST Spring Boot 3 (Java 21) de gestion des étudiants, avec PostgreSQL.

## Lancer avec Docker Compose (Atelier 5)

```bash
cp .env.example .env      # (déjà fourni dans le zip, jamais versionné)
docker compose up --build -d
```

- Interface web : http://localhost:8080
- API : http://localhost:8080/api/etudiants
- Santé : http://localhost:8080/actuator/health

| Méthode | URL | Réponse |
|---|---|---|
| GET | /api/etudiants | 200, liste |
| GET | /api/etudiants/{id} | 200 ou 404 |
| POST | /api/etudiants | 201 ; 400 (nom vide, email invalide) ; 409 (email déjà utilisé) |
| PUT | /api/etudiants/{id} | 200 ; 400 ; 404 ; 409 |
| DELETE | /api/etudiants/{id} | 204 ou 404 |

Les erreurs sont renvoyées en JSON : `{"message": "Cet email est déjà utilisé"}`.

## Tests (Atelier 6)

```bash
mvn test                                         # tout (JUnit + Cucumber API + Selenium)
mvn test -Dtest='!RunCucumberTest'               # JUnit seulement
mvn test -Dcucumber.filter.tags="@api"           # scénarios API
mvn test -Dheadless=false -Dcucumber.filter.tags="@ui"   # voir le navigateur
```

Rapport Cucumber : `target/cucumber-report/cucumber.html`.
Les tests utilisent H2 en mémoire (profil `test`) : aucun PostgreSQL nécessaire.
