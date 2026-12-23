# TP1 DevOps - Implementation Report

## TP Objective

Implement a complete DevOps assignment using Jenkins, GitHub, and Maven for a Spring Boot backend application. The project involves cloning the professor's repository, creating an independent GitHub repository, and setting up a CI/CD pipeline with Jenkins.

## Architecture and Workflow

```
GitHub Repository → Jenkins CI/CD Pipeline → Maven Build → Test → Package → Archive Artifact
                                                                     ↓
                                              Jenkins Stage View displays pipeline stages
```

### Environment Requirements

- **Operating System**: Windows 11
- **Java JDK**: Version 21 (Eclipse Adoptium Temurin)
- **Maven**: Version 3.9.16
- **Git**: Version 2.45.1
- **Jenkins**: Version 2.580.3 running on port 8080

### Jenkins Installation and Configuration

- Jenkins installed and running via `java -jar jenkins.war --httpPort=8080`
- JDK 21 configured in Jenkins "Tools" configuration
- Maven 3.9.16 configured in Jenkins "Tools" configuration
- Git plugin installed
- Pipeline plugin installed
- GitHub integration plugins installed

### JDK and Maven Configuration

- **JAVA_HOME**: `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot`
- **Maven home**: `C:\Users\SamirMEP\.m2\wrapper\dists\apache-maven-3.9.16\...`
- **PATH**: Includes JDK and Maven binary directories
- Maven wrapper (`mvnw`) available in the project

### GitHub Credentials Setup

- Credential ID: `github-devops-credentials`
- Type: Username with password
- Used for: Jenkins cloning the GitHub repository
- Created in: Jenkins "Manage Jenkins → Credentials → System → Global"

### Jenkins Job Configuration

- **Job Name**: DevOps-AppGestionDesProjets
- **Type**: Pipeline
- **Pipeline script from SCM**: Yes
- **SCM**: Git
- **Repository URL**: `https://github.com/ahmedmhirsi/DevOps-AppGestionDesProjets`
- **Credentials ID**: `github-devops-credentials`
- **Branch**: `feat/jenkins-ci-cd`
- **Script Path**: `Jenkinsfile`

### Webhook Configuration

- **Jenkins endpoint**: `http://localhost:8080/github-webhook/`
- GitHub webhook triggers builds on push to `feat/jenkins-ci-cd` branch
- **Tunneling required**: GitHub cannot directly access localhost:8080
- **Practical solution**: Use ngrok or Cloudflare Tunnel for public accessibility
- **Configuration steps**:
  1. Start ngrok: `ngrok http 8080`
  2. Use the ngrok HTTP URL as the webhook target: `https://<ngrok-id>.ngrok.io/github-webhook/`
  3. Configure in GitHub: Repository → Settings → Webhooks → Add webhook
  4. Select "application/json" content type and "Just the push event"
  5. Verify delivery via ngrok console
- **Alternative**: Manual configuration via GitHub UI requires PAT authentication
- **Status**: Configuration documented; tunnel setup required for automatic triggering

### Jenkins GitHub Integration

- Credential ID: `github-devops-credentials` (Username with password)
- Jenkins can authenticate to GitHub repository for SCM checkout
- Branch: `feat/jenkins-ci-cd`
- Script Path: `Jenkinsfile`
- Job triggers: Configured via GitHub webhook (tunnel required)

### Jenkinsfile Explanation

The Jenkinsfile at the repository root defines a declarative pipeline with these stages:

1. **Checkout**: Retrieves source code from GitHub repository
2. **Clean**: Executes `mvn clean` to remove target directory
3. **Test**: Executes `mvn test` to run unit tests
4. **Package**: Executes `mvn package -DskipTests` to generate the JAR artifact
5. **Archive**: Archives the generated `backend/target/*.jar` file

### Maven Commands

- `mvn clean`: Clean the project (remove target directory)
- `mvn test`: Execute unit tests
- `mvn package`: Package the project without running tests
- `mvn package -DskipTests`: Package the project, skipping tests
- `.\mvnw clean compile`: Compile the backend project

### Pipeline Execution

1. Jenkins retrieves the Jenkinsfile from the GitHub repository
2. Each stage executes the corresponding Maven command
3. Build logs are displayed in the Jenkins Stage View
4. Artifacts are archived on successful build
5. Build status (success/failure) is reported

### Troubleshooting

- Java version must be JDK 21 minimum for Jenkins 2.580.3
- Maven and JDK paths must be correctly configured in Jenkins
- GitHub credentials must have `repo` scope for private repository access
- Jenkins port (8080) must be available
- Git branch must match the configured branch in Jenkins job

### Screenshots Checklist for the Professor

- [ ] Jenkins home page accessible at `http://localhost:8080`
- [ ] Jenkins plugin management page
- [ ] JDK configuration in "Tools" section
- [ ] Maven configuration in "Tools" section
- [ ] Credentials management with `github-devops-credentials`
- [ ] Jenkins job `DevOps-AppGestionDesProjets` configured
- [ ] Jenkins Stage View showing pipeline stages
- [ ] Build artifact (JAR) archived
- [ ] GitHub webhook configuration
- [ ] Successful build execution