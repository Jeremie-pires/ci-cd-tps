## TP 07

| Run     | Heure | Durée | Lien du run |
| ------- | ----- | ----- | ----------- |
| prévu   | 14:58 |  20s  | — x      |
| 1er run | 14:58|  19s  | https://github.com/Jeremie-pires/ci-ci-tps/actions/runs/48075912898/job/147510735182            |
| 2e run  | 14:59|  14s     | https://github.com/Jeremie-pires/ci-ci-tps/actions/runs/48075912898/job/147511598093            |

1er run : maven cache is not found
2e run : Cache restored from key: setup-java-Linux-x64-maven-d487742443d557c93d7fb93a80484cbf4450c57ce808688bc68ea41629cddc6f



release 25, build (21) : Fatal error compiling: error: release version 25 not supported
build (25) compile encore

/version du jar : {"version":"0.1.0-SNAPSHOT"}
upload sans fichier : No files were found with the provided path: nope/demo-cicd-*.jar. No artifacts will be uploaded.
job vert, 0 artifact dans le run


## TP 08

| Moment  | Tests | Couverture `Version` | Couverture `App` |
| ------- | ----- | -------------------- | ---------------- |
| étape 2 | 4     | 72 %                 | 0 %              |
| étape 6 | 7     | 75 %                 | 0 %              |
| étape 8 | 10    | 96 %                 | 0 %              |

prédiction étape 7 : build rouge, Version a 75 % et le seuil est 80 %
[WARNING] Rule violated for class org.sebsy.cicd.Version: instructions covered ratio is 0.75, but expected minimum is 0.80

[ERROR] Low: Comparison of String objects using == or != in org.sebsy.cicd.App.health(HttpExchange) [org.sebsy.cicd.App] At App.java:[line 38] ES_COMPARING_STRINGS_WITH_EQ
https://github.com/Jeremie-pires/ci-cd-tps/actions/runs/48264735107/job/148167148053

prédiction étape 18 : checks rouges, Version passe sous 80 %, bouton de fusion bloqué par le ruleset
écart : un seul test retiré laisse Version à 87,5 %, PR verte et fusionnable ; rouge seulement après avoir retiré les 3 tests de l'étape 8 (75 %)
Some checks were not successful
2 failing, 3 successful checks
Merging is blocked due to failing merge requirements


## TP 09

| Mesure                                        | Valeur |
| --------------------------------------------- | ------ |
| taille de `demo-cicd:local` (étape 3)         | 443MB  |
| taille de `maven:3.9-eclipse-temurin-25`      | 694MB  |
| contexte avant `.dockerignore` (étape 5)      |        |
| contexte après `.dockerignore`                |        |
| premier build en CI (étape 7)                 |        |
| second build en CI                            |        |
| visibilité du paquet à sa création (étape 12) |        |
