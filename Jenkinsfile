// Task 4 — Jenkins CI: poll SCM, Gradle build/test, Ansible deploy, failure email.
pipeline {
    agent any

    triggers {
        pollSCM('H/5 * * * *')
    }

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '15'))
    }

    environment {
        TASK4_MAIL_SUBJECT_PREFIX = 'DevOpsFinal2027-HoklengPro'
        ANSIBLE_HOST_KEY_CHECKING = 'False'
        ANSIBLE_CONFIG = "${WORKSPACE}/task3/ansible/ansible.cfg"
        GIT_DEPLOY_BRANCH = "${env.GIT_BRANCH ? env.GIT_BRANCH.replaceFirst('^origin/', '') : 'task3-infrastructure'}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh './gradlew build -x test --no-daemon'
            }
        }

        stage('Test') {
            steps {
                sh './gradlew test --no-daemon 2>&1 | tee jenkins-build-output.txt'
            }
        }

        stage('Deploy with Ansible') {
            steps {
                dir('task3/ansible') {
                    sh '''
                        ansible-playbook -i inventory.ini deploy.yml \
                          -e "git_branch=${GIT_DEPLOY_BRANCH}"
                    '''
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'jenkins-build-output.txt,build/test-results/test/**,build/reports/tests/test/**,build/libs/*.jar',
                allowEmptyArchive: true,
                fingerprint: true
        }

        failure {
            emailext(
                subject: "${env.TASK4_MAIL_SUBJECT_PREFIX} — FAILED #${env.BUILD_NUMBER}",
                body: """Build or deploy FAILED.

Job: ${env.JOB_NAME}
Build number: ${env.BUILD_NUMBER}
Build URL: ${env.BUILD_URL}
Console: ${env.BUILD_URL}console

\${BUILD_LOG, maxLines=500}
""",
                to: 'srengty@gmail.com',
                recipientProviders: [
                    [$class: 'CulpritsRecipientProvider'],
                    [$class: 'DevelopersRecipientProvider'],
                    [$class: 'RequesterRecipientProvider']
                ],
                attachLog: true
            )
        }
    }
}
