pipeline {
    agent { label 'windows' }

    environments {
        JAVA_HOME = tool name: 'JDK21', type: 'jdk'
        MAVEN_HOME = tool name: 'Maven3'
        PATH = "${env.PATH}:${env.MAVEN_HOME}/bin:${env.JAVA_HOME}/bin"
    }

    options {
        timeout(time: 60, unit: 'MINUTES')
        timestamps()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                echo 'Checkout completed successfully'
            }
        }

        stage('Clean') {
            steps {
                sh 'mvn clean'
                echo 'Clean completed successfully'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn test'
                echo 'Test completed successfully'
            }
        }

        stage('Package') {
            steps {
                sh 'mvn package -DskipTests'
                echo 'Package completed successfully'
            }
        }

        stage('Archive') {
            steps {
                archiveArtifacts artifacts: 'backend/target/*.jar', allowEmptyArchive: false
                echo 'Artifact archived'
            }
        }
    }

    post {
        success {
            echo 'Build succeeded!'
        }
        failure {
            echo 'Build failed!'
        }
        always {
            cleanWs()
        }
    }
}