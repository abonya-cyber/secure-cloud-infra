# Defense Notes

## 1. Project Summary

This project is a secure cloud-native infrastructure project.

It uses:

- Java Spring Boot for the web application
- Spring Security for RBAC
- LocalStack as a local AWS emulator
- Terraform for infrastructure as code
- S3 for file storage
- DynamoDB for users and roles
- Docker for containerization
- Kubernetes for orchestration
- Prometheus for monitoring

The main goal is to protect cloud operations using role-based access control and deploy the application using cloud-native infrastructure practices.

---

## 2. Main Architecture

The user logs in through Spring Security.

Spring Security loads users and roles from DynamoDB.

Depending on the role, the user can access different endpoints.

The application reads and uploads files to S3 in LocalStack.

The infrastructure is created by Terraform.

The application is containerized with Docker and deployed to Kubernetes with 2 replicas.

Prometheus collects application metrics from Spring Actuator.

---

## 3. Roles

| Role | Permission |
|---|---|
| ROLE_VIEWER | Can only view files |
| ROLE_EDITOR | Can view and upload files |
| ROLE_ADMIN | Full access and admin endpoint |

Test users:

| Username | Password |
|---|---|
| viewer | viewer123 |
| editor | editor123 |
| admin | admin123 |

---

## 4. What to Show During Defense

### Step 1: Show LocalStack

Command:

```powershell
docker ps
```

Explain:

LocalStack is running locally and emulates AWS services.

---

### Step 2: Show Terraform resources

Commands:

```powershell
aws --endpoint-url=http://localhost:4566 s3 ls
aws --endpoint-url=http://localhost:4566 dynamodb list-tables
```

Explain:

Terraform created an S3 bucket for files and a DynamoDB table for users and roles.

Expected result:

```text
S3 bucket: documents-bucket
DynamoDB table: users
```

---

### Step 3: Show DynamoDB users

Command:

```powershell
aws --endpoint-url=http://localhost:4566 dynamodb scan --table-name users
```

Explain:

Users and roles are stored in DynamoDB. Passwords are stored as BCrypt hashes, not as plain text.

Expected users:

```text
viewer
editor
admin
```

---

### Step 4: Show the application

Open:

```text
http://localhost:30080
```

Login as:

```text
viewer / viewer123
```

Show:

- viewer can open `/files`
- viewer cannot open `/files/upload`
- viewer cannot open `/admin/secret`

Then login as:

```text
editor / editor123
```

Show:

- editor can view files
- editor can upload files
- editor cannot open `/admin/secret`

Then login as:

```text
admin / admin123
```

Show:

- admin can view files
- admin can upload files
- admin can open `/admin/secret`

---

### Step 5: Show uploaded file in S3

Command:

```powershell
aws --endpoint-url=http://localhost:4566 s3 ls s3://documents-bucket
```

Explain:

Uploaded files are stored in LocalStack S3.

---

### Step 6: Show Kubernetes deployment

Commands:

```powershell
kubectl get pods
kubectl get deployment
kubectl get service
kubectl get serviceaccount
kubectl get networkpolicy
```

Explain:

The application runs in Kubernetes with 2 replicas for high availability.

It uses:

- Kubernetes Secret for AWS credentials
- Kubernetes ConfigMap for application settings
- ServiceAccount with least privilege
- NetworkPolicy for network security

Expected deployment result:

```text
secure-cloud-app   2/2
```

---

### Step 7: Show Prometheus

Open:

```text
http://localhost:30090
```

Query:

```promql
up
```

Explain:

Prometheus successfully scrapes metrics from the Spring Boot application.

Expected result:

```text
up{instance="secure-cloud-service:8080", job="secure-cloud-app"} 1
```

Then query:

```promql
security_authorization_failures_total
```

Explain:

This custom metric counts 403 Forbidden authorization failures.

To increase the metric:

1. Login as viewer.
2. Try to open `/files/upload`.
3. The application redirects to Access Denied.
4. Prometheus counter increases.

---

## 5. Short English Explanation

This project implements a secure cloud-native infrastructure using Spring Boot, LocalStack, Terraform, Docker, Kubernetes, and Prometheus.

The application provides role-based access control with three roles: viewer, editor, and admin.

Users and roles are stored in DynamoDB, and passwords are stored as BCrypt hashes.

Files are stored in an S3 bucket created by Terraform in LocalStack.

The application is containerized with Docker and deployed to Kubernetes with two replicas.

Kubernetes Secrets store AWS credentials, and ConfigMap stores application settings.

A Kubernetes ServiceAccount is used for the application pod with the principle of least privilege.

A NetworkPolicy is included to demonstrate network-level security.

Prometheus collects metrics from Spring Actuator, including a custom metric that counts authorization failures.

---

## 6. Detailed English Speech

Hello, today I will present my final exam project: Secure Cloud-Native Infrastructure and Managed Services.

The main goal of this project is to deploy a secure web application using cloud-native technologies. The application works with cloud storage services, but instead of real AWS, I use LocalStack as a local AWS emulator.

First, I created the infrastructure using Terraform. Terraform provisions an S3 bucket called `documents-bucket` for file storage and a DynamoDB table called `users` for storing user data and roles.

The web application is built with Java Spring Boot and Gradle. For security, I implemented role-based access control using Spring Security. There are three roles: viewer, editor, and admin.

The viewer role can only view files. The editor role can view and upload files. The admin role has full access, including access to a sensitive admin endpoint.

Users and roles are stored in DynamoDB. Passwords are not stored in plain text. They are encrypted using BCrypt.

The application integrates with S3 in LocalStack. When an editor or admin uploads a file, the file is stored in the S3 bucket. The files page reads the list of files directly from S3.

I also containerized the application using Docker. The Dockerfile uses a non-root user named `spring`, which improves container security.

Then I deployed the application to Kubernetes. The deployment runs two replicas for high availability. I also created a NodePort service, so the application is accessible through `localhost:30080`.

For secure configuration, I used Kubernetes Secrets for AWS credentials and ConfigMap for application settings such as the LocalStack endpoint, S3 bucket name, and DynamoDB table name.

I also created a ServiceAccount for the application pod and added a NetworkPolicy to demonstrate network security.

For monitoring, I enabled Spring Boot Actuator and Prometheus metrics. Prometheus is deployed inside Kubernetes and is available at `localhost:30090`.

I also created a custom metric called `security_authorization_failures_total`. This metric counts authorization failures, for example when a viewer tries to access the upload page and receives Access Denied.

Overall, this project demonstrates Infrastructure as Code, secure application development, containerization, Kubernetes orchestration, cloud service integration, and monitoring.

---

## 7. Important Commands

### Start LocalStack

```powershell
docker compose up -d
```

### Check LocalStack

```powershell
docker ps
curl.exe http://localhost:4566/_localstack/health
```

### Deploy infrastructure

```powershell
cd terraform
terraform init
terraform apply
```

### Check S3 and DynamoDB

```powershell
aws --endpoint-url=http://localhost:4566 s3 ls
aws --endpoint-url=http://localhost:4566 dynamodb list-tables
aws --endpoint-url=http://localhost:4566 dynamodb scan --table-name users
```

### Build Docker image

```powershell
docker build -t secure-cloud-infra:1.0 .
```

### Deploy application to Kubernetes

```powershell
kubectl apply -f k8s/
```

### Check Kubernetes

```powershell
kubectl get pods
kubectl get deployment
kubectl get service
kubectl get serviceaccount
kubectl get networkpolicy
```

### Deploy Prometheus

```powershell
kubectl apply -f monitoring/
```

### Open application

```text
http://localhost:30080
```

### Open Prometheus

```text
http://localhost:30090
```

---

## 8. Demo Scenario

### Demo 1: Viewer role

Login:

```text
viewer / viewer123
```

Show:

```text
/files works
/files/upload gives Access Denied
/admin/secret gives Access Denied
```

Explanation:

Viewer has read-only access.

---

### Demo 2: Editor role

Login:

```text
editor / editor123
```

Show:

```text
/files works
/files/upload works
/admin/secret gives Access Denied
```

Explanation:

Editor can view and upload files, but cannot access admin endpoints.

---

### Demo 3: Admin role

Login:

```text
admin / admin123
```

Show:

```text
/files works
/files/upload works
/admin/secret works
```

Explanation:

Admin has full access.

---

### Demo 4: S3 integration

Upload a file as editor or admin.

Then run:

```powershell
aws --endpoint-url=http://localhost:4566 s3 ls s3://documents-bucket
```

Explanation:

The uploaded file is stored in LocalStack S3.

---

### Demo 5: Prometheus authorization failures

Login as viewer and open:

```text
http://localhost:30080/files/upload
```

Then open Prometheus:

```text
http://localhost:30090
```

Run query:

```promql
security_authorization_failures_total
```

Explanation:

The metric increases when access is denied.

---

## 9. Common Questions and Answers

### Question: Why did you use LocalStack?

Answer:

I used LocalStack because it allows me to emulate AWS services locally. This makes the project easier to run and test without using real AWS resources.

---

### Question: Why did you use Terraform?

Answer:

Terraform is used to define infrastructure as code. In this project, Terraform automatically creates the S3 bucket and DynamoDB table in LocalStack.

---

### Question: Where are users stored?

Answer:

Users are stored in DynamoDB. The table name is `users`.

---

### Question: Are passwords stored as plain text?

Answer:

No. Passwords are stored as BCrypt hashes.

---

### Question: How does RBAC work?

Answer:

RBAC is implemented using Spring Security. Each user has a role, and each endpoint is protected based on required roles.

For example:

- `/files` is available for viewer, editor, and admin
- `/files/upload` is available only for editor and admin
- `/admin/secret` is available only for admin

---

### Question: Why do you use Kubernetes Secrets?

Answer:

Secrets are used to store sensitive values such as AWS access key and secret key. These values are not hardcoded in the application code.

---

### Question: Why do you use ConfigMap?

Answer:

ConfigMap stores non-sensitive configuration such as LocalStack endpoint, S3 bucket name, and DynamoDB table name.

---

### Question: Why are there 2 replicas?

Answer:

The application runs with 2 replicas to provide high availability. If one pod fails, another pod can still serve requests.

---

### Question: What does Prometheus monitor?

Answer:

Prometheus collects metrics from Spring Boot Actuator. It also collects a custom metric called `security_authorization_failures_total`, which counts authorization failures.

---

### Question: What is the purpose of NetworkPolicy?

Answer:

NetworkPolicy is used to demonstrate network-level security by controlling pod traffic.

---

### Question: Does the Docker container run as root?

Answer:

No. The Dockerfile creates and uses a non-root user named `spring`.

---

## 10. Final Checklist

Before defense, check:

```text
LocalStack is running
Terraform resources are created
S3 bucket exists
DynamoDB table exists
Users exist in DynamoDB
Application Docker image exists
Kubernetes pods are running
Deployment has 2 replicas
Service is available on localhost:30080
Prometheus is available on localhost:30090
RBAC works for viewer/editor/admin
File upload works with S3
Prometheus metric security_authorization_failures_total works
```

Commands:

```powershell
docker ps
aws --endpoint-url=http://localhost:4566 s3 ls
aws --endpoint-url=http://localhost:4566 dynamodb list-tables
kubectl get pods
kubectl get deployment
kubectl get service
kubectl get networkpolicy
```