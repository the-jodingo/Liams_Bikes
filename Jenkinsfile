pipeline {
    agent { label 'built-in' }

    tools {
        jdk 'jdk21'
        maven 'maven3'
    }

    parameters {
        string(name: 'TOMCAT_URL', defaultValue: '', description: 'Your Tomcat server, without a slash at the end. Empty: build and test only')
    }

    options {
        timeout(time: 20, unit: 'MINUTES')
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    environment {
        MAVEN_OPTS = '-Xmx256m'
    }

    stages {
        stage('Git Clone') {
            steps {
                git 'https://github.com/the-jodingo/Liams_Bikes.git'
            }
        }
        stage('Maven Compile') {
            steps {
                sh 'mvn -B compile'
            }
        }
        stage('Maven Package') {
            steps {
                sh 'mvn -B package'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }
        stage('Deploy to Tomcat') {
            when { expression { !!params.TOMCAT_URL } }
            steps {
                deploy adapters: [tomcat9(
                           credentialsId: '1488a54e-9383-4f06-8c64-e3e76651df9c',
                           url: params.TOMCAT_URL
                       )],
                       contextPath: 'liams-bikes',
                       war: 'target/*.war'
            }
        }
        stage('Smoke test') {
            when { expression { !!params.TOMCAT_URL } }
            steps {
                // /api/health returns 503 when the app cannot reach the database.
                sh 'curl -fsS --retry 12 --retry-delay 5 --retry-all-errors "$TOMCAT_URL/liams-bikes/api/health"'
            }
        }
    }

    post {
        success {
            archiveArtifacts artifacts: 'target/*.war', allowEmptyArchive: true
        }
    }
}
