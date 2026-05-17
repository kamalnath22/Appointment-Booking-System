# 📅 BookFlow: Appointment Booking System

![Java](https://img.shields.io/badge/Java-17-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)
![React](https://img.shields.io/badge/React-19-blue.svg)
![Tailwind CSS](https://img.shields.io/badge/Tailwind-v4-06B6D4.svg)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)
![Docker](https://img.shields.io/badge/Docker-Supported-blue.svg)

A modern, production-ready Full Stack Appointment Booking System designed for scale and enterprise use.

## ✨ Features

### Frontend (Modern UI)
* **React + Vite**: Lightning-fast frontend tooling and development server.
* **Tailwind CSS v4**: Beautiful, responsive, and completely custom "dark-mode first" aesthetic.
* **Premium Design**: Modern gradient texts, glassmorphism containers, and smooth UI transitions.

### Backend (Spring Boot API)
* **JWT Authentication**: Secured endpoints using JSON Web Tokens with persistent Refresh Tokens.
* **JPA Auditing**: Automated timestamp tracking (`@CreatedDate` / `@LastModifiedDate`) via `BaseEntity`.
* **Soft Deletes**: Uses `@SQLDelete` and `@SQLRestriction` to preserve database integrity and historical records when deleting.
* **Clean Architecture**: Follows SOLID principles with strict separation between Controllers, Services, Repositories, and DTOs.
* **Global Exception Handling**: Centralized controller advice for structured error responses (e.g., catching JWT parsing exceptions and returning clean API responses).
* **Interactive API Docs**: Built-in Swagger/OpenAPI documentation.

### DevOps & Deployment
* **Dockerized Ecosystem**: Included `Dockerfile` and `docker-compose.yml` for seamless multi-container orchestration (MySQL + Backend + Frontend).
* **CI/CD Pipeline**: GitHub Actions configured to automatically build backend and frontend upon push.

---

## 🚀 Getting Started

### Prerequisites
* **Java 17**
* **Node.js (18+)**
* **Docker & Docker Compose** (Optional, for containerized run)
* **Maven**

### Option 1: Quick Start (Local Script)

The easiest way to boot up both the Spring Boot Backend and the Vite React Frontend simultaneously is to use the provided shell script:

```bash
chmod +x run.sh
./run.sh
```

### Option 2: Run via Docker Compose (Production-Like)

This spins up the MySQL Database, the Spring Boot API, and the Nginx-hosted React app.

```bash
docker-compose up --build -d
```

---

## 📡 Accessing the Application

Once running, you can access the application via:
* **Frontend UI**: [http://localhost:5173](http://localhost:5173) (Or port `80` if using Docker)
* **Backend API Base**: [http://localhost:8080/api](http://localhost:8080/api)
* **Swagger API Documentation**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

### 🔑 Test Credentials
The database automatically seeds with test accounts upon initialization:
* **Admin**: `admin@example.com` / `password`
* **User**: `user@example.com` / `password`

---

## 📂 Project Structure

```text
├── src/main/java/com/appointment/
│   ├── config/       # Swagger, Security, and JPA Configurations
│   ├── controller/   # REST Endpoints
│   ├── dto/          # Data Transfer Objects
│   ├── entity/       # Database Models & BaseEntity
│   ├── exception/    # Global Exception Handlers
│   ├── repository/   # Spring Data JPA Interfaces
│   ├── security/     # JWT Filters and Providers
│   └── service/      # Business Logic
├── frontend/
│   ├── src/          # React App Source Code
│   ├── vite.config.js# Vite Bundler configuration
│   └── index.css     # Tailwind v4 configuration
├── docker-compose.yml# Multi-container orchestration
└── run.sh            # Local environment execution script
```

---
*Built as a professional portfolio project demonstrating modern Full Stack Java capabilities.*
