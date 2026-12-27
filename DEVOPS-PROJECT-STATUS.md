# DevOps Project Status — Validation & Evidence Report

**Repository:** `https://github.com/ahmedmhirsi/DevOps-AppGestionDesProjets`  
**Updated:** 2026-12-27  
**Current Branch:** `feat/jenkins-ci-cd`

---

## 1. Component Validation Matrix

| Component | State | Evidence / Notes |
|---|---|---|
| **Git Repository & Branch** | `STATICALLY VALIDATED` | On `feat/jenkins-ci-cd`, synced with `origin/feat/jenkins-ci-cd`. |
| **Backend Tests (`backend/mvnw.cmd test`)** | `BUILD VALIDATED` | `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS` (`16.663 s`, H2). |
| **Backend & Frontend Docker Images** | `BUILD VALIDATED` | `mhirsiahmed/devops-backend:1.0.0` and `mhirsiahmed/devops-frontend:1.0.0` built cleanly. |
| **Jenkinsfile (`Jenkinsfile`)** | `STATICALLY VALIDATED` | Fixed `Quality Gate` `echo` inside `steps {}` (`51722a3`). |
| **Jenkins Runtime (`http://localhost:8088`)** | `BLOCKED` | Jenkins `2.580.3` started on port `8088` (port `8082` occupied by another local service); stopped at `/login?from=%2F` (requires user sign-in). |
| **SonarQube Server (`http://localhost:9000`)** | `RUNTIME VALIDATED` | `Community Build v26.12.0.136340` UP. Project `DevOps-AppGestionDesProjets` Quality Gate is `Failed` (`0.0%` coverage < `80.0%`). Webhook creation blocked by `sonar.validateWebhooks.allowedAddresses` SSRF check. |
| **Kubernetes Deployment (Minikube)** | `RUNTIME & INTEGRATION VALIDATED` | Minikube `v1.39.0` running (`v1.37.0`). Namespace `devops`: `mysql-pv` (`1Gi`, `hostPath: /data/mysql`) `Bound` to `mysql-pvc`; `mysql` (`1/1`), `backend` (`2/2`), `frontend` (`1/1`) all `Running`. |
| **End-to-End Integration** | `INTEGRATION VALIDATED` | Spring Boot connected to `jdbc:mysql://mysql-service:3306/springdb`, Hibernate created 5 tables in `springdb`, and Nginx `/api/entreprise/all` returned `[]` via `backend-service:8080`. |

---

## 2. Remaining Blockers

1. **Jenkins Login (`http://localhost:8088`)**: User sign-in required to verify plugins/tools/credentials and trigger the pipeline.
2. **SonarQube Webhook**: Requires allowing `host.docker.internal` in `sonar.validateWebhooks.allowedAddresses` (or Ngrok tunnel) before saving `http://host.docker.internal:8088/sonarqube-webhook/`.
3. **SonarQube Quality Gate**: Fails on `0.0%` New Code Coverage (requires `>= 80.0%` or adjusted Quality Gate / JaCoCo + unit tests).
