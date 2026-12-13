<div align="center">

# 🧾 Système de Facturation et de Devis

**A web application for customer management, invoice generation and PDF export.**

<br/>

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-6DB33F?logo=springboot)
![MySQL](https://img.shields.io/badge/MySQL-Database-4479A1?logo=mysql)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-Template%20Engine-005F0F?logo=thymeleaf)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?logo=apachemaven)

</div>

---

## 📌 Overview

**Système de Facturation et de Devis** is a Java-based web application developed with Spring Boot. It provides a centralized solution for managing individual and business customers, generating invoices, applying automatic discounts based on customer loyalty, and exporting invoices as PDF documents.

The application uses Spring Data JPA for database management and Thymeleaf for server-side rendering.

## ✨ Key Features

- **Customer Management:** Create and manage individual and business customers.
- **Automatic Discounts:** Calculate discounts for business customers according to their loyalty level.
- **Invoice Management:** Create and delete customer invoices.
- **Customer Search:** Search customers by name.
- **Advanced Filtering:** Filter customers by minimum amount or loyalty level.
- **PDF Export:** Generate and download invoices in PDF format.
- **Responsive Interface:** Web interface powered by Thymeleaf.

## 🛠️ Technology Stack

| Category | Technologies |
|---|---|
| Backend | Java 17, Spring Boot 3.2.5 |
| Web Framework | Spring Web |
| ORM | Spring Data JPA, Hibernate |
| Frontend | Thymeleaf, HTML, CSS |
| Database | MySQL |
| PDF Generation | OpenPDF |
| Build Tool | Maven |

## 📂 Project Structure

```text
src/
├── main/
│   ├── java/com/example/demoApp/
│   │   ├── controller/       # HTTP controllers
│   │   ├── model/            # JPA entities
│   │   ├── repository/       # Data access layer
│   │   └── service/          # Business logic
│   │
│   └── resources/
│       ├── application.properties
│       ├── database/         # SQL database backup (optional)
│       └── templates/        # Thymeleaf views
│
└── test/
    └── java/com/example/demoApp/
```

## 🚀 Getting Started

### Prerequisites

Make sure you have installed:

- JDK 17 or later
- MySQL Server
- Git
- A modern web browser

Maven Wrapper (`mvnw` and `mvnw.cmd`) is included, so a global Maven installation is not required.

### 1. Clone the repository

```bash
git clone https://github.com/MohamedLehdhane/Systeme-Facturation-Devis.git
cd Systeme-Facturation-Devis
```

### 2. Configure the database

Open:

`src/main/resources/application.properties`

Configure your MySQL connection:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/facture_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

Replace the username and password with your local MySQL credentials.

Hibernate is configured with `ddl-auto=update`, allowing tables to be created or updated automatically when the application starts.

### 3. Run the application

**Windows (PowerShell):**

```powershell
.\mvnw.cmd clean spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw clean spring-boot:run
```

### 4. Access the application

Open your browser:

```text
http://localhost:8080
```

## 🗄️ Database

The application uses MySQL with the database name:

`facture_db`

Hibernate manages the database schema through Spring Data JPA.

An optional SQL backup can be placed in:

```text
src/main/resources/database/facture_db.sql
```

The backup is not included in the repository by default and is not automatically imported.

## 🧪 Build & Testing

**Build the project:**

```powershell
.\mvnw.cmd clean package
```

**Run tests:**

```powershell
.\mvnw.cmd test
```

The generated application package is available in the `target/` directory.

## 🔒 Security & Privacy

- Database credentials should be configured locally.
- Never commit passwords or sensitive configuration files.
- Keep personal customer information out of public test datasets.

## 👨‍💻 Author

**Mohamed LEHDHANE**

Engineering Student | Cybersecurity & Digital Trust  
ENSAJ – Université Chouaïb Doukkali

- GitHub: [@MohamedLehdhane](https://github.com/MohamedLehdhane)

---

<div align="center">

**Developed by Mohamed LEHDHANE**

</div>