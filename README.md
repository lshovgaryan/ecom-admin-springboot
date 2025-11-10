# 🛍️ E-Commerce Admin Backend (Spring Boot)

This project is a **RESTful Java Spring Boot backend** built for managing products, categories, users, and orders in an
e-commerce system.  
It is part of my **personal portfolio** to demonstrate full-stack development, authentication, and clean architecture
practices.

---

## 🚀 Tech Stack

- **Java 24**
- **Spring Boot 3.5**
- **Spring Security (JWT Auth)**
- **Spring Data JPA + PostgreSQL**
- **Flyway DB migrations**
- **Stripe SDK** for payments (demo)
- **OpenAPI (Swagger UI)** for REST docs

---

## ⚙️ Features

- 🔐 JWT-based authentication (login / register / role-based access)
- 🗃️ CRUD APIs for products, categories, and orders
- 🧑‍💼 Admin-only management endpoints
- 💳 Stripe integration ready
- 🧩 OpenAPI documentation at `/swagger-ui.html`
- 🗄️ Database migrations with Flyway

---

## 🧱 Project Structure

```
ecom-admin-springboot/
 ├── src/
 │   ├── main/
 │   │   ├── java/com/example/ecomadmin/
 │   │   │   ├── auth/          # Auth controllers and filters
 │   │   │   ├── config/        # Security & JWT config
 │   │   │   ├── product/       # Product CRUD
 │   │   │   ├── category/      # Category CRUD
 │   │   │   ├── order/         # Order endpoints
 │   │   │   └── user/          # User repository & models
 │   │   └── resources/
 │   │       ├── db/migration/  # Flyway migrations
 │   │       └── application.yml
 ├── pom.xml
 └── README.md
```

---

## 🧰 Setup & Run

### 1️⃣ Configure PostgreSQL

Create a local database:

```bash
createdb ecom
```

Then set credentials in `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ecom
    username: app
    password: app
```

### 2️⃣ Run Migrations

Flyway runs automatically on startup.

### 3️⃣ Start the Server

```bash
mvn spring-boot:run
```

API runs at `http://localhost:8080`

---

## 🔑 Default Admin Login

```
email: admin@ecom.com
password: admin123
```

---

## 📖 API Docs

Swagger UI is available at:

```
http://localhost:8080/swagger-ui/index.html
```

---

## 👤 Author

**Levon Shovgaryan**  
Full-stack engineer | Building portfolio projects with modern Java & React stacks.

---

## 📜 License

This project is open-sourced for demonstration and portfolio purposes.  
You’re free to clone and explore it.
