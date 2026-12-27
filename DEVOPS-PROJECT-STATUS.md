# DevOps Project Status — Validation & Evidence Report

**Repository:** `https://github.com/ahmedmhirsi/DevOps-AppGestionDesProjets`  
**Updated:** 2026-12-27  
**Current Branch:** `feat/jenkins-ci-cd`

---

## 1. Repository Structure

```text
DevOps-AppGestionDesProjets/
├── backend/                        # Spring Boot 4.1.0 (Java 17 in pom.xml, JDK 21 runtime, Maven 3.9.16 wrapper)
│   ├── src/main/                   # Entities, DTOs, repositories, services, controllers, application.properties (MySQL)
│   ├── src/test/                   # BackendApplicationTests.java + H2 in-memory test application.properties
│   ├── Dockerfile                  # Multi-stage: maven:3.9.9-eclipse-temurin-21 -> eclipse-temurin:21-jre-alpine
│   └── pom.xml                     # Includes sonar-maven-plugin 5.1.0.4751
├── frontend/                       # Angular 22 application
│   ├── src/app/services/           # API services using /api/* (proxied via nginx.conf in K8s & proxy.conf.json locally)
│   ├── Dockerfile                  # Multi-stage: node:22-alpine -> nginx:alpine
│   ├── nginx.conf                  # SPA fallback + /api/ reverse proxy to http://backend-service:8080/
│   └── proxy.conf.json             # Local ng serve proxy (/api -> http://localhost:8080)
├── k8s/                            # Kubernetes manifests (namespace: devops)
│   ├── namespace.yaml
│   ├── mysql-deployment.yaml       # PV (mysql-pv, 1Gi hostPath /data/mysql), Secret, PVC, Deployment, ClusterIP Service
│   ├── backend-deployment.yaml     # Deployment (2 replicas, mhirsiahmed/devops-backend:1.0.0), NodePort Service (30081)
│   ├── frontend-deployment.yaml    # Deployment (1 replica, mhirsiahmed/devops-frontend:1.0.0), NodePort Service (30080)
│   ├── spring-config.yaml          # ConfigMap spring-config (SPRING_DATASOURCE_URL)
│   └── spring-secret.yaml          # Secret spring-secret (local untracked manifest with DB credentials)
├── DEVOPS-PROJECT-STATUS.md        # This status & evidence report
└── Jenkinsfile                     # 8-stage Declarative Pipeline (Windows bat + native waitForQualityGate)
```

---

## 2. Component Validation Matrix

| Component | State | Evidence / Notes |
|---|---|---|
| **Git Repository & Branch** | `STATICALLY VALIDATED` | On `feat/jenkins-ci-cd`, synced with `origin/feat/jenkins-ci-cd`. |
| **Backend Tests (`backend/mvnw.cmd test`)** | `BUILD VALIDATED` | Executed `.\mvnw.cmd test`: `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS` (16.663 s) using H2 in-memory DB. |
| **Backend Docker Image** | `BUILD VALIDATED` | `docker build -t mhirsiahmed/devops-backend:1.0.0` succeeded (Docker Engine `29.10.1`). |
| **Frontend Docker Image** | `BUILD VALIDATED` | `docker build -t mhirsiahmed/devops-frontend:1.0.0` succeeded (`ng build --configuration production` + `nginx:alpine`, 15 s). |
| **Jenkinsfile (`Jenkinsfile`)** | `STATICALLY VALIDATED` | Fixed `echo 'Quality Gate completed'` inside `steps {}` in `stage('Quality Gate')`. Preserves all 8 stages, `waitForQualityGate abortPipeline: true`, and Windows `bat` steps. |
| **Jenkins Runtime (`http://localhost:8082`)** | `BLOCKED` | Jenkins is running on port `8082` (HTTP `401` — authentication required). Pipeline execution, credentials, and SonarQube webhook require authenticated Jenkins access. |
| **SonarQube Server (`http://localhost:9000`)** | `RUNTIME VALIDATED` (Service Up) | Docker container `sonarqube:community` is up (`"status":"UP"`). |
| **Kubernetes Manifests (`k8s/`)** | `IMPLEMENTED` | Added `mysql-pv` (`1Gi`, `ReadWriteOnce`, `hostPath: /data/mysql`, `storageClassName: manual`), fixed `spring-secret.yaml` (`SPRING_DATASOURCE_USERNAME` & `SPRING_DATASOURCE_PASSWORD`), removed duplicate `env` in `backend-deployment.yaml`, added Nginx `/api/` proxy + Angular `proxy.conf.json`. |
| **Minikube / Kubernetes Runtime** | `BLOCKED` | `minikube status` reports `host: Stopped`, `kubelet: Stopped`, `apiserver: Stopped`. `kubectl apply --dry-run=client` could not reach API server `127.0.0.1:53885`. |

---

## 3. Fixes Applied in This Session

1. **`Jenkinsfile`**: Moved `echo 'Quality Gate completed'` inside `steps { ... }` in `stage('Quality Gate')`.
2. **`k8s/mysql-deployment.yaml`**: Added `PersistentVolume` `mysql-pv` (`1Gi`, `ReadWriteOnce`, `hostPath: /data/mysql`, `storageClassName: manual`) and matched `storageClassName: manual` on `mysql-pvc`.
3. **`k8s/spring-secret.yaml`**: Replaced double-encoded `mysql-root-password` with `stringData` containing `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` (kept untracked in Git to avoid committing credentials).
4. **`k8s/backend-deployment.yaml`**: Removed redundant `env:` `SPRING_DATASOURCE_URL` block already provided by `envFrom` (`spring-config`).
5. **Frontend Kubernetes + Local Compatibility**:
   - Updated `frontend/src/app/services/*.ts` to use `/api/*` relative paths.
   - Added `location /api/` reverse proxy to `http://backend-service:8080/` in `frontend/nginx.conf`.
   - Added `frontend/proxy.conf.json` and wired it into `frontend/angular.json` (`serve.options.proxyConfig`) so local `ng serve` continues to proxy `/api/*` to `http://localhost:8080/*`.

---

## 4. Remaining Blockers & Next Steps

1. **Jenkins Pipeline Runtime Validation (`http://localhost:8082`)**:
   - Log in to Jenkins on `http://localhost:8082`.
   - Verify plugins (`sonar`, `workflow-aggregator`, `credentials-binding`), tools (`JDK21`, `Maven3`), credentials (`github-devops-credentials`, `dockerhub-credentials`, `sonarqube-token`), and SonarQube server (`SonarQube` -> `http://localhost:9000`).
   - Verify SonarQube webhook points to `http://localhost:8082/sonarqube-webhook/`.
   - Trigger the pipeline on branch `feat/jenkins-ci-cd` and capture console output.
2. **Kubernetes Runtime Validation (Minikube)**:
   - Start Minikube: `d:\devops\minikube.exe start`
   - Load local images if not pushing: `minikube image load mhirsiahmed/devops-backend:1.0.0` and `minikube image load mhirsiahmed/devops-frontend:1.0.0`
   - Apply manifests: `kubectl apply -f k8s/namespace.yaml -f k8s/spring-config.yaml -f k8s/spring-secret.yaml -f k8s/mysql-deployment.yaml -f k8s/backend-deployment.yaml -f k8s/frontend-deployment.yaml`
   - Verify PV/PVC binding, pods (`mysql`, 2x `backend`, `frontend`), services (`30080`, `30081`), and end-to-end API connectivity.
