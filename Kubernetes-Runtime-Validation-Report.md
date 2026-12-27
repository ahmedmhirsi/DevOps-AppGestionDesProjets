# Kubernetes Runtime Validation Report (Atelier 8)

**Date:** 2026-12-27  
**Cluster:** Minikube `v1.39.0` (Docker driver, Kubernetes `v1.37.0`)  
**Namespace:** `devops`

---

## 1. Cluster & Image Verification

- **Minikube Status:** `host: Running`, `kubelet: Running`, `apiserver: Running`, `kubeconfig: Configured`
- **Node:** `minikube   Ready   control-plane   v1.37.0`
- **Docker Images Loaded:**
  - `mhirsiahmed/devops-backend:1.0.0` (built & loaded into Minikube)
  - `mhirsiahmed/devops-frontend:1.0.0` (built with Nginx `/api/` proxy & loaded into Minikube)
  - `mysql:8.0`

---

## 2. Deployed Resources (`kubectl get pv,pvc,pods,deployments,services -n devops`)

### PersistentVolume & PersistentVolumeClaim
- `pv/mysql-pv`: `1Gi`, `RWO`, `Retain`, `Bound` to `devops/mysql-pvc`, `storageClassName: manual`, `hostPath: /data/mysql`
- `pvc/mysql-pvc`: `Bound` to `mysql-pv`, `1Gi`, `RWO`, `storageClassName: manual`

### Deployments & Pods
| Deployment | Replicas | Status | Image |
|---|---|---|---|
| `mysql` | `1/1` | `Running` | `mysql:8.0` |
| `backend` | `2/2` | `Running` (endpoints `10.244.0.9:8080`, `10.244.0.12:8080`) | `mhirsiahmed/devops-backend:1.0.0` |
| `frontend` | `1/1` | `Running` (`10.244.0.10:80`) | `mhirsiahmed/devops-frontend:1.0.0` |

### Services
| Service | Type | ClusterIP | Port(s) |
|---|---|---|---|
| `mysql-service` | `ClusterIP` | `10.110.48.51` | `3306/TCP` |
| `backend-service` | `NodePort` | `10.98.124.141` | `8080:30081/TCP` |
| `frontend-service` | `NodePort` | `10.108.169.42` | `80:30080/TCP` |

### Configuration & Secrets
- `configmap/spring-config`: `SPRING_DATASOURCE_URL=jdbc:mysql://mysql-service:3306/springdb?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true`
- `secret/spring-secret`: `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
- `secret/mysql-secret`: `mysql-root-password`, `mysql-database` (`springdb`)

---

## 3. Integration & Runtime Evidence

1. **Spring Boot -> MySQL Connectivity (`kubectl logs deployment/backend -n devops`):**
   - `HikariPool-1 - Start completed.`
   - `Database JDBC URL [jdbc:mysql://mysql-service:3306/springdb?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true]`
   - `Database version: 8.0.46`
   - `Tomcat started on port 8080 (http) with context path '/'`
   - `Started BackendApplication in 22.062 seconds`

2. **MySQL Schema Creation (`springdb`):**
   Verified via `kubectl exec deployment/mysql -n devops -- mysql ... -e "USE springdb; SHOW TABLES;"`:
   - `entreprises`
   - `equipes`
   - `equipes_projets`
   - `projets`
   - `projets_detailles`

3. **Frontend Nginx & `/api/` Reverse Proxy -> Backend -> MySQL:**
   - `GET http://127.0.0.1:80/` inside `frontend` pod returned Angular `index.html` (`<title>Frontend</title>`).
   - `GET http://127.0.0.1:80/api/entreprise/all` inside `frontend` pod proxied through Nginx to `backend-service:8080/entreprise/all` and returned `[]`.

---

## 4. Verdict

**RUNTIME & INTEGRATION VALIDATED** — All Kubernetes resources in namespace `devops` (`mysql-pv`, `mysql-pvc`, `mysql`, 2x `backend`, `frontend`, `mysql-service`, `backend-service` NodePort `30081`, `frontend-service` NodePort `30080`) are running and communicating end-to-end.
