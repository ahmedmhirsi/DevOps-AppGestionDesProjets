# DevOps Project Status — Validation & Evidence Report

**Repository:** `https://github.com/ahmedmhirsi/DevOps-AppGestionDesProjets`  
**Updated:** 2026-12-27  
**Current Branch:** `feat/jenkins-ci-cd`

---

## 1. Component Validation Matrix

| Component | State | Evidence / Notes |
|---|---|---|
| **Git Repository & Branch** | `STATICALLY VALIDATED` | On `feat/jenkins-ci-cd`, synced with `origin/feat/jenkins-ci-cd`. |
| **Backend Tests & JaCoCo (`backend/mvnw.cmd test`)** | `BUILD VALIDATED` | `Tests run: 6, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`. JaCoCo `0.8.12`: **88.89% line coverage** (`88` covered, `11` missed), `target/site/jacoco/jacoco.xml` generated. |
| **Backend & Frontend Docker Images** | `BUILD VALIDATED` | `mhirsiahmed/devops-backend:1.0.0` and `mhirsiahmed/devops-frontend:1.0.0` built cleanly. |
| **Jenkinsfile (`Jenkinsfile`)** | `STATICALLY VALIDATED` | Fixed `Quality Gate` `echo` inside `steps {}` (`51722a3`). |
| **SonarQube Server & Webhook (`http://localhost:9000`)** | `RUNTIME VALIDATED` | `Community Build v26.12.0.136340` UP. `sonar.validateWebhooks.allowedAddresses` configured (`192.168.0.0/16`, `172.16.0.0/12`); webhook `Jenkins` -> `http://host.docker.internal:8088/sonarqube-webhook/` saved. |
| **Jenkins Runtime (`http://localhost:8088`)** | `BLOCKED` | Jenkins `2.580.3` running on port `8088`; stopped at `/login?from=%2F` (requires user sign-in). |
| **Kubernetes Deployment (Minikube)** | `RUNTIME & INTEGRATION VALIDATED` | Deployed & tested in namespace `devops`: `mysql-pv` `Bound` to `mysql-pvc`, `mysql` (`1/1`), `backend` (`2/2`), `frontend` (`1/1`), `springdb` 5 tables created, Nginx `/api/entreprise/all` -> `[]`. (Minikube later stopped to free host RAM for Maven/JaCoCo.) |

---

## 2. Remaining External Blocker

- **Jenkins Authentication (`http://localhost:8088`)**: Requires user sign-in to verify Jenkins plugins/tools/credentials and trigger the 8-stage pipeline.
