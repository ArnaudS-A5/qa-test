pipeline {
    agent any
    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        timeout(time: 45, unit: 'MINUTES')
    }
    parameters {
        string(name: 'GRID_URL', defaultValue: '', description: 'Vide pour Chrome local')
        string(name: 'FIXTURE_BIND', defaultValue: '127.0.0.1')
        string(name: 'FIXTURE_HOST', defaultValue: '', description: 'Nom ou IP visible des nœuds Grid')
        string(name: 'FIXTURE_PORT', defaultValue: '0')
        string(name: 'TEMPLATE_KEY', defaultValue: 'qa-template')
        string(name: 'TESTS_KEY', defaultValue: 'qa-test')
    }
    stages {
        stage('Sources') {
            steps {
                deleteDir()
                dir('qa-test') { checkout scm }
                dir('qa-template') {
                    git branch: 'feature/package-by-feature', url: 'https://github.com/ArnaudS-A5/qa-template.git'
                }
            }
        }
        stage('Socle et tests de validation') {
            steps {
                sh 'python3 qa-test/ci/pipeline.py build'
            }
            post {
                always {
                    junit testResults: '**/target/surefire-reports/TEST-*.xml', allowEmptyResults: true
                    archiveArtifacts artifacts: 'qa-template/qa-socle/target/site/jacoco/**,qa-test/target/serenity-smoke.zip', allowEmptyArchive: true
                }
            }
        }
        stage('SonarQube et Quality Gates') {
            steps {
                withCredentials([string(credentialsId: 'sonarqube-ci', variable: 'SONAR_TOKEN')]) {
                    sh 'python3 qa-test/ci/pipeline.py sonar'
                }
            }
        }
    }
}
