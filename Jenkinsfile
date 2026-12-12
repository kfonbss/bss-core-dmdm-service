pipeline {
    agent {
        label 'rwbss-jen-ag01'
    }

options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
        timestamps()
    }

    parameters {
        gitParameter(name: 'BUILD_BRANCH', type: 'PT_BRANCH', branchFilter: 'origin/(.*)', defaultValue: 'development', selectedValue: 'DEFAULT', sortMode: 'ASCENDING_SMART', description: 'Branch to build and deploy.')
    }

    environment {
        HARBOR_REGISTRY = '10.40.2.107'
        HARBOR_PROJECT = 'library'
        IMAGE_NAME = 'bss-core-dmdm-service'

        K8S_NAMESPACE = 'bss-dev'
        K8S_DEPLOYMENT = 'bss-core-dmdm-service'
        K8S_CONTAINER = 'app'
        K8S_NODEPORT_URL = 'http://10.40.1.225:30180/bss-core-dmdm-service/actuator/health'

        DOCKER_BUILDKIT = '1'
    }

    stages {
        stage('Checkout') {
            steps {
                script {
                    def selectedBranch = (params.BUILD_BRANCH ?: 'development').replaceFirst('^origin/', '')
                    checkout([$class: 'GitSCM', branches: [[name: "*/${selectedBranch}"]], userRemoteConfigs: scm.userRemoteConfigs])
                    env.IMAGE_CHANNEL = 'dev'
                    env.IMAGE_ALIAS = "${env.HARBOR_REGISTRY}/${env.HARBOR_PROJECT}/${env.IMAGE_NAME}:${env.IMAGE_CHANNEL}"
                }
                script {
                    env.IMAGE_TAG = sh(
                        script: 'git rev-parse --short=12 HEAD',
                        returnStdout: true
                    ).trim()
                    env.IMAGE = "${env.HARBOR_REGISTRY}/${env.HARBOR_PROJECT}/${env.IMAGE_NAME}:${env.IMAGE_TAG}"
                }
            }
        }

        stage('SonarQube analysis') {
            steps {
                withCredentials([string(credentialsId: 'sonarqube-token', variable: 'SONAR_TOKEN'), string(credentialsId: 'GH_PACKAGES_TOKEN', variable: 'GH_PACKAGES_TOKEN')]) {
                    sh '''
                        set -eu
                        SONAR_CACHE="$(mktemp -d)"
                        trap 'rm -rf "$SONAR_CACHE"' EXIT
                        docker run --rm --network host --user "$(id -u):$(id -g)" \
                            -e SONAR_HOST_URL='http://10.40.2.133:9000/platform/sonarqube' \
                            -e SONAR_TOKEN -e GH_PACKAGES_USER='kfonbss' -e GH_PACKAGES_TOKEN \
                            -e HOME=/tmp -e MAVEN_CONFIG=/tmp/.m2 -e SONAR_USER_HOME=/tmp/.sonar -e IMAGE_TAG \
                            -v "$PWD:/workspace" -v "$SONAR_CACHE:/tmp" -w /workspace \
                            maven:3.9.8-eclipse-temurin-21 \
                            mvn -B -U verify org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar \
                                -Dsonar.projectKey=bss-core-dmdm-service \
                                -Dsonar.projectVersion="$IMAGE_TAG" \
                                -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml \
                                -Dsonar.qualitygate.wait=true -Dsonar.qualitygate.timeout=300
                    '''
                }
            }
        }

        stage('Build and publish') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'harbor-credentials',
                    usernameVariable: 'HARBOR_USERNAME',
                    passwordVariable: 'HARBOR_PASSWORD'
                )]) {
                    script {
                        sh '''
                                set -eu
                                DOCKER_CONFIG="$(mktemp -d)"
                                export DOCKER_CONFIG
                                trap 'rm -rf "$DOCKER_CONFIG"' EXIT
                                printf '%s' "$HARBOR_PASSWORD" |
                                    docker login "$HARBOR_REGISTRY" \
                                        --username "$HARBOR_USERNAME" \
                                        --password-stdin
                                docker build --pull \
                                    --tag "$IMAGE" \
                                    --tag "$IMAGE_ALIAS" .
                                docker push "$IMAGE"
                                docker push "$IMAGE_ALIAS"
                            '''
                    }
                }
            }
        }

        stage('Deploy to dev') {
            steps {
                withCredentials([file(
                    credentialsId: 'dev-kubeconfig',
                    variable: 'KUBECONFIG'
                )]) {
                    sh '''
                        set -eu
                        kubectl --kubeconfig="$KUBECONFIG" \
                            -n "$K8S_NAMESPACE" \
                            set image "deployment/$K8S_DEPLOYMENT" \
                            "$K8S_CONTAINER=$IMAGE"
                        kubectl --kubeconfig="$KUBECONFIG" \
                            -n "$K8S_NAMESPACE" \
                            rollout status "deployment/$K8S_DEPLOYMENT" \
                            --timeout=5m
                        curl --fail --silent --show-error \
                            --retry 12 --retry-delay 5 --retry-connrefused \
                            "$K8S_NODEPORT_URL"
                    '''
                }
            }
        }

    }

    post {
        always {
            deleteDir()
        }
    }
}
