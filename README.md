# Secure Cloud-Native Infrastructure & Managed Services

## 1. Project Overview

The project was tested on Windows 11 with Docker Desktop Kubernetes. For Linux/macOS, the LocalStack endpoint in k8s/app-configmap.yaml may need to be changed.
This project demonstrates a secure cloud-native web application with managed cloud services, infrastructure as code, containerization, Kubernetes orchestration, and monitoring.

The application is built with **Java Spring Boot** and uses **Spring Security RBAC** to protect cloud operations.  
Instead of real AWS, the project uses **LocalStack** as a local AWS emulator.

Main goals of the project:

- Provision cloud resources using Terraform
- Store files in S3-compatible storage
- Store users and roles in DynamoDB
- Protect application endpoints using role-based access control
- Containerize the application with Docker
- Deploy the application to Kubernetes with high availability
- Use Kubernetes Secrets and ConfigMaps
- Export metrics using Spring Actuator and Prometheus
- Track authorization failures with a custom Prometheus metric

---

## 2. Technology Stack

| Category | Technology |
|---|---|
| Backend | Java 17, Spring Boot |
| Security | Spring Security, RBAC, BCrypt |
| Build Tool | Gradle |
| Cloud Emulation | LocalStack |
| Storage | S3 |
| Database | DynamoDB |
| Infrastructure as Code | Terraform |
| Containerization | Docker |
| Orchestration | Kubernetes |
| Monitoring | Spring Actuator, Micrometer, Prometheus |

---

## 3. Project Structure

```text
secure-cloud-infra/
├── src/
│   └── main/
│       ├── java/kz/narxoz/securecloud/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── model/
│       │   ├── repository/
│       │   ├── security/
│       │   └── service/
│       └── resources/
│           ├── static/
│           │   └── css/
│           ├── templates/
│           └── application.yaml
│
├── terraform/
│   ├── provider.tf
│   ├── variables.tf
│   ├── main.tf
│   └── outputs.tf
│
├── k8s/
│   ├── service-account.yaml
│   ├── app-secret.yaml
│   ├── app-configmap.yaml
│   ├── app-deployment.yaml
│   ├── app-service.yaml
│   └── network-policy.yaml
│
├── monitoring/
│   ├── prometheus-config.yaml
│   ├── prometheus-deployment.yaml
│   └── prometheus-service.yaml
│
├── Dockerfile
├── docker-compose.yml
├── build.gradle
└── README.md

4. User Roles

The application has three roles:

Username	Password	Role	Permissions
viewer	viewer123	ROLE_VIEWER	Can view files only
editor	editor123	ROLE_EDITOR	Can view and upload files
admin	admin123	ROLE_ADMIN	Full access, including admin endpoint

Roles are stored in DynamoDB and loaded by Spring Security during authentication.

Passwords are stored as BCrypt hashes, not as plain text.

5. Application Endpoints
Endpoint	Access
/login	Public
/dashboard	VIEWER, EDITOR, ADMIN
/files	VIEWER, EDITOR, ADMIN
/files/upload	EDITOR, ADMIN
/admin/secret	ADMIN only
/access-denied	Authenticated users
/actuator/prometheus	Prometheus metrics
6. Prerequisites

This project was tested on:

Windows 11
Docker Desktop with Kubernetes enabled
Java 17
Gradle Wrapper
Terraform
AWS CLI
kubectl

Required tools:

Docker Desktop
Kubernetes in Docker Desktop
Terraform
AWS CLI
kubectl
Git
Java 17

Check installation:

docker --version
docker compose version
kubectl version --client
terraform -version
aws --version
java -version
7. Start LocalStack

LocalStack is used as a local AWS emulator for S3 and DynamoDB.

From the project root:

docker compose up -d

Check container status:

docker ps

Check LocalStack health:

curl.exe http://localhost:4566/_localstack/health

Expected services:

s3: available
dynamodb: available
8. Provision Infrastructure with Terraform

Terraform creates:

S3 bucket: documents-bucket
DynamoDB table: users

Go to the Terraform folder:

cd terraform

Initialize Terraform:

terraform init

Apply infrastructure:

terraform apply

Type:

yes

Verify S3 bucket:

aws --endpoint-url=http://localhost:4566 s3 ls

Expected result:

documents-bucket

Verify DynamoDB table:

aws --endpoint-url=http://localhost:4566 dynamodb list-tables

Expected result:

{
    "TableNames": [
        "users"
    ]
}
9. Run the Application Locally

From the project root:

./gradlew bootRun

Or run the application directly from IntelliJ IDEA:

SecureCloudInfraApplication

Open:

http://localhost:8080

Login with one of the test users:

viewer / viewer123
editor / editor123
admin / admin123
10. Verify DynamoDB Users

After starting the application, users are automatically created in DynamoDB.

Check users:

aws --endpoint-url=http://localhost:4566 dynamodb scan --table-name users

Expected users:

viewer
editor
admin

Passwords are stored as BCrypt hashes.

11. Verify S3 Upload

Login as:

editor / editor123

or:

admin / admin123

Open:

http://localhost:8080/files/upload

Upload a file.

Then verify through AWS CLI:

aws --endpoint-url=http://localhost:4566 s3 ls s3://documents-bucket

The uploaded file should appear in the bucket.

12. Build Docker Image

From the project root:

docker build -t secure-cloud-infra:1.0 .

Check image:

docker images

Expected image:

secure-cloud-infra:1.0

The Dockerfile uses a non-root system user:

USER spring

This improves container security.

13. Deploy to Kubernetes

Apply Kubernetes manifests:

kubectl apply -f k8s/

Check pods:

kubectl get pods

Expected result:

secure-cloud-app-xxxxx   1/1   Running
secure-cloud-app-yyyyy   1/1   Running

Check deployment:

kubectl get deployment

Expected:

secure-cloud-app   2/2

Check service:

kubectl get service

Application is available at:

http://localhost:30080
14. Kubernetes Configuration

The application uses:

Secret
secure-cloud-secret

Stores:

AWS_ACCESS_KEY_ID
AWS_SECRET_ACCESS_KEY
ConfigMap
secure-cloud-config

Stores:

AWS_ENDPOINT_URL
APP_S3_BUCKET
APP_DYNAMODB_TABLE
ServiceAccount
secure-cloud-sa

Used by the application deployment with least privilege.

Check:

kubectl get serviceaccount
kubectl describe deployment secure-cloud-app

Expected:

Service Account: secure-cloud-sa
15. Network Policy

The project includes a Kubernetes NetworkPolicy:

secure-cloud-network-policy

Apply:

kubectl apply -f k8s/network-policy.yaml

Check:

kubectl get networkpolicy

Expected:

secure-cloud-network-policy

The policy demonstrates network isolation and restricts application pod traffic according to the project security requirements.

Note: In this setup, LocalStack runs outside Kubernetes through Docker Compose, and the application connects to it using:

host.docker.internal:4566
16. Deploy Prometheus

Apply monitoring manifests:

kubectl apply -f monitoring/

Check Prometheus pod:

kubectl get pods

Check service:

kubectl get service

Prometheus is available at:

http://localhost:30090
17. Verify Prometheus Metrics

Open Prometheus:

http://localhost:30090

Run query:

up

Expected result:

up{instance="secure-cloud-service:8080", job="secure-cloud-app"} 1
18. Authorization Failure Metric

The application exposes a custom metric:

security_authorization_failures_total

This metric counts 403 Forbidden authorization failures.

To test:

Login as:
viewer / viewer123
Try to open:
http://localhost:30080/files/upload
The application redirects to:
/access-denied
Open Prometheus and run:
security_authorization_failures_total

Expected value:

1 or higher
19. Security Features

This project implements several security practices:

Role-Based Access Control with Spring Security
Three user roles: VIEWER, EDITOR, ADMIN
Passwords stored with BCrypt hashing
Users and roles stored in DynamoDB
Cloud credentials stored in Kubernetes Secrets
Application settings stored in ConfigMap
Docker container runs as a non-root user
Kubernetes ServiceAccount follows least privilege
NetworkPolicy is included
Authorization failures are monitored with Prometheus
20. Useful Commands
LocalStack
docker compose up -d
docker compose down
docker ps
curl.exe http://localhost:4566/_localstack/health
Terraform
cd terraform
terraform init
terraform plan
terraform apply
terraform destroy
AWS CLI with LocalStack
aws --endpoint-url=http://localhost:4566 s3 ls
aws --endpoint-url=http://localhost:4566 s3 ls s3://documents-bucket
aws --endpoint-url=http://localhost:4566 dynamodb list-tables
aws --endpoint-url=http://localhost:4566 dynamodb scan --table-name users
Docker
docker build -t secure-cloud-infra:1.0 .
docker images
Kubernetes
kubectl apply -f k8s/
kubectl get pods
kubectl get deployment
kubectl get service
kubectl get serviceaccount
kubectl get networkpolicy
kubectl describe deployment secure-cloud-app
Prometheus
kubectl apply -f monitoring/
kubectl get pods
kubectl get service

Open:

http://localhost:30090
21. Defense Checklist

During the defense, demonstrate:

Terraform creates S3 and DynamoDB in LocalStack.
Users and roles are stored in DynamoDB.
Viewer can only view files.
Editor can view and upload files.
Admin has full access and can open the admin endpoint.
Uploaded files appear in LocalStack S3.
Docker image is built successfully.
Kubernetes runs two replicas.
Kubernetes Secret and ConfigMap are used.
ServiceAccount is attached to the application pod.
NetworkPolicy exists.
Prometheus collects application metrics.
security_authorization_failures_total increases after 403 Access Denied.
22. Notes

This project was tested on Windows 11 with Docker Desktop Kubernetes.

LocalStack runs through Docker Compose, while the Spring Boot application runs either locally or inside Kubernetes.

For Kubernetes deployment, the application connects to LocalStack using:

http://host.docker.internal:4566