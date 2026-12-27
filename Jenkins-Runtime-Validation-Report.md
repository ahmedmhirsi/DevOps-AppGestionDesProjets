# Jenkins Runtime Validation Report

**Date:** 2026-12-27  
**Jenkins Version:** `2.580.3` (`http://localhost:8088`, started via `D:\devops\jenkins.war --httpPort=8088`)  
**SonarQube Version:** `Community Build v26.12.0.136340` (`http://localhost:9000`)

---

## 1. Observed Runtime Status

| Component | Status | Evidence |
|---|---|---|
| **Local Maven Tests & JaCoCo (`backend/mvnw.cmd test`)** | `BUILD VALIDATED` | `Tests run: 6, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS` (`17.017 s`). `jacoco:0.8.12:report` generated `target/site/jacoco/jacoco.xml` with **88.89% line coverage** (`88` covered, `11` missed). |
| **Backend & Frontend Docker Builds** | `BUILD VALIDATED` | `mhirsiahmed/devops-backend:1.0.0` and `mhirsiahmed/devops-frontend:1.0.0` built cleanly. |
| **SonarQube Server (`http://localhost:9000`)** | `RUNTIME VALIDATED` | Logged in as admin; project `DevOps-AppGestionDesProjets` exists. |
| **SonarQube Webhook** | `RUNTIME VALIDATED (Configured)` | Added `192.168.0.0/16` and `172.16.0.0/12` to `sonar.validateWebhooks.allowedAddresses` in Security Settings; created webhook `Jenkins` -> `http://host.docker.internal:8088/sonarqube-webhook/`. |
| **Jenkins Web UI (`http://localhost:8088`)** | `BLOCKED (Login Required)` | Reached `http://localhost:8088/login?from=%2F` ("Sign in to Jenkins"). Stopped without bypassing authentication. |

---

## 2. Coverage Fix Summary

- **Root Cause of 0.0% Coverage:** `backend/pom.xml` had no `jacoco-maven-plugin` and only `BackendApplicationTests.contextLoads()`.
- **Fix Applied:**
  - Added `jacoco-maven-plugin:0.8.12` (`prepare-agent` + `report` in `test` phase) and `sonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml` in `backend/pom.xml`.
  - Configured `maven-surefire-plugin` `<argLine>@{argLine} -Xms64m -Xmx256m</argLine>` for bounded JVM memory.
  - Added `ServiceTests.java` (3 Mockito unit tests covering all 4 services) and `ControllerIntegrationTests.java` (2 MockMvc integration tests covering all 4 REST controllers with H2).
  - Measured JaCoCo line coverage: **88.89%** (exceeds the 80% SonarQube Quality Gate).

---

## 3. Exact Remaining Step to Complete Jenkins Execution

1. Sign in to Jenkins at `http://localhost:8088` with your Jenkins credentials.
2. Verify `JDK21`, `Maven3`, `github-devops-credentials`, `dockerhub-credentials`, `sonarqube-token`, and `SonarQube` server configuration.
3. Trigger **Build Now** on `DevOps-AppGestionDesProjets` (`*/feat/jenkins-ci-cd`) to execute all 8 stages (including `mvn sonar:sonar` ingesting `target/site/jacoco/jacoco.xml` and `waitForQualityGate`).
