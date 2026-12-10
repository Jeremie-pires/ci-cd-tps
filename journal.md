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
| contexte avant `.dockerignore` (étape 5)      | 14.74kB |
| contexte après `.dockerignore`                | 14.74kB |
| premier build en CI (étape 7)                 | 2m09s  |
| second build en CI                            | 38s    |
| visibilité du paquet à sa création (étape 12) | privé  |

prédiction App.java : premier non CACHED = COPY src ./src, le go-offline reste en cache
prédiction pom.xml : premier non CACHED = COPY pom.xml ., tout le reste rebuild dont le go-offline

build après App.java :
#9 [build 3/6] COPY pom.xml .
#9 CACHED
#10 [build 4/6] RUN mvn -B dependency:go-offline
#10 CACHED
#11 [build 5/6] COPY src ./src
#11 DONE 0.0s
#12 [build 6/6] RUN mvn -B clean package -DskipTests
#12 DONE 5.1s

build après pom.xml :
#9 [build 3/6] COPY pom.xml .
#9 DONE 0.0s
#10 [build 4/6] RUN mvn -B dependency:go-offline
#10 DONE 36.3s
#11 [build 5/6] COPY src ./src
#11 DONE 0.1s
#12 [build 6/6] RUN mvn -B clean package -DskipTests
#12 DONE 4.2s

.dockerignore : contexte identique, BuildKit envoie déjà que pom.xml et src (les fichiers des COPY)

smoke test rouge (HEALTH=down) :
2026-12-09T13:52:45.7185835Z 95056b5d12395a238114662be1ccd90705cecfa46dca410dd2a2052dc5b8da57
2026-12-09T13:53:01.0662240Z curl: (22) The requested URL returned error: 503
2026-12-09T13:53:01.0812389Z ##[error]/health KO
2026-12-09T13:53:01.0819064Z ##[error]Process completed with exit code 1.

tags GHCR :
ghcr.io/jeremie-pires/ci-cd-tps:main
ghcr.io/jeremie-pires/ci-cd-tps:sha-5853415
main bougera à la prochaine fusion, sha-5853415 reste sur cette image

pull sans login : {"status":"UP"} {"version":"0.1.0-SNAPSHOT"}

## TP 10

git ls-remote trivy-action v0.36.0 :
a9c7b0f06e461e9d4b4d1711f154ee024b8d7ab8	refs/tags/v0.36.0
ed142fd0673e97e23eac54620cfb913e5ce36c25	refs/tags/v0.36.0^{}
le commit c'est la ligne ^{} (ed142fd), l'autre c'est l'objet tag annoté

CVE la plus grave (scan rapport, exit-code 0) :
│ org.apache.logging.log4j:log4j-core (app.jar) │ CVE-2021-44228 │ CRITICAL │ fixed  │ 2.14.1            │ 2.15.0, 2.3.1, 2.12.2 │ log4j-core: Remote code execution in Log4j 2.x when logs   │
total : 6 HIGH/CRITICAL, 3 dans ubuntu 24.04 (libc-bin, libc6, locales) et 3 dans app.jar (log4j-core, 2 CRITICAL + 1 HIGH)

prédiction après log4j 2.26.1 : toujours rouge, les 3 CVE libc de l'image ubuntu restent (le scan bloque sur tout)
prédiction juste, reste après correction :
│ libc-bin │ CVE-2026-136270 │ HIGH     │ fixed  │ 2.39-0ubuntu8.12  │ 2.39-0ubuntu8.13 │ The OUTPUT_CHARSET environment variable is not sanitized and │
libc-bin, libc6, locales = système de l'image de base (ubuntu 24.04), pas mon code ni une dépendance

SBOM (target/bom.json) :
"purl" : "pkg:maven/org.apache.logging.log4j/log4j-core@2.26.1?type=jar",
2 composants (log4j-core, log4j-api), JUnit est absent car en <scope>test</scope> dans le pom.xml

## TP 11

| PR fusionnée | Version attendue (heure) | Version proposée |
| ------------ | ------------------------ | ---------------- |
| `fix: reject out of range port` | 0.1.1 (10:46) — un fix bouge juste le patch | 0.1.1 (PR #19) |
| `feat: accept a leading v when parsing a version` | 0.2.0 (10:52) — feat bouge le minor, patch à 0 | 0.2.0 (PR #19) |
| `feat!: replace next methods with bump` | 1.0.0 (10:58) — breaking = major, même en 0.x | 1.0.0 (PR #19) |

checks release PR #19 (12:30) : 1 seul, SonarCloud Code Analysis, aucun build ni image
si je la ferme et rouvre : j'en attends 7 comme mes autres PR (build x2, tests x2, image, trivy, sonar)
constaté après réouverture : 7, prédiction juste

tag : v1.0.0
# Changelog

## [1.0.0](https://github.com/Jeremie-pires/ci-cd-tps/compare/v0.1.0...v1.0.0) (2026-12-10)
image.yml pas lancé sur le tag v1.0.0, seulement sur le push main de la fusion (et il n'écoute pas encore les tags)
tag poussé par le job release avec le GITHUB_TOKEN, donc aucun autre workflow ne se réveille

release à la main v0.0.1-test : image.yml lancé sur le tag (mon jeton), image 0.0.1-test publiée
## What's Changed
* fix: reject a trailing dot in a version by @Jeremie-pires in https://github.com/Jeremie-pires/ci-cd-tps/pull/26
* chore(main): release 1.0.2 by @github-actions[bot] in https://github.com/Jeremie-pires/ci-cd-tps/pull/27
le CHANGELOG a en plus le numéro calculé + la date, et range par type (Bug Fixes) avec le lien du commit
les notes listent juste les PR, la PR de release comprise, sans tri ni version calculée
