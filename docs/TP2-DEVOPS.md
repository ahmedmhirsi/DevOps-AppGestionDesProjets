# TP2 DevOps — Docker, Docker Hub et Pipeline Jenkins

## 1. Informations générales

- **Module** : `DEVOPS__4SSA3` (ESPRIT)
- **Dépôt GitHub** : `https://github.com/ahmedmhirsi/DevOps-AppGestionDesProjets`
- **Branche** : `feat/jenkins-ci-cd`
- **Image Docker Hub** : `mhirsiahmed/devops-backend` (`1.0.0`, `latest`)
- **Job Jenkins** : `DevOps-AppGestionDesProjets` (`http://localhost:8080/job/DevOps-AppGestionDesProjets/`)
- **Rapport PDF** : [TP2-DOCKER-DEVOPS.pdf](./TP2-DOCKER-DEVOPS.pdf)

## 2. Les 7 éléments / captures vérifiés

1. **Contenu du `Dockerfile`** : [backend/Dockerfile](../backend/Dockerfile) (multi-stage `maven:3.9.9-eclipse-temurin-21` → `eclipse-temurin:21-jre-alpine`, utilisateur non-root `spring`, port `8080`) + [backend/.dockerignore](../backend/.dockerignore).
2. **Construction locale et `docker images`** : `mhirsiahmed/devops-backend:1.0.0` et `:latest` (ID local `12a51b96bcd7`, `495MB`, contenu `171MB`).
3. **Exécution du conteneur (`docker ps`)** : `devops-backend-container` mappé sur `0.0.0.0:8081->8080/tcp` (pour éviter le conflit avec Jenkins sur `8080`), connecté au conteneur MySQL 8.0 temporaire `tp2-mysql` sur le réseau `tp2-net`.
4. **Test HTTP de l'application Spring Boot** : `GET http://localhost:8081/entreprise/all` → **`200 OK`**, corps `[]`. Conteneurs et réseau de test nettoyés ensuite (`docker stop`, `docker rm`, `docker network rm`).
5. **Publication sur Docker Hub** : tags `1.0.0` et `latest` actifs sur `https://hub.docker.com/r/mhirsiahmed/devops-backend/tags` (`linux/amd64`, taille compressée `163.4 MB`, digest manifeste `1807d5c37093`, digest liste Build `#5` : `sha256:76f93b3301974750d24594805e70dd72afac1b090e5f234cd4ea41d8c397c586`).
6. **Code Groovy des 2 stages ajoutés** : `Docker Image Build` et `Docker Hub Push` ajoutés dans [Jenkinsfile](../Jenkinsfile) avec `withCredentials` (`dockerhub-credentials`, masqué dans les logs) et `docker logout`, en préservant les 5 stages du TP1.
7. **Exécution réussie des 7 stages dans Jenkins (Build `#5`)** :
   - URL : `http://localhost:8080/job/DevOps-AppGestionDesProjets/5/`
   - Déclencheur : `Started by GitHub push by ahmedmhirsi` (commit `6b48c45`)
   - Durée : `2 min 7 sec` — Statut final : **`SUCCESS`**
   - Stages : `Checkout`, `Clean`, `Test` (`1/1`), `Package`, `Archive` (`backend-1.0.0.jar`, `49,97 MiB`, MD5 `f79af64524156dabf24550c6a5a7caeb`), `Docker Image Build`, `Docker Hub Push` — tous **`SUCCESS`**.
