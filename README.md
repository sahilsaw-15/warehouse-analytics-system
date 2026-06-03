# Warehouse Analytics System

## Supply Chain Intelligence Platform | Java Swing | MySQL | JDBC | Maven

A comprehensive Java-based Warehouse Analytics and Supply Chain Intelligence platform designed to transform operational warehouse and supply chain data into actionable business insights.

The application integrates secure user management, database-driven analytics, demand forecasting, supplier performance evaluation, and profitability optimization within a unified desktop environment. Built using Java Swing and MySQL, the system enables users to analyze large-scale warehouse datasets through interactive dashboards and advanced analytical modules.

---

## Project Overview

Warehouse and supply chain managers often require a centralized solution to monitor operations, evaluate supplier performance, analyze demand trends, and improve business profitability.

The Warehouse Analytics System addresses these challenges by providing:

* Secure user authentication and role-based access control
* Automated CSV data loading into a relational database
* Interactive analytical dashboards
* Demand forecasting capabilities
* Supplier performance monitoring
* Profitability and revenue analysis
* Real-time database-driven reporting

The system follows Object-Oriented Programming principles and implements a layered architecture to ensure scalability, maintainability, and separation of concerns.

---

## Key Features

### User Management & Security

* Secure login system
* Role-based access control
* Admin and Regular User accounts
* Password management functionality
* Database-backed user authentication

### Data Management

* Automated CSV data import
* MySQL database integration
* JDBC-based data access
* Repository pattern implementation
* Persistent data storage

### Analytics & Business Intelligence

#### Main Analysis

* Customer Segment Analysis
* Market Analysis
* Regional Analysis
* Country Analysis
* Department Analysis
* Product Category Analysis
* Product-Level Analysis

#### Demand Forecasting

* Monthly demand trends
* Sales forecasting
* Order quantity analysis
* Inventory demand insights

#### Supplier Performance Analysis

* Average delivery delay tracking
* Late delivery rate analysis
* Cancellation rate monitoring
* On-time delivery performance metrics

#### Profitability Optimization

* Revenue analysis
* Profit analysis
* Discount impact assessment
* Best-performing product identification
* Low-performing product detection

---

## Technology Stack

| Layer                   | Technology                        |
| ----------------------- | --------------------------------- |
| Programming Language    | Java                              |
| User Interface          | Java Swing                        |
| Database                | MySQL                             |
| Database Connectivity   | JDBC                              |
| Build Tool              | Maven                             |
| Development Environment | IntelliJ IDEA                     |
| Architecture            | Object-Oriented Programming (OOP) |

---

## System Architecture

```text
Presentation Layer
        ↓
Business Logic Layer
        ↓
Data Access Layer
        ↓
MySQL Database
```

### Presentation Layer

Responsible for user interaction and visualization.

Components:

* LoginFrame
* DashboardFrame
* AdminDashboard
* UserDashboard
* ChangePasswordPanel

### Business Logic Layer

Handles analytical processing and business rules.

Modules:

* MainAnalysis
* DemandForecast
* SupplierPerformance
* ProfitabilityOptimization

### Data Access Layer

Manages database operations and data loading.

Components:

* DatabaseConnection
* WarehouseRepository
* CSVLoader
* UserManager

---

## OOP Principles Implemented

### Inheritance

```text
User
 ├── AdminUser
 └── RegularUser
```

### Polymorphism

* Dynamic dashboard loading using common user behavior

### Encapsulation

* Private attributes with controlled access through getters and setters

### Abstraction

* Abstract User class
* PasswordChangeable interface

### Design Patterns

* Repository Pattern
* Singleton Pattern (Database Connection)

---

## Application Workflow

```text
Application Start
        ↓
Login Screen
        ↓
Credential Validation
        ↓
Role Verification
        ↓
Admin Dashboard / User Dashboard
        ↓
Select Analytics Module
        ↓
Generate Insights
        ↓
Logout
```

---

## Project Structure

```text
Warehouse_Analytics
│
├── pom.xml
│   └── Maven project configuration and dependencies
│
├── README.md
│   └── Project documentation
│
├── src
│   │
│   ├── main
│   │   └── java
│   │       └── com.groupSDP
│   │
│   │           ├── access
│   │           │   └── User authentication, authorization, and role management
│   │           │
│   │           ├── data
│   │           │   └── CSV data loading and preprocessing
│   │           │
│   │           ├── db
│   │           │   └── Database connectivity and repository operations
│   │           │
│   │           ├── features
│   │           │   ├── Main Analysis
│   │           │   ├── Demand Forecasting
│   │           │   ├── Supplier Performance Analysis
│   │           │   └── Profitability Optimization
│   │           │
│   │           ├── ui
│   │           │   └── Login screens, dashboards, and user interfaces
│   │           │
│   │           └── variables
│   │               └── Data models and business entities
│   │
│   └── test
│       └── Unit testing and validation
│
└── MySQL Database
    └── Persistent storage for users, orders, products, suppliers, and analytics data
```

## Installation & Setup

### Prerequisites

* Java 17+
* MySQL Server
* MySQL Workbench
* Maven
* IntelliJ IDEA
* Git

### Clone Repository

```bash
git clone https://github.com/sahilsaw-15/warehouse-analytics-system.git
```

### Configure Database

1. Install MySQL Server.
2. Create the required database schema.
3. Update database credentials in the DatabaseConnection class.

### Run Application

1. Open the project in IntelliJ IDEA.
2. Build the Maven project.
3. Import the supply chain CSV dataset.
4. Run `Main.java`.
5. Login using valid user credentials.

---

## Future Enhancements

- Implement Machine Learning models for more accurate demand forecasting.
- Add inventory optimization with automated reorder point recommendations.
- Develop a real-time alert system for stockouts, delivery delays, and supplier risks.
- Enhance dashboard visualization with interactive charts and KPI monitoring.
- Enable report export functionality in PDF and Excel formats.
- Integrate IoT and Industry 4.0 technologies for real-time warehouse monitoring.
- Deploy the application on cloud platforms with REST API support.

---

## Learning Outcomes

This project demonstrates practical implementation of:

* Object-Oriented Programming
* Java Desktop Application Development
* Database Design and Integration
* JDBC Connectivity
* Data Analytics
* Business Intelligence Systems
* Software Architecture
* Design Patterns

---


## Authors
- Sawant, Sahil 
- Montalvan, Daniel 
- Elsayed, Abdelrahman  
- Covaria, Sergio  
- Bhogal, Parminder Singh  

---


