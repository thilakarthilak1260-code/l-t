pipeline {
    agent any

    tools {
        jdk 'JDK17'
        maven 'Maven3'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    environment {
        APP_NAME = 'student-management'
        EC2_DEPLOY_DIR = 'student-management'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build and test') {
            steps {
                sh 'java -version'
                sh 'mvn -version'
                sh 'mvn -B clean verify'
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

        stage('Deploy artifact to EC2') {
            when {
                branch 'main'
            }
            steps {
                script {
                    if (!env.EC2_HOST?.trim()) {
                        error('Configure EC2_HOST in Jenkins > Manage Jenkins > System > Global properties.')
                    }
                    if (!env.EC2_USER?.trim()) {
                        error('Configure EC2_USER in Jenkins > Manage Jenkins > System > Global properties (for example: ec2-user or ubuntu).')
                    }
                }

                sshagent(credentials: ['ec2-ssh-key']) {
                    sh '''
                        set -eu
                        SSH_OPTS="-o BatchMode=yes -o StrictHostKeyChecking=accept-new"

                        ssh $SSH_OPTS "$EC2_USER@$EC2_HOST" "mkdir -p ~/$EC2_DEPLOY_DIR/releases"
                        scp $SSH_OPTS target/student-management.jar "$EC2_USER@$EC2_HOST:$EC2_DEPLOY_DIR/releases/student-management-$BUILD_NUMBER.jar"
                        ssh $SSH_OPTS "$EC2_USER@$EC2_HOST" "ln -sfn \\$HOME/$EC2_DEPLOY_DIR/releases/student-management-$BUILD_NUMBER.jar \\$HOME/$EC2_DEPLOY_DIR/current.jar"

                        echo "Artifact deployed to $EC2_USER@$EC2_HOST:~/$EC2_DEPLOY_DIR/current.jar"
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'CI completed; the JAR is deployed to EC2 when this is a build of main.'
        }
        failure {
            echo 'Pipeline failed. Review the stage logs and Jenkins tool/credential configuration.'
        }
    }
}
