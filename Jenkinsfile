pipeline {
    agent { label 'built-in' }

    tools {
        jdk 'jdk21'
        maven 'maven3'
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
        }
        stage('Deploy to Tomcat') {
            steps {
                deploy adapters: [tomcat9(
                           credentialsId: '1488a54e-9383-4f06-8c64-e3e76651df9c',
                           url: 'http://54.90.115.205:8080/'
                       )],
                       contextPath: 'liams-bikes',
                       war: 'target/*.war'
            }
        }
    }

    post {
        success {
            archiveArtifacts artifacts: 'target/*.war', allowEmptyArchive: true
        }
    }
}
