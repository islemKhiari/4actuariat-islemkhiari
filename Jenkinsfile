
pipeline {
    agent any

    environment {
        JAVA_HOME = '/usr/lib/jvm/java-17-openjdk-amd64'
        PATH = "${JAVA_HOME}/bin:${env.PATH}"

        BACK = 'islem003/4actuariat-islemkhiari-back'
        FRONT = 'islem003/4actuariat-islemkhiari-front'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Backend Build & Test') {
            steps {
                dir('backend') {
                    sh 'mvn clean verify'
                }
            }
        }

        stage('Backend SonarQube Analysis') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('sonarqube') {
                        sh '''
                            mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.2.0.4988:sonar \
                            -Dsonar.projectKey=4actuariat-islemkhiari
                        '''
                    }
                }
            }
        }

        stage('Backend Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Frontend SonarQube Analysis') {
            steps {
                script {
                    def scannerHome = tool 'SonarScanner'

                    dir('frontend') {
                        withSonarQubeEnv('sonarqube') {
                            withEnv(["PATH+SONAR=${scannerHome}/bin"]) {
                                sh '''
                                    sonar-scanner \
                                    -Dsonar.projectKey=frontend \
                                    -Dsonar.sources=src \
                                    -Dsonar.sourceEncoding=UTF-8
                                '''
                            }
                        }
                    }
                }
            }
        }

        stage('Frontend Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh '''
                    docker build -t $BACK:$BUILD_NUMBER backend
                    docker build -t $FRONT:$BUILD_NUMBER frontend
                '''
            }
        }

        stage('Docker Hub Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASS'
                    )
                ]) {
                    sh '''
                        printf '%s' "$DOCKER_PASS" |
                        docker login -u "$DOCKER_USER" --password-stdin

                        docker push $BACK:$BUILD_NUMBER
                        docker push $FRONT:$BUILD_NUMBER

                        docker logout
                    '''
                }
            }
        }

        stage('Kubernetes Deploy') {
            steps {
                sh '''
                    kubectl apply -f k8s/mysql.yaml

                    sed "s/IMAGE_TAG/$BUILD_NUMBER/g" k8s/backend.yaml |
                    kubectl apply -f -

                    sed "s/IMAGE_TAG/$BUILD_NUMBER/g" k8s/frontend.yaml |
                    kubectl apply -f -

                    kubectl rollout status deployment/backend -n devops
                    kubectl rollout status deployment/frontend -n devops
                '''
            }
        }
    }


post {
    success {
        echo 'CI/CD Pipeline terminé avec succès !'

        emailext(
            subject: "SUCCESS: ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}",
            body: """
                Bonjour,

                Le pipeline CI/CD s'est terminé avec succès !

                Projet : ${env.JOB_NAME}
                Build : #${env.BUILD_NUMBER}
                Statut : SUCCESS

                Consultez les détails :
                ${env.BUILD_URL}
            """,
            to: 'islemkhiari20@gmail.com'
        )
    }

    failure {
        echo 'Le pipeline a échoué. Vérifier les logs Jenkins.'

        emailext(
            subject: "FAILURE: ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}",
            body: """
                Bonjour,

                Le pipeline CI/CD a échoué.

                Projet : ${env.JOB_NAME}
                Build : #${env.BUILD_NUMBER}
                Statut : FAILURE

                Consultez les logs :
                ${env.BUILD_URL}
            """,
            to: 'islemkhiari20@gmail.com'
        )
    }
}

}
