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
        choice(name: 'DEPLOY_ENV', choices: ['dev', 'uat', 'kfonbss'], description: 'Choose the environment to build for.')
        gitParameter(name: 'BUILD_BRANCH', type: 'PT_BRANCH', branchFilter: 'origin/(.*)',
                     defaultValue: 'development', selectedValue: 'DEFAULT', sortMode: 'ASCENDING_SMART',
                     listSize: '1', description: 'Branch to build for Dev or KFON BSS.')
        booleanParam(name: 'DEPLOY', defaultValue: false, description: 'Deploy after a successful build.')
    }

    environment {
        HARBOR_REGISTRY = '10.40.2.107'
        HARBOR_PROJECT = 'library'
        IMAGE_NAME = 'bss-core-dmdm-service'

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
                script {
                    def remotes = scm.userRemoteConfigs.collect { remote ->
                        [url: remote.url, credentialsId: remote.credentialsId, name: 'origin',
                         refspec: '+refs/heads/*:refs/remotes/origin/*']
                    }
                    if (!(params.DEPLOY_ENV in ['dev', 'uat', 'kfonbss'])) {
                        error('Select Dev, UAT, or KFON BSS before continuing.')
                    }
                    def selectedBranch = params.DEPLOY_ENV == 'uat' ? 'qa' :
                        (params.BUILD_BRANCH ?: 'development').replaceFirst('^origin/', '')
                    withEnv(["SELECTED_BRANCH=${selectedBranch}"]) {
                        sh 'git check-ref-format "refs/heads/$SELECTED_BRANCH"'
                    }
                    if (params.DEPLOY_ENV == 'kfonbss') {
                        dir('.deployment-config') {
                            checkout scm
                            stash name: 'kfonbss-manifests', includes: 'deploy/kfonbss/*.yaml'
                        }
                    }
                    checkout([$class: 'GitSCM', branches: [[name: "refs/remotes/origin/${selectedBranch}"]],
                              userRemoteConfigs: remotes])
                    if (params.DEPLOY_ENV == 'kfonbss') { unstash 'kfonbss-manifests' }
                    env.RUN_DEPLOYMENT = params.DEPLOY == true ? 'true' : 'false'
                    env.IMAGE_CHANNEL = params.DEPLOY_ENV == 'kfonbss' ? 'kfonbss' : (params.DEPLOY_ENV == 'uat' ? 'qa' : 'dev')
                    env.IMAGE_ALIAS = "${env.HARBOR_REGISTRY}/${env.HARBOR_PROJECT}/${env.IMAGE_NAME}:${env.IMAGE_CHANNEL}"
                }
                script {
                    env.IMAGE_TAG = sh(
                        script: 'git rev-parse --short=12 HEAD',
                        returnStdout: true
                    ).trim()
                    env.IMAGE = "${env.HARBOR_REGISTRY}/${env.HARBOR_PROJECT}/${env.IMAGE_NAME}:${env.IMAGE_TAG}-${env.IMAGE_CHANNEL}"
                }
            }
        }

        stage('SonarQube analysis') {
            when { expression { return params.DEPLOY_ENV == 'dev' } }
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

        stage('Deploy') {
            when { expression { return env.RUN_DEPLOYMENT == 'true' } }
            steps {
                script {
                    if (params.DEPLOY_ENV == 'dev') {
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
                                    --timeout=20m
                                curl --fail --silent --show-error \
                                    --retry 12 --retry-delay 5 --retry-connrefused \
                                    "$K8S_NODEPORT_URL"
                            '''
                        }
                    } else if (params.DEPLOY_ENV == 'kfonbss') {
                        // KFON is always deployed to the UAT cluster.
                        withCredentials([file(credentialsId: 'uat-kubeconfig', variable: 'KUBECONFIG')]) {
                            sh '''
                                set -eu
                                kubectl -n kfonbss apply -f deploy/kfonbss/service.yaml
                                kubectl set image --local -f deploy/kfonbss/app.yaml app="$IMAGE" -o yaml | kubectl -n kfonbss apply -f -
                                kubectl -n kfonbss rollout status deployment/bss-core-dmdm-service --timeout=10m
                            '''
                        }
                    } else {
                        withCredentials([file(
                            credentialsId: 'uat-kubeconfig',
                            variable: 'UAT_KUBECONFIG'
                        )]) {
                            sh '''
                                set -eu
                                manifest="$(kubectl --kubeconfig="$UAT_KUBECONFIG" set image --local \
                                    -f deploy/uat/app.yaml "$UAT_K8S_CONTAINER=$IMAGE" -o yaml)"
                                printf '%s\n' "$manifest" | kubectl --kubeconfig="$UAT_KUBECONFIG" \
                                    -n "$UAT_K8S_NAMESPACE" apply -f -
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
        }
    }

    post {
        always {
            deleteDir()
        }
    }
}
