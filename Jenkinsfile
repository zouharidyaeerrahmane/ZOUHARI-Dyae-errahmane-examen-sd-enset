pipeline {
    agent any

    tools {
        maven 'maven-3.9'
        jdk 'jdk-17'
    }

    environment {
        DOCKER_REGISTRY = 'docker.io/zouharidyaeerrahmane'
        IMAGE_TAG       = "${env.BUILD_NUMBER}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                sh 'git rev-parse --short HEAD'
            }
        }

        stage('Backend - Compile & Tests') {
            steps {
                sh 'mvn -B clean verify'
            }
            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Frontend - Build') {
            steps {
                dir('frontend') {
                    sh 'npm install'
                    sh 'npm run build'
                }
            }
        }

        stage('Docker - Build images') {
            parallel {
                stage('beneficiary-service') {
                    steps {
                        sh "docker build --build-arg MODULE=beneficiary-service -t ${DOCKER_REGISTRY}/beneficiary-service:${IMAGE_TAG} ."
                    }
                }
                stage('transfer-service') {
                    steps {
                        sh "docker build --build-arg MODULE=transfer-service -t ${DOCKER_REGISTRY}/transfer-service:${IMAGE_TAG} ."
                    }
                }
                stage('gateway-service') {
                    steps {
                        sh "docker build --build-arg MODULE=gateway-service -t ${DOCKER_REGISTRY}/gateway-service:${IMAGE_TAG} ."
                    }
                }
                stage('chatbot-service') {
                    steps {
                        sh "docker build --build-arg MODULE=chatbot-service -t ${DOCKER_REGISTRY}/chatbot-service:${IMAGE_TAG} ."
                    }
                }
                stage('frontend') {
                    steps {
                        sh "docker build --build-arg VITE_API_URL= -t ${DOCKER_REGISTRY}/frontend:${IMAGE_TAG} ./frontend"
                    }
                }
            }
        }

        stage('Docker - Push') {
            when { branch 'main' }
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub',
                        usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                    sh 'echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin'
                    sh "docker push ${DOCKER_REGISTRY}/beneficiary-service:${IMAGE_TAG}"
                    sh "docker push ${DOCKER_REGISTRY}/transfer-service:${IMAGE_TAG}"
                    sh "docker push ${DOCKER_REGISTRY}/gateway-service:${IMAGE_TAG}"
                    sh "docker push ${DOCKER_REGISTRY}/chatbot-service:${IMAGE_TAG}"
                    sh "docker push ${DOCKER_REGISTRY}/frontend:${IMAGE_TAG}"
                }
            }
        }

        stage('Deploy - Docker Compose') {
            when { branch 'main' }
            steps {
                sh 'docker compose pull'
                sh 'docker compose up -d --remove-orphans'
                sh 'sleep 30 && curl -f http://localhost:8080/actuator/health'
            }
        }
    }

    post {
        success {
            echo 'Pipeline termine avec succes.'
        }
        failure {
            echo 'Pipeline en echec : verifier les rapports de tests.'
        }
        always {
            cleanWs()
        }
    }
}
