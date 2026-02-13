# 🛒 Hansagiri Food City – Microservices-Based Grocery Ordering System

## 📌 Project Overview

Hansagiri Food City is a **microservices-based local e-commerce application** designed to support **online grocery ordering and doorstep delivery**.  
The system is implemented using **Spring Boot** and follows modern **microservices architecture principles**.

The platform supports a **Cash on Delivery (COD)** model, making it suitable for small and local businesses.

---

## 🚀 **Current Project Status**

**Phase:** Foundation & Infrastructure (Phase 1)  
**Completed Sessions:** 2/12 (16.7% Complete)  
**Last Updated:** February 13, 2026

### ✅ **What's Working Now**

- **Service Discovery:** ✅ Eureka Server running on port 8761
- **API Gateway:** ✅ Spring Cloud Gateway running on port 8090 with routing
- **Catalog Service:** ✅ Product catalog service on port 8081
- **Gateway Routing:** ✅ Requests to `/api/catalog/*` properly forwarded
- **Service Registration:** ✅ All services automatically registered with Eureka

### 🌐 **Live Endpoints**

You can access these services now:

- **Eureka Dashboard:** http://localhost:8761
- **API Gateway Health:** http://localhost:8090/health
- **Catalog via Gateway:** http://localhost:8090/api/catalog/health
- **Direct Catalog:** http://localhost:8081/catalog/health

---

## 🎯 Objectives

- Design a microservices-based backend using Spring Boot
- Demonstrate service decomposition using a real-world domain
- Implement RESTful APIs with clear separation of concerns
- Apply DevOps practices such as Dockerization
- Support role-based interactions (Admin, Customer, Delivery Staff)

---

## 🧱 System Architecture

The system consists of multiple independent microservices managed under a **parent Maven project**.

### Microservices Implementation Status

| Service                   | Status         | Port | Description                         |
| ------------------------- | -------------- | ---- | ----------------------------------- |
| `service-discovery`       | ✅ **LIVE**    | 8761 | Eureka service registry             |
| `api-gateway`             | ✅ **LIVE**    | 8090 | Spring Cloud Gateway with routing   |
| `catalog-service`         | ✅ **LIVE**    | 8081 | Product catalog management          |
| `user-management-service` | ⏳ **NEXT**    | 8082 | User authentication & authorization |
| `cart-service`            | 📅 **PLANNED** | 8083 | Shopping cart with Redis            |
| `order-service`           | 📅 **PLANNED** | 8084 | Order management & tracking         |
| `notification-service`    | 📅 **PLANNED** | 8085 | Email & notification handling       |

---

## 🛠️ Technology Stack

- **Backend:** Spring Boot 3.4.2 (Java 21)
- **Build Tool:** Maven Multi-Module
- **Architecture:** Microservices with Service Discovery
- **API Gateway:** Spring Cloud Gateway
- **Service Registry:** Netflix Eureka
- **Database:** PostgreSQL (per service)
- **Caching:** Redis (for cart service)
- **Messaging:** RabbitMQ (for notifications)
- **API Style:** REST with standardized responses
- **Containerization:** Docker & Docker Compose
- **Version Control:** Git & GitHub

---
