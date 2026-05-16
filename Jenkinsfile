pipeline {
    agent any

    environment {
        JAVA_OPTS = '-Xmx512m'
        APP_NAME  = 'ms-usuarios'
    }

    options {
        buildDiscarder(logRotator(numToKeepStr: '10', artifactNumToKeepStr: '5'))
        timeout(time: 30, unit: 'MINUTES')
        disableConcurrentBuilds()
    }

    stages {

        stage('Prepare') {
            steps {
                sh 'chmod +x mvnw'
                sh 'java -version'
                sh './mvnw --version'
                sh './mvnw clean'
            }
        }

        stage('Compile') {
            steps {
                sh './mvnw compile -q'
            }
        }

        stage('Test') {
            steps {
                // Tests habilitados — fallar el pipeline si fallan los tests
                sh './mvnw test'
            }
            post {
                always {
                    // Publicar resultados de tests en Jenkins
                    junit allowEmptyResults: false,
                          testResults: '**/target/surefire-reports/*.xml'
                }
                failure