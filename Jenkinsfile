pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        APP_NAME = 'student-management'
        EC2_DEPLOY_DIR = 'student-management'
        EC2_USER = "${EC2_USER ?: 'ec2-user'}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Check Java and Maven') {
            steps {
                sh '''
                    java -version
                    mvn -version
                '''
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B clean test'
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/student-management.jar', fingerprint: true
            }
        }

        stage('Deploy to AWS EC2') {
            when {
                branch 'main'
            }
            steps {
                script {
                    if (!env.EC2_HOST?.trim()) {
                        error('Set the EC2_HOST environment variable in Jenkins to your EC2 public IP or DNS name.')
                    }
                }
                sshagent(credentials: ['ec2-ssh-key']) {
                    sh '''
                        set -eu
                        mkdir -p ~/.ssh
                        chmod 700 ~/.ssh
                        ssh-keyscan -H "$EC2_HOST" >> ~/.ssh/known_hosts

                        ssh "$EC2_USER@$EC2_HOST" "mkdir -p ~/$EC2_DEPLOY_DIR/releases"
                        scp target/student-management.jar "$EC2_USER@$EC2_HOST:~/$EC2_DEPLOY_DIR/releases/student-management-$BUILD_NUMBER.jar"
                        ssh "$EC2_USER@$EC2_HOST" "ln -sfn ~/\$EC2_DEPLOY_DIR/releases/student-management-$BUILD_NUMBER.jar ~/\$EC2_DEPLOY_DIR/current.jar"
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'Build and deployment completed successfully.'
        }
        failure {
            echo 'Pipeline failed. Review the stage logs above.'
        }
    }
}
