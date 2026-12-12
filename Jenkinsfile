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
        choice(name: 'DEPLOY_ENV', choices: ['dev', 'uat'], description: 'Dev builds development; UAT builds qa.')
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
                    def selectedBranch = 'qa'
                    def deploy = false
                    def parametersForDeployment = booleanParam(name: 'DEPLOY', defaultValue: false, description: 'Deploy after a successful build.')
                    if (params.DEPLOY_ENV == 'dev') {
                        checkout([$class: 'GitSCM', branches: [[name: 'refs/remotes/origin/development']],
                                  userRemoteConfigs: remotes])
                        def branches = sh(
                            script: 'git for-each-ref --format="%(refname:strip=3)" refs/remotes/origin',
                            returnStdout: true
                        ).trim().readLines().findAll { it && it != 'HEAD' }.sort()
                        if (!branches.remove('development')) {
                            error('The development branch was not fetched.')
                        }
                        def selection = timeout(time: 15, unit: 'MINUTES') {
                            input message: 'Configure Dev deployment', ok: 'Continue',
                                parameters: [choice(name: 'BUILD_BRANCH', choices: ['development'] + branches, description: 'Branch to build for Dev.'), parametersForDeployment]
                        }
                        selectedBranch = selection.BUILD_BRANCH
                        deploy = selection.DEPLOY
                    } else if (params.DEPLOY_ENV == 'uat') {
                        deploy = timeout(time: 15, unit: 'MINUTES') {
                            input message: 'Configure UAT deployment from qa', ok: 'Continue',
                                parameters: [parametersForDeployment]
                        }
                    } else {
                        error('Select Dev or UAT before continuing.')
                    }
                    checkout([$class: 'GitSCM', branches: [[name: "refs/remotes/origin/${selectedBranch}"]], userRemoteConfigs: remotes])
                    env.RUN_DEPLOYMENT = deploy ? 'true' : 'false'
                    env.IMAGE_CHANNEL = params.DEPLOY_ENV == 'uat' ? 'qa' : 'dev'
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
                                    --timeout=5m
                                curl --fail --silent --show-error \
                                    --retry 12 --retry-delay 5 --retry-connrefused \
                                    "$K8S_NODEPORT_URL"
                            '''
                        }
                    } else {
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
        }
    }

    post {
        always {
            deleteDir()
        }
    }
}
