pipeline {
    agent any

    tools {
        jdk 'temurin-17'
        maven 'maven-3.9'
    }

    options {
        timeout(time: 10, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '30'))
    }

    stages {
        stage('Build and test') {
            steps {
                sh 'mvn -B verify'
            }
        }
    }

    post {
        always {
            junit 'target/surefire-reports/*.xml'
        }
    }
}
