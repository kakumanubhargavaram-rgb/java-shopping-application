# Online Shopping Application – Microservices Architecture

A Java-based Online Shopping Application developed using **Spring Boot and Microservices Architecture**. The project demonstrates how an online shopping system can be divided into independent services that communicate with each other through an API Gateway and service discovery.

## Project Overview

This application provides basic online shopping functionalities such as user registration, login, product management, order placement, and payment processing.

The application uses JWT-based authentication to secure protected APIs. Docker Compose is used to run the microservices and MySQL database together.

## Architecture

The project consists of six main components:

1. **API Gateway** – Acts as the single entry point for client requests and routes requests to the appropriate services.
2. **Discovery Server** – Uses Netflix Eureka for service registration and discovery.
3. **User Service** – Handles user registration, login, and user-related operations.
4. **Product Service** – Manages product information and inventory.
5. **Order Service** – Handles order placement and communicates with the Product and Payment services.
6. **Payment Service** – Creates and manages simulated payment records.

## Technologies Used

- Java
- Spring Boot
- Spring Cloud
- Spring Security
- JWT Authentication
- Spring Data JPA
- Spring Cloud Gateway
- Netflix Eureka
- OpenFeign
- MySQL
- Maven
- Docker and Docker Compose
- Swagger / OpenAPI
- Postman

## Project Structure

```text
java-shopping/
│
├── api-gateway/
├── discovery-server/
├── user-service/
├── product-service/
├── order-service/
├── payment-service/
│
├── mysql/
│   └── init.sql
│
├── docker-compose.yml
└── README.md
```

## Microservices and Ports

| Component | Port |
|---|---:|
| API Gateway | 8080 |
| Discovery Server | 8761 |
| Product Service | 8081 |
| User Service | 8082 |
| Order Service | 8083 |
| Payment Service | 8084 |

## Main Features

- User registration and login.
- JWT-based authentication.
- Secure access to protected APIs.
- Product creation and retrieval.
- Order placement.
- Product inventory updates during order processing.
- Automatic simulated payment record creation.
- Communication between services using OpenFeign.
- Service registration and discovery using Eureka.
- Centralized API routing through Spring Cloud Gateway.
- API documentation using Swagger UI.
- Containerized application deployment using Docker Compose.

## API Access

All API requests can be accessed through the API Gateway.

**Base URL:**

```text
http://localhost:8080
```

| Functionality | Endpoint |
|---|---|
| User Registration | `POST /auth/register` |
| User Login | `POST /auth/login` |
| Get Users | `GET /users` |
| Get Products | `GET /products` |
| Get Product by ID | `GET /products/{id}` |
| Create Product | `POST /products` |
| Create Order | `POST /orders` |
| Get Orders | `GET /orders` |
| Get Payments | `GET /payments` |

Protected endpoints require a valid JWT Bearer token.

## Running the Project

### Prerequisites

- Java Development Kit
- Docker Desktop
- Git
- Postman (for API testing)

### Run using Docker Compose

1. Open the project folder in VS Code.
2. Open the terminal.
3. Make sure Docker Desktop is running.
4. Set the database environment variables required by Docker Compose in PowerShell:

```powershell
$env:MYSQL_ROOT_PASSWORD="your-mysql-password"
$env:SPRING_DATASOURCE_PASSWORD="your-database-password"
```

5. Build and start the application:

```powershell
docker compose up --build
```

6. Check the running containers:

```powershell
docker compose ps
```

To stop the application:

```powershell
docker compose down
```

## Useful URLs

| Tool | URL |
|---|---|
| API Gateway | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| Eureka Dashboard | http://localhost:8761 |

## API Testing

The APIs were tested using Postman.

The testing process includes:

- User registration and login.
- JWT token generation.
- Accessing protected endpoints.
- Creating and retrieving products.
- Placing orders.
- Checking payment records.

## Database

The project uses MySQL with separate databases for the services:

- `userdb`
- `productdb`
- `orderdb`
- `paymentdb`

The database initialization script is available in the `mysql` folder.

## Payment Processing

Payment processing in this project is simulated for academic demonstration purposes. No real financial transactions or card payments are performed.

## Project Purpose

This project was developed as a college mini-project to demonstrate the practical implementation of Microservices Architecture using Spring Boot, service discovery, API Gateway, JWT authentication, inter-service communication, MySQL, and Docker.

---

**Project:** Online Shopping Application using Microservices Architecture  
**Technology:** Java, Spring Boot, MySQL, Docker  
**Repository:** [GitHub Repository](https://github.com/kakumanubhargavaram-rgb/java-shopping-application)
