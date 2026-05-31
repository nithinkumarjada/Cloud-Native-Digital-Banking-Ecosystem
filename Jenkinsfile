pipeline {
  agent any

  environment {
    AWS_REGION = credentials('aws-region')
    ECR_REGISTRY = credentials('aws-ecr-registry')
    IMAGE_TAG = "${env.BUILD_NUMBER}"
  }

  stages {
    stage('Checkout') {
      steps {
        checkout scm
      }
    }

    stage('Test and Package') {
      steps {
        sh 'mvn -B clean verify'
      }
    }

    stage('Build Images') {
      steps {
        sh '''
          for service in auth-service account-service transaction-service api-gateway; do
            docker build --build-arg SERVICE_NAME=$service -t $ECR_REGISTRY/$service:$IMAGE_TAG .
          done
        '''
      }
    }

    stage('Push to ECR') {
      steps {
        sh '''
          aws ecr get-login-password --region $AWS_REGION | docker login --username AWS --password-stdin $ECR_REGISTRY
          for service in auth-service account-service transaction-service api-gateway; do
            docker push $ECR_REGISTRY/$service:$IMAGE_TAG
          done
        '''
      }
    }

    stage('Deploy to Kubernetes') {
      steps {
        sh '''
          kubectl apply -f k8s/namespace.yml
          kubectl apply -f k8s/
          kubectl -n cloudbank rollout status deployment/auth-service
          kubectl -n cloudbank rollout status deployment/account-service
          kubectl -n cloudbank rollout status deployment/transaction-service
          kubectl -n cloudbank rollout status deployment/api-gateway
        '''
      }
    }
  }
}
