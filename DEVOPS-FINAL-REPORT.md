# DevOps Final Report — DevOps-AppGestionDesProjets

**Repository:** `https://github.com/ahmedmhirsi/DevOps-AppGestionDesProjets`  
**Branch:** `feat/jenkins-ci-cd`  
**Date:** 2026-12-27

---

## 1. Project Architecture & Technologies

- **Frontend:** Angular 22 (`frontend/`), multi-stage `node:22-alpine` -> `nginx:alpine` (`mhirsiahmed/devops-frontend:1.0.0`), Nginx SPA routing + `/api/` reverse proxy to `http://backend-service:8080/`.
- **Backend:** Spring Boot 4.1.0 (`backend/`), JDK 21, Maven 3.9.16 wrapper, multi-stage `maven:3.9.9-eclipse-temurin-21` -> `eclipse-temurin:21-jre-alpine` (`mhirsiahmed/devops-backend:1.0.0`), H2 for unit tests, MySQL 8.0 for runtime.
- **Database:** MySQL 8.0 (`mysql:8.0`) in Kubernetes with `PersistentVolume` (`mysql-pv`, `1Gi`, `ReadWriteOnce`, `hostPath: /data/mysql`) and `PersistentVolumeClaim` (`mysql-pvc`).
- **CI/CD & Code Quality:** Jenkins `2.580.3` Declarative Pipeline (`Jenkinsfile`) + SonarQube `v26.12.0.136340` (`sonar-maven-plugin:5.1.0.4751`).
- **Orchestration:** Kubernetes on Minikube `v1.39.0` (Kubernetes `v1.37.0`), namespace `devops`.

---

## 2. Jenkins Pipeline & SonarQube Integration

- **8 Stages in `Jenkinsfile`:** `Checkout` -> `Build` -> `Test` -> `SonarQube Analysis` -> `Quality Gate` -> `Docker Image Build` -> `Docker Hub Push` -> `Archive`.
- **Key Fix (`51722a3`):** Moved `echo 'Quality Gate completed'` inside `steps {}` in `stage('Quality Gate')` alongside `waitForQualityGate abortPipeline: true`.
- **Runtime Status:**
  - `backend/mvnw.cmd test`: `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`.
  - Jenkins `2.580.3` started on `http://localhost:8088` (blocked at login page — requires user credentials).
  - SonarQube `http://localhost:9000` is UP; project `DevOps-AppGestionDesProjets` has `0` new issues and `0.0%` duplications, but Quality Gate is `Failed` due to `0.0%` coverage on new code (`< 80.0%`). Webhook creation (`http://host.docker.internal:8088/sonarqube-webhook/`) is blocked by SonarQube SSRF validation (`sonar.validateWebhooks.allowedAddresses`).

---

## 3. Kubernetes Architecture & Runtime Evidence (Atelier 8)

All resources deployed and verified in namespace `devops`:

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

# 4. Access services in browser
d:\devops\minikube.exe service frontend-service --url -n devops
d:\devops\minikube.exe service backend-service --url -n devops
```

---

## 5. Git Commits (Branch `feat/jenkins-ci-cd`)

- `51722a3` — `fix(ci): move Quality Gate echo inside steps block in Jenkinsfile`
- `f2274ec` — `fix(k8s): add mysql PV, clean backend env, and add frontend /api proxy`
- `e3ba81f` — `docs: update DEVOPS-PROJECT-STATUS.md with validation evidence`
- Plus the documentation update commit for `Kubernetes-Runtime-Validation-Report.md`, `Jenkins-Runtime-Validation-Report.md`, `DEVOPS-PROJECT-STATUS.md`, and `DEVOPS-FINAL-REPORT.md`.

---

## 6. Remaining Blockers

1. **Jenkins Pipeline Execution**: Requires logging into Jenkins at `http://localhost:8088` (and configuring `sonar.validateWebhooks.allowedAddresses` or Ngrok for the SonarQube webhook).
2. **SonarQube Quality Gate**: Fails at `0.0%` coverage unless unit test coverage (`>= 80%`) with JaCoCo is added or the Quality Gate threshold is adjusted.
