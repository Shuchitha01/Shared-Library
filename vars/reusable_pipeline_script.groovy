def call (String giturl, String githubtoken) {
pipeline {
    agent { label "QA-server" }

    stages {

        stage('checkout') {
            steps {
                checkout([
                    $class: 'GitSCM',
                    branches: [[name: '*/main']],
                    userRemoteConfigs: [[
                        url: giturl,
                        credentialsId: githubtoken
                    ]]
                ])
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean install'
            }
        }

        stage('Test') {
            steps {
                sh "mvn test"
            }
        }

        stage('Deploy to Artifactory') {
            steps {
                configFileProvider([configFile(fileId: "9e898577-98ab-4a24-a8b1-b4d94c62d453", variable: "MAVEN_SETTINGS")]) {
                    sh 'mvn deploy -s $MAVEN_SETTINGS'
                }
            }
        }
    }
}
}
