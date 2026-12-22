pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        DOCKER_HOST = 'tcp://docker-relay:2375'
        // Un dossier de connexion par build : le logout d'un pipeline ne deconnecte pas l'autre.
        DOCKER_CONFIG = "${env.WORKSPACE}/.docker"
        IMAGE_NAME  = 'amrbenchebtit/backend'
        IMAGE_TAG   = "${env.BRANCH_NAME}-${env.GIT_COMMIT}"
    }

    stages {
        stage('Build Docker Image') {
            steps {
                sh 'docker build --build-arg APP_VERSION=$IMAGE_TAG -t $IMAGE_NAME:$IMAGE_TAG .'
            }
        }

        stage('Login Docker Hub') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds',
                                                  usernameVariable: 'DOCKER_USER',
                                                  passwordVariable: 'DOCKER_PASS')]) {
                    sh 'echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin'
                }
            }
        }

        stage('Push Docker Image') {
            steps {
                retry(3) { sh 'docker push $IMAGE_NAME:$IMAGE_TAG' }
            }
        }

        // latest designe toujours la derniere version de main.
        stage('Tag latest') {
            when { branch 'main' }
            steps {
                sh 'docker tag $IMAGE_NAME:$IMAGE_TAG $IMAGE_NAME:latest'
                retry(3) { sh 'docker push $IMAGE_NAME:latest' }
            }
        }

        // Synchronisation : une nouvelle image lance le pipeline de deploiement.
        stage('Lancer le deploiement') {
            when { branch 'main' }
            steps {
                build job: '/infra-deploy-repo/main', wait: false
            }
        }
    }

    post {
        always {
            sh 'docker logout'
            deleteDir()
        }
        success { echo "Image publiee : ${env.IMAGE_NAME}:${env.IMAGE_TAG}" }
        failure { echo 'Pipeline en echec : consulter les logs' }
    }
}
