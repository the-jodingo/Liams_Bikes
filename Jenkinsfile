pipeline {
    agent any

    tools {
        maven 'Maven3'   // Manage Jenkins > Tools > Maven installation name
        jdk   'JDK11'    // Manage Jenkins > Tools > JDK installation name
    }

    environment {
        APP        = 'liams-bike-rentals'
        TOMCAT_URL = 'http://YOUR_TOMCAT_HOST:8080'
        S3_BUCKET  = 'YOUR_S3_BUCKET'
        AWS_REGION = 'us-east-1'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    stages {
        stage('Checkout') {
            steps { checkout scm }
        }

        stage('Build & Test') {
            steps { sh 'mvn -B clean verify' }
            post { always { junit 'target/surefire-reports/*.xml' } }
        }

        stage('Deploy to Tomcat 9') {
            steps {
                // Needs the "Deploy to container" plugin + credential 'tomcat-creds'
                // (a Tomcat user with the manager-script role).
                deploy adapters: [tomcat9(credentialsId: 'tomcat-creds', path: '', url: env.TOMCAT_URL)],
                       contextPath: env.APP,
                       war: "target/${env.APP}.war"
            }
        }

        stage('Smoke test') {
            steps {
                // Proves web -> service -> MySQL is alive after deploy.
                retry(6) {
                    sleep time: 5, unit: 'SECONDS'
                    sh "curl -fsS ${env.TOMCAT_URL}/${env.APP}/api/health"
                }
            }
        }

        stage('Save artifact to S3') {
            steps {
                script { env.GIT_SHORT = sh(script: 'git rev-parse --short HEAD', returnStdout: true).trim() }
                sh "sha256sum target/${env.APP}.war > target/${env.APP}.war.sha256"
                // Needs the "Pipeline: AWS Steps" plugin + credential 'aws-s3-creds'.
                withAWS(credentials: 'aws-s3-creds', region: env.AWS_REGION) {
                    s3Upload(bucket: env.S3_BUCKET, file: "target/${env.APP}.war",
                             path: "${env.APP}/${env.BUILD_NUMBER}-${env.GIT_SHORT}/${env.APP}.war")
                    s3Upload(bucket: env.S3_BUCKET, file: "target/${env.APP}.war.sha256",
                             path: "${env.APP}/${env.BUILD_NUMBER}-${env.GIT_SHORT}/${env.APP}.war.sha256")
                }
            }
        }
    }

    post {
        success { echo "Live: ${env.TOMCAT_URL}/${env.APP} | s3://${env.S3_BUCKET}/${env.APP}/${env.BUILD_NUMBER}-${env.GIT_SHORT}/" }
        failure { echo 'Pipeline failed. Check the console output.' }
        always  { archiveArtifacts artifacts: "target/${env.APP}.war", allowEmptyArchive: true, fingerprint: true }
    }
}
