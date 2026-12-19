# Atelier 6 : réponses aux questions

## Partie 2

**Pourquoi H2 alors que l'application utilise PostgreSQL ? Quel risque ?**
H2 est une base en mémoire : pas de serveur à installer, démarrage instantané, base vide à chaque run. Les tests sont donc rapides et tournent partout, y compris dans GitHub Actions sans service PostgreSQL.
Le risque : H2 n'est pas PostgreSQL. Dialecte SQL, types, contraintes, sensibilité à la casse ou requêtes natives peuvent se comporter différemment. Un test vert sur H2 peut cacher un bug qui n'apparaît qu'en production sur PostgreSQL (solution : Testcontainers ou un service `postgres` dans la CI).

**Que ne teste pas `EtudiantRepositoryTest` ? Deux défauts qu'il laisse passer.**
Il ne teste que la couche JPA, sans le contrôleur, la validation ni le HTTP. Exemples de défauts non détectés :
1. Le contrôleur renvoie 500 (ou 200) au lieu de 409 pour un email en double, ou un mauvais message d'erreur.
2. La validation est cassée : on retire `@NotBlank` sur `nom` ou `@Email` sur `email`, et un étudiant sans nom ou avec un email invalide est accepté (le repository ne déclenche pas la validation Bean Validation de l'API).
Autres : mauvais mapping d'URL (`/api/etudiant`), JSON mal sérialisé, configuration PostgreSQL réelle erronée.

## Partie 3.5, exercice 3 (style déclaratif)

Le scénario le moins compréhensible pour un responsable pédagogique est « Refuser un email déjà utilisé » (codes 409, 201...). Version métier :

```gherkin
Scénario: Un email ne peut appartenir qu'à un seul étudiant
  Soit l'étudiant "Sara Alaoui" avec l'email "sara@univ.ma" existe
  Quand j'inscris l'étudiant "Autre Nom" avec l'email "sara@univ.ma"
  Alors l'inscription est refusée avec le motif "Cet email est déjà utilisé"
```

## Partie 4.5

**Exercice 1 : que montre la capture ? Coût de maintenance ?**
En renommant `id="ajouter"`, Selenium ne trouve plus le bouton (`NoSuchElementException`). La capture jointe au rapport montre la page telle qu'elle était au moment de l'échec : formulaire rempli, aucun étudiant ajouté. Elle prouve que l'application fonctionne mais que le test ne sait plus où cliquer.
Coût : les tests d'interface dépendent de la structure HTML. Chaque changement d'interface (id, classe, texte) peut casser des tests sans qu'il y ait de vrai bug. Ils sont lents et demandent plus d'entretien : on les réserve aux parcours essentiels et on centralise les localisateurs (PageObject).

**Exercice 2 : PageObject**
`HomePage.java` regroupe les localisateurs (`By.id(...)`) et les actions (`ouvrir()`, `ajouter(nom, email)`, `noms()`). `UiSteps` ne contient plus aucun `By.id` : chaque étape tient en une ligne qui se lit comme le scénario. Si un id change, on ne modifie qu'un seul endroit.

**Exercice 3** : scénario « Un étudiant ajouté reste affiché après rechargement de la page » ajouté dans `interface_web.feature`.

## Partie 5

**Pourquoi les tests d'interface sont-ils dans un job distinct, exécuté après les tests unitaires ?**
Ils sont lents et plus fragiles (navigateur, attentes). Avec `needs: unit`, on obtient un retour rapide : si les tests JUnit échouent, on n'attend pas (et on ne paie pas) le démarrage du navigateur. C'est la pyramide des tests inscrite dans le pipeline, et on voit tout de suite quel niveau a cassé.

**Effet sur l'équipe d'une PR qui ne peut pas être fusionnée tant que le pipeline est rouge ?**
La branche principale reste toujours dans un état qui fonctionne. Chacun est responsable de réparer ses tests avant fusion, les régressions sont détectées tôt, et on peut faire confiance aux tests. En contrepartie, des tests lents ou instables bloquent l'équipe : il faut les garder rapides et fiables.

**Un test d'interface échoue une fois sur dix sans raison apparente : pistes ?**
- Regarder la capture d'écran jointe au rapport Cucumber et les logs du run.
- Problème de synchronisation : attente trop courte (`WebDriverWait` de 5 s) ou mauvaise condition attendue ; jamais de `Thread.sleep`.
- Dépendance entre scénarios : données laissées par un autre scénario, ordre d'exécution, état de la base non remis à zéro.
- Environnement CI : machine lente, versions Chrome/ChromeDriver, mémoire (`--disable-dev-shm-usage`).
- Relancer le test en boucle localement pour reproduire, puis isoler ou mettre en quarantaine en attendant la correction.
