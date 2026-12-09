pipeline {
    agent {
        label 'rwbss-jen-ag01'
    }

    triggers {
        githubPush()
    }

    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
        timestamps()
    }

    parameters {
        gitParameter(name: 'BUILD_BRANCH', type: 'PT_BRANCH', branchFilter: 'origin/(.*)', defaultValue: 'development', selectedValue: 'DEFAULT', sortMode: 'ASCENDING_SMART', description: 'Branch to build. Push-triggered builds use development.')
        booleanParam(
            name: 'DEPLOY_DEV',
            defaultValue: false,
            description: 'Apply the Dev app manifest and deploy the image.'
        )
        booleanParam(
            name: 'DEPLOY_UAT',
            defaultValue: false,
            description: 'Deploy the built immutable image to the UAT Kubernetes cluster.'
        )
    }

    environment {
        HARBOR_REGISTRY = '10.40.2.107'
        HARBOR_PROJECT = 'library'
        IMAGE_NAME = 'bss-core-dmdm-service'
        HARBOR_DEV_IMAGE = '10.40.2.107/library/bss-core-dmdm-service:dev'
        K8S_NAMESPACE = 'bss-dev'
        K8S_DEPLOYMENT = 'bss-core-dmdm-service'
        K8S_CONTAINER = 'app'
        K8S_NODEPORT_URL = 'http://10.40.1.225:30180/bss-core-dmdm-service/actuator/health'
        UAT_K8S_NAMESPACE = 'bss-uat'
        UAT_K8S_DEPLOYMENT = 'bss-core-dmdm-service'
        UAT_K8S_CONTAINER = 'app'
        UAT_K8S_NODEPORT_URL = 'http://10.40.3.203:30180/bss-core-dmdm-service/actuator/health'
        DOCKER_BUILDKIT = '1'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                sh '''
                    set -eu
                    branch="${BUILD_BRANCH:-development}"
                    git checkout --detach "origin/${branch}"
                '''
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
                                    --tag "$HARBOR_DEV_IMAGE" .
                                docker push "$IMAGE"
                                docker push "$HARBOR_DEV_IMAGE"
                            '''
                    }
                }
            }
        }

        stage('Deploy to dev') {
            when {
                expression { return params.DEPLOY_DEV }
            }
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

        stage('Deploy to UAT') {
            when {
                expression { return params.DEPLOY_DEV && params.DEPLOY_UAT }
            }
            steps {
                withCredentials([file(
                    credentialsId: 'uat-kubeconfig',
                    variable: 'UAT_KUBECONFIG'
                )]) {
                    sh '''
                        set -eu
                        kubectl --kubeconfig="$UAT_KUBECONFIG" \
                            -n "$UAT_K8S_NAMESPACE" \
                            set image "deployment/$UAT_K8S_DEPLOYMENT" \
                            "$UAT_K8S_CONTAINER=$IMAGE"
                        kubectl --kubeconfig="$UAT_KUBECONFIG" \
                            -n "$UAT_K8S_NAMESPACE" \
                            rollout status "deployment/$UAT_K8S_DEPLOYMENT" \
                            --timeout=5m
                        curl --fail --silent --show-error \
                            --retry 12 --retry-delay 5 --retry-connrefused \
                            "$UAT_K8S_NODEPORT_URL"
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
