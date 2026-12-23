# TP1 DevOps — Rapport d'implémentation et de vérification

## 1. Objectif du TP

Mettre en place et vérifier une chaîne d'intégration continue (CI) avec **GitHub**, **Jenkins** et **Maven** pour l'application backend Spring Boot du projet `DevOps-AppGestionDesProjets`, à partir du dépôt d'origine du professeur vers un dépôt GitHub indépendant.

---

## 2. Architecture du projet et dépôts Git

- **Dépôt d'origine (professeur, non modifié)** : `https://github.com/Alaa-Rami/DevOps-AppGestionDesProjets`
- **Dépôt personnel (indépendant)** : `https://github.com/ahmedmhirsi/DevOps-AppGestionDesProjets`
- **Branche de travail** : `feat/jenkins-ci-cd`

```text
DevOps-AppGestionDesProjets/
├── Jenkinsfile                         # Pipeline déclaratif Jenkins (5 stages)
├── README.md                           # Documentation générale du projet
├── docs/
│   └── TP1-DEVOPS.md                   # Présent rapport TP1
├── backend/                            # Backend Spring Boot 4.1.0 ciblé par le pipeline
│   ├── pom.xml                         # Dépendances (MySQL runtime, H2 test)
│   ├── mvnw / mvnw.cmd                 # Maven Wrapper 3.9.16
│   └── src/
│       ├── main/resources/application.properties   # Configuration MySQL (inchangée)
│       └── test/resources/application.properties   # Configuration H2 en mémoire pour les tests
└── frontend/                           # Application Angular 22
```

> **Remarque sur la structure initiale** : le dépôt initial contient également un sous-dossier `backend/backend/` issu du dépôt d'origine. Le pipeline Jenkins cible explicitement le module `backend/` à l'aide de `dir('backend')`.

### Flux CI mis en place

```text
GitHub (feat/jenkins-ci-cd)
        │
        ▼ (Checkout SCM via github-devops-credentials)
Jenkins Pipeline (DevOps-AppGestionDesProjets)
        │
        ├── 1. Checkout  (git checkout branche feat/jenkins-ci-cd)
        ├── 2. Clean     (mvn clean dans backend/)
        ├── 3. Test      (mvn test sur base H2 en mémoire)
        ├── 4. Package   (mvn package -DskipTests → backend/target/backend-1.0.0.jar)
        └── 5. Archive   (archivage + empreinte MD5 sur Jenkins)
```

---

## 3. Outils et versions vérifiés

| Composant | Version / Détail vérifié | Emplacement / Remarque |
|---|---|---|
| Système d'exploitation | Windows 11 (`amd64`) | Nœud intégré Jenkins (`Built-In Node`, 2 exécuteurs) |
| Java JDK | Eclipse Adoptium Temurin `21.0.13.1+2-LTS` | `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot` |
| Apache Maven | `3.9.16` | `C:\Users\SamirMEP\.m2\wrapper\dists\apache-maven-3.9.16\0daed3be3ebd1c706f0e69e8b07c6b73f5cc4ea3dfce72a8d0ec2e849ca2ddb0` |
| Git | `2.45.1.windows.1` | Client Git système |
| Jenkins | `2.580.3` | `http://localhost:8080` (démarré via `jenkins.war` avec JDK 21) |
| Spring Boot | `4.1.0` (`java.version` cible `17`) | Module `tn.esprit:backend:1.0.0` |
| ngrok | `3.39.17` | `D:\devops\ngrok.exe` (installé pour le tunnel webhook) |

---

## 4. Configuration Jenkins

### 4.1 Authentification et sécurité

- L'accès administrateur à Jenkins (`http://localhost:8080`, utilisateur `admin`) a été restauré sans désactiver la sécurité (`HudsonPrivateSecurityRealm` et `FullControlOnceLoggedInAuthorizationStrategy` restent actifs).
- Plugins principaux vérifiés dans `C:\Users\SamirMEP\.jenkins\plugins` : `git`, `git-client`, `github`, `github-api`, `github-branch-source`, `workflow-aggregator` (Pipeline), `pipeline-model-definition`, `ws-cleanup`.

### 4.2 Configuration des outils (*Manage Jenkins → Tools*)

L'audit initial a révélé que `Maven3` avait été configuré par erreur dans la section **JDK** et que la section **Maven** était vide. La configuration a été corrigée et sauvegardée dans Jenkins :

- **JDK** :
  - Nom : `JDK21`
  - *Install automatically* : décoché
  - `JAVA_HOME` : `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot`
- **Maven** :
  - Nom : `Maven3`
  - *Install automatically* : décoché
  - `MAVEN_HOME` : `C:\Users\SamirMEP\.m2\wrapper\dists\apache-maven-3.9.16\0daed3be3ebd1c706f0e69e8b07c6b73f5cc4ea3dfce72a8d0ec2e849ca2ddb0`

### 4.3 Configuration du job Pipeline

Le job `DevOps-AppGestionDesProjets` a été recréé proprement via l'interface Jenkins (l'ancien fichier XML sur disque n'étant pas chargé par Jenkins et ne contenant aucun historique de build) :

- **Nom du job** : `DevOps-AppGestionDesProjets`
- **Type** : Pipeline
- **Projet GitHub** : `https://github.com/ahmedmhirsi/DevOps-AppGestionDesProjets/`
- **Déclencheur (*Build Triggers*)** : `GitHub hook trigger for GITScm polling` (coché)
- **Définition** : *Pipeline script from SCM*
- **SCM** : Git
- **Repository URL** : `https://github.com/ahmedmhirsi/DevOps-AppGestionDesProjets.git`
- **Credentials** : `github-devops-credentials`
- **Branch Specifier** : `*/feat/jenkins-ci-cd`
- **Script Path** : `Jenkinsfile`

---

## 5. Gestion des identifiants GitHub

- **ID de l'identifiant** : `github-devops-credentials`
- **Type** : *Username with password*
- **Nom d'utilisateur configuré** : `github-devops-user`
- **Portée** : *System → Global*
- **Sécurité** : aucun mot de passe, jeton GitHub (PAT), secret administrateur Jenkins ou authtoken `ngrok` n'est stocké dans le code source, dans `Jenkinsfile` ou dans la présente documentation.

---

## 6. Jenkinsfile et correctifs appliqués

### 6.1 Problèmes initiaux identifiés et corrigés (commit `8a6b425`)

1. `agent { label 'windows' }` remplacé par `agent any` (le nœud intégré Jenkins ne possède pas le label `windows`).
2. Bloc invalide `environments { ... }` avec séparateur Unix `:` remplacé par le bloc déclaratif standard `tools { jdk 'JDK21'; maven 'Maven3' }`.
3. Commandes `sh 'mvn ...'` remplacées par `bat 'mvn ...'` à l'intérieur de `dir('backend') { ... }`, car le `pom.xml` se trouve dans `backend/` et l'agent s'exécute sous Windows 11.
4. Ajout de la dépendance `com.h2database:h2` (`<scope>test</scope>`) dans `backend/pom.xml` et création de `backend/src/test/resources/application.properties` (`jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1`) afin que `BackendApplicationTests` s'exécute sans dépendance à MySQL, tout en conservant intacte la configuration MySQL dans `backend/src/main/resources/application.properties`.

### 6.2 Les 5 stages du pipeline

1. **Checkout** : `checkout scm` — récupération du dépôt sur la branche `feat/jenkins-ci-cd`.
2. **Clean** : `dir('backend') { bat 'mvn clean' }` — nettoyage du répertoire `backend/target`.
3. **Test** : `dir('backend') { bat 'mvn test' }` — compilation et exécution des tests JUnit 5 avec base H2 en mémoire.
4. **Package** : `dir('backend') { bat 'mvn package -DskipTests' }` — création et repackaging Spring Boot du JAR exécutable.
5. **Archive** : `archiveArtifacts artifacts: 'backend/target/*.jar', allowEmptyArchive: false, fingerprint: true` — archivage et calcul d'empreinte sur Jenkins.
- **Post-actions** : `cleanWs()` (`always`) et messages de statut (`success` / `failure`).

---

## 7. Résultats réels d'exécution Jenkins (Build `#1`)

Le pipeline a été exécuté manuellement via **Build Now** sur `http://localhost:8080/job/DevOps-AppGestionDesProjets/`.

- **Numéro de build** : `#1`
- **Date et heure de démarrage** : 23 décembre 2026 à `19:19:47`
- **Durée totale** : `1 min 23 sec`
- **Statut final** : **`SUCCESS`** (`Finished: SUCCESS`)
- **Commit vérifié** : `8a6b4254b9bd83b9d54d3fe4108448a1df8b9d0f` (`refs/remotes/origin/feat/jenkins-ci-cd`)

### Résultat détaillé des 5 stages

| Stage | Commande / Action exécutée | Résultat | Détail observé dans Console Output / Stage View |
|---|---|---|---|
| 1. `Checkout` | `checkout scm` | **SUCCESS** | Clonage/fetch avec `github-devops-credentials`, message `Checkout completed successfully` |
| 2. `Clean` | `mvn clean` dans `backend/` | **SUCCESS** | `BUILD SUCCESS` (`1.656 s`), message `Clean completed successfully` |
| 3. `Test` | `mvn test` dans `backend/` | **SUCCESS** | 21 sources main + 1 test compilés ; `BackendApplicationTests` sur H2 : `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`, `29.591 s`) |
| 4. `Package` | `mvn package -DskipTests` dans `backend/` | **SUCCESS** | Génération et repackaging Spring Boot de `backend\target\backend-1.0.0.jar` (`BUILD SUCCESS`, `6.675 s`) |
| 5. `Archive` | `archiveArtifacts` | **SUCCESS** | Artefact archivé avec empreinte, message `Artifact archived` (`cleanWs` exécuté ensuite en post-action) |

---

## 8. Vérification de l'artefact archivé

- **Chemin de l'artefact archivé** : `backend/target/backend-1.0.0.jar`
- **Taille affichée par Jenkins** : `49,97 MiB` (`52 398 166` octets lors du build Maven local)
- **Empreinte MD5 Jenkins** : `2242b12f51331ff4bdd26822438bfdea`
- **URL d'accès Jenkins** : `http://localhost:8080/job/DevOps-AppGestionDesProjets/1/artifact/backend/target/backend-1.0.0.jar`
- L'artefact est visible et téléchargeable depuis la page du build `#1` ainsi que sous *Last Successful Artifacts* sur la page du job.

---

## 9. Webhook GitHub et tunnel `ngrok`

### 9.1 Configuration vérifiée

- Endpoint webhook Jenkins local : `http://localhost:8080/github-webhook/`
- Côté Jenkins : l'option `GitHub hook trigger for GITScm polling` est activée sur le job `DevOps-AppGestionDesProjets`.
- Tunnel `ngrok` (`3.39.17`) actif :
  - Commande : `D:\devops\ngrok.exe http 8080`
  - URL publique active : `https://compare-dreamt-chosen.ngrok-free.dev`
  - Redirection : `https://compare-dreamt-chosen.ngrok-free.dev -> http://localhost:8080`
- Webhook GitHub configuré (`https://github.com/ahmedmhirsi/DevOps-AppGestionDesProjets/settings/hooks`) :
  - **ID du webhook** : `728981190`
  - **Payload URL** : `https://compare-dreamt-chosen.ngrok-free.dev/github-webhook/`
  - **Content type** : `application/json`
  - **SSL verification** : Activée
  - **Événement** : *Just the push event*
  - **Statut** : Actif (`Last delivery was successful.`)

### 9.2 Incident initial résolu (TLS Kaspersky)

Lors des premiers essais, `ngrok` échouait à se connecter à `connect.ngrok-agent.com:443` en raison de l'inspection HTTPS locale par **Kaspersky Endpoint Security** (`KES.12.5.0`, tâche `httpscan`), qui injectait un certificat contenant une extension X.509 dupliquée (`OID 2.5.29.35`). Après correction par l'utilisateur, le tunnel `ngrok` est passé en statut `online` et a pu relayer le trafic GitHub vers Jenkins.

### 9.3 Livraison webhook initiale (`ping`) vérifiée

- **Delivery ID** : `1e85d5e2-ff01-11f1-9397-348005449cb8`
- **Événement** : `ping`
- **Date** : `2026-12-23 19:46:14` (`Wed, 23 Dec 2026 18:46:10 GMT`)
- **Code HTTP** : **`200`**
- **Durée** : `4,03 s`
- **En-tête serveur** : `Server: Jetty(12.1.14)` (`Content-Length: 0`, `X-Content-Type-Options: nosniff`)

### 9.4 Test de déclenchement automatique sur `git push` (Build `#2`) — VÉRIFIÉ

Un commit de test réel (`3e996a5` — `docs(tp1): document ngrok webhook setup and ping delivery`) a été poussé sur `origin/feat/jenkins-ci-cd` afin de valider la chaîne complète de bout en bout.

#### Livraison du webhook `push` côté GitHub

- **Delivery ID** : `8fb300be-ff01-11f1-8cae-64f35b534ab4`
- **Événement** : `push` (commit `3e996a53d2275212b7d7bcee47cdd62bb51dc1b4`)
- **Date** : `2026-12-23 19:49:21` (`Wed, 23 Dec 2026 18:49:20 GMT`)
- **Code HTTP** : **`200`** (`Server: Jetty(12.1.14)`)
- **Durée** : `0,97 s`

#### Exécution automatique Jenkins Build `#2`

- **URL du build** : `http://localhost:8080/job/DevOps-AppGestionDesProjets/2/`
- **Cause de déclenchement** : `Started by GitHub push by ahmedmhirsi`
- **Démarrage** : 23 décembre 2026 à `19:49:30`
- **Durée totale** : `1 min 15 sec`
- **Statut final** : **`SUCCESS`** (`Finished: SUCCESS`)
- **Commit vérifié** : `3e996a53d2275212b7d7bcee47cdd62bb51dc1b4` (`refs/remotes/origin/feat/jenkins-ci-cd`)
- **Résultat des 5 stages** :
  1. `Checkout` : **SUCCESS** (`19:49:43`)
  2. `Clean` : **SUCCESS** (`mvn clean`, `1.700 s`)
  3. `Test` : **SUCCESS** (`mvn test`, `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`, `32.316 s`)
  4. `Package` : **SUCCESS** (`mvn package -DskipTests`, `9.379 s`)
  5. `Archive` : **SUCCESS** (`archiveArtifacts`, terminé à `19:50:45`, suivi de `cleanWs` en post-action)
- **Artefact archivé Build `#2`** :
  - Chemin : `backend/target/backend-1.0.0.jar` (`49,97 MiB`)
  - Empreinte MD5 : `60710bdefe1127d9b399b5f807357a56`
  - URL : `http://localhost:8080/job/DevOps-AppGestionDesProjets/2/artifact/backend/target/backend-1.0.0.jar`

---

## 10. Checklist récapitulative d'acceptation

- [x] Dépôt GitHub indépendant configuré (`ahmedmhirsi/DevOps-AppGestionDesProjets`, branche `feat/jenkins-ci-cd`)
- [x] Job Jenkins `DevOps-AppGestionDesProjets` configuré (*Pipeline script from SCM*)
- [x] Identifiants GitHub configurés de manière sécurisée (`github-devops-credentials`)
- [x] `Jenkinsfile` déclaratif valide avec les 5 stages (`Checkout`, `Clean`, `Test`, `Package`, `Archive`)
- [x] Build Jenkins réel `#1` terminé avec succès (`SUCCESS`, `1 min 23 sec`)
- [x] Les 5 stages réussis (tests JUnit H2 : `1/1` passé)
- [x] Artefact JAR archivé et accessible (`backend/target/backend-1.0.0.jar`, `49,97 MiB`)
- [x] Webhook GitHub configuré avec URL publique `ngrok` (`728981190`)
- [x] Livraison webhook GitHub vérifiée (`ping` HTTP `200` et `push` HTTP `200`)
- [x] Déclenchement automatique d'un build Jenkins suite à un `git push` (Build `#2` — `SUCCESS`, `1 min 15 sec`)
- [x] Documentation `docs/TP1-DEVOPS.md` mise à jour avec les preuves réelles vérifiées
