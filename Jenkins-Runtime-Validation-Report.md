# Jenkins Runtime Validation Report

**Date:** 2026-12-27  
**Jenkins Version:** `2.580.3` (started via `D:\devops\jenkins.war --httpPort=8088`, since port `8082` was occupied by another local service)  
**SonarQube Version:** `Community Build v26.12.0.136340` (`http://localhost:9000`, Docker container `sonarqube:community`)

---

## 1. Observed Runtime Status

| Component | Status | Evidence |
|---|---|---|
| **Local Maven Tests (`backend/mvnw.cmd test`)** | `BUILD VALIDATED` | `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS` (`16.663 s`) |
| **Backend Docker Build** | `BUILD VALIDATED` | `docker build -t mhirsiahmed/devops-backend:1.0.0` succeeded |
| **Frontend Docker Build** | `BUILD VALIDATED` | `docker build -t mhirsiahmed/devops-frontend:1.0.0` succeeded (`15 s`) |
| **Jenkins Web UI (`http://localhost:8088`)** | `BLOCKED (Login Required)` | Reached `http://localhost:8088/login?from=%2F` ("Sign in to Jenkins"). Stopped without bypassing authentication. |
| **SonarQube Server (`http://localhost:9000`)** | `RUNTIME VALIDATED` | Logged in as admin; project `DevOps-AppGestionDesProjets` exists. |
| **SonarQube Quality Gate** | `FAILED` (Last Analysis) | `Coverage on New Code: 0.0% < 80.0%` (`32` new lines to cover). `0` new issues, `0.0%` duplications, `0` security hotspots. |
| **SonarQube Webhook** | `BLOCKED (SSRF Validation)` | `POST /api/webhooks/create` for `http://host.docker.internal:8088/sonarqube-webhook/` returned HTTP `400`: private/local addresses blocked unless `sonar.validateWebhooks.allowedAddresses` is configured (or Ngrok is used). |

---

## 2. Jenkinsfile Static Verification

- **Branch:** `feat/jenkins-ci-cd`
- **Stages (8):** `Checkout` -> `Build` -> `Test` -> `SonarQube Analysis` -> `Quality Gate` -> `Docker Image Build` -> `Docker Hub Push` -> `Archive`
- **Fix Applied (`51722a3`):** Moved `echo 'Quality Gate completed'` inside `steps { ... }` in `stage('Quality Gate')`.
- **Quality Gate Step:** Uses native `timeout(time: 5, unit: 'MINUTES') { waitForQualityGate abortPipeline: true }`.

---

## 3. Exact Steps to Unblock Jenkins Pipeline Execution

1. **Log in to Jenkins** at `http://localhost:8088` (or free port `8082` and restart `start_jenkins8082.bat`).
2. **Verify Jenkins Configuration:**
   - **Tools:** `JDK21` and `Maven3`
   - **Credentials:** `github-devops-credentials`, `dockerhub-credentials`, `sonarqube-token`
   - **System -> SonarQube servers:** `SonarQube` pointing to `http://localhost:9000`
3. **Allow SonarQube Webhook:**
   - In SonarQube (`http://localhost:9000/admin/settings`), set `sonar.validateWebhooks.allowedAddresses` to allow `host.docker.internal` (or use Ngrok `ngrok http 8088`), then create webhook `http://host.docker.internal:8088/sonarqube-webhook/` at `http://localhost:9000/admin/webhooks`.
4. **Trigger Build:** Run **Build Now** on `DevOps-AppGestionDesProjets` (`*/feat/jenkins-ci-cd`) and verify all 8 stages.
