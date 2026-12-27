# DevOps Final Report — DevOps-AppGestionDesProjets

**Repository:** `https://github.com/ahmedmhirsi/DevOps-AppGestionDesProjets`  
**Branch:** `feat/jenkins-ci-cd`  
**Date:** 2026-12-27

---

## 1. Project Architecture & Technologies

- **Frontend:** Angular 22 (`frontend/`), multi-stage `node:22-alpine` -> `nginx:alpine` (`mhirsiahmed/devops-frontend:1.0.0`), Nginx SPA routing + `/api/` reverse proxy to `http://backend-service:8080/`.
- **Backend:** Spring Boot 4.1.0 (`backend/`), JDK 21, Maven 3.9.16 wrapper, multi-stage `maven:3.9.9-eclipse-temurin-21` -> `eclipse-temurin:21-jre-alpine` (`mhirsiahmed/devops-backend:1.0.0`), H2 for tests, MySQL 8.0 for runtime.
- **Database:** MySQL 8.0 (`mysql:8.0`) in Kubernetes with `PersistentVolume` (`mysql-pv`, `1Gi`, `ReadWriteOnce`, `hostPath: /data/mysql`) and `PersistentVolumeClaim` (`mysql-pvc`).
- **CI/CD & Code Quality:** Jenkins `2.580.3` Declarative Pipeline (`Jenkinsfile`) + SonarQube `v26.12.0.136340` (`sonar-maven-plugin:5.1.0.4751`, `jacoco-maven-plugin:0.8.12`).
- **Orchestration:** Kubernetes on Minikube `v1.39.0` (Kubernetes `v1.37.0`), namespace `devops`.

---

## 2. Testing, JaCoCo Coverage & SonarQube Integration

- **Unit & Integration Tests (`backend/mvnw.cmd test`):**
  - `BackendApplicationTests` (1 test), `ServiceTests` (3 Mockito tests), `ControllerIntegrationTests` (2 MockMvc+H2 tests) -> **6/6 passed** (`0` failures, `0` errors, `0` skipped).
  - **JaCoCo (`0.8.12`):** `target/site/jacoco/jacoco.xml` generated with **88.89% line coverage** (`88` covered, `11` missed), exceeding the 80% Quality Gate threshold.
- **SonarQube (`http://localhost:9000`):**
  - `sonar.validateWebhooks.allowedAddresses` updated with `192.168.0.0/16` and `172.16.0.0/12`.
  - Webhook `Jenkins` (`http://host.docker.internal:8088/sonarqube-webhook/`) created and saved.
- **Jenkins (`http://localhost:8088`):**
  - Jenkins `2.580.3` running on port `8088`; `Jenkinsfile` syntax fixed (`51722a3`).
  - Pipeline execution blocked at `/login?from=%2F` awaiting user sign-in.

---

## 3. Kubernetes Architecture & Runtime Evidence (Atelier 8)

All resources deployed and runtime-validated in namespace `devops`:

| Resource | Name | Details / Runtime Evidence |
|---|---|---|
| **Namespace** | `devops` | Active |
| **PersistentVolume** | `mysql-pv` | `1Gi`, `RWO`, `hostPath: /data/mysql`, `storageClassName: manual`, **Bound** |
| **PersistentVolumeClaim** | `mysql-pvc` | `1Gi`, `RWO`, `storageClassName: manual`, **Bound** to `mysql-pv` |
| **ConfigMap** | `spring-config` | `SPRING_DATASOURCE_URL=jdbc:mysql://mysql-service:3306/springdb?...` |
| **Secrets** | `mysql-secret`, `spring-secret` | `spring-secret` provides `SPRING_DATASOURCE_USERNAME` & `SPRING_DATASOURCE_PASSWORD` (untracked in Git) |
| **MySQL** | `deployment/mysql`, `mysql-service` | `1/1 Running`, `ClusterIP 10.110.48.51:3306`, `springdb` initialized with 5 tables |
| **Backend** | `deployment/backend`, `backend-service` | `2/2 Running`, `NodePort 30081`, HikariPool connected to `mysql-service:3306/springdb` |
| **Frontend** | `deployment/frontend`, `frontend-service` | `1/1 Running`, `NodePort 30080`, Nginx serves Angular + proxies `/api/entreprise/all` -> `[]` |

---

## 4. Reproducible Deployment Commands

```powershell
# 1. Start Minikube & load images
d:\devops\minikube.exe start --driver=docker
d:\devops\minikube.exe image load mhirsiahmed/devops-backend:1.0.0
d:\devops\minikube.exe image load mhirsiahmed/devops-frontend:1.0.0

# 2. Deploy Kubernetes manifests
kubectl apply -f k8s/namespace.yaml -f k8s/spring-config.yaml -f k8s/spring-secret.yaml -f k8s/mysql-deployment.yaml -f k8s/backend-deployment.yaml -f k8s/frontend-deployment.yaml

# 3. Verify pods, PV/PVC, and services
kubectl get pv,pvc,pods,deployments,services -n devops
```

---

## 5. Remaining Blocker

- **Jenkins Sign-In (`http://localhost:8088`)**: Log in to Jenkins, verify credentials/tools, and click **Build Now** on `DevOps-AppGestionDesProjets` (`*/feat/jenkins-ci-cd`) to complete the live 8-stage pipeline run.
