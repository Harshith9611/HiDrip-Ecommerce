<div align="center">

# 👕 HiDrip

### Modern Fashion E-Commerce Platform built with Java Enterprise

> A secure, scalable, and production-ready fashion e-commerce platform developed using Java, JSP, Servlets, JDBC, MySQL, and Maven.

⭐ Secure Authentication &nbsp; | &nbsp; 🛒 Smart Shopping Experience &nbsp; | &nbsp; 📦 Order Management &nbsp; | &nbsp; 📊 Admin Dashboard

<br />

<!-- Badges -->
![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![JSP](https://img.shields.io/badge/JSP-Jakarta-007396?style=for-the-badge&logo=java)
![Jakarta Servlet](https://img.shields.io/badge/Jakarta_Servlet-6.0-black?style=for-the-badge)
![JDBC](https://img.shields.io/badge/JDBC-API-blue?style=for-the-badge)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Apache Tomcat](https://img.shields.io/badge/Tomcat-10-F8DC75?style=for-the-badge&logo=apachetomcat&logoColor=black)
![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)
![GitHub Last Commit](https://img.shields.io/github/last-commit/Harshith9611/HiDrip-Ecommerce?style=for-the-badge)
![GitHub Repo Size](https://img.shields.io/github/repo-size/Harshith9611/HiDrip-Ecommerce?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Active_Development-brightgreen?style=for-the-badge)

</div>

<hr />

## 📖 Table of Contents

- [Project Overview](#-project-overview)
- [Highlights](#-highlights)
- [Features](#-features)
- [Screenshots](#-screenshots)
- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Project Structure](#-project-structure)
- [Database Design](#-database-design)
- [Security Features](#-security-features)
- [Installation Guide](#-installation-guide)
- [Configuration](#-configuration)
- [Live Demo](#-live-demo)
- [Future Roadmap](#-future-roadmap)
- [Contributing](#-contributing)
- [License](#-license)
- [Author](#-author)

---

## 🎯 Project Overview

**HiDrip** is a secure, scalable, and responsive fashion e-commerce platform designed for modern consumers and business administrators. 

This project demonstrates enterprise software engineering concepts including **MVC Architecture**, **Layered Design**, **Secure Authentication**, **Inventory Management**, **Order Processing**, and **Production-ready Security**.

The primary objective of HiDrip is to provide a seamless, end-to-end online shopping experience. From browsing premium apparel collections to managing shopping carts and securely executing checkouts, the platform ensures frictionless consumer journeys. For business operations, it provides an intuitive administrative dashboard that enables real-time inventory tracking, order fulfillment, customer management, and sales analytics.

Built entirely on the Java Enterprise ecosystem without relying on heavyweight backend frameworks like Spring, HiDrip provides robust business value by emphasizing architectural understanding of the Servlet lifecycle, JDBC resource management, and raw MVC design patterns.

---

## ⭐ Highlights

- **MVC Architecture:** Robust separation of application logic, presentation, and routing.
- **DAO Pattern:** Centralized data access layer for all database interactions.
- **Layered Design:** Cleanly decoupled components ensuring scalability and maintainability.
- **Secure Authentication:** Highly secure identity management utilizing BCrypt and HttpOnly sessions.
- **Inventory Management:** Full CRUD operations for product catalogs and real-time stock tracking.
- **Order Processing:** Transactional checkout, dynamic PDF invoices, and complete order history.

---

## ✨ Features

### 🔐 Authentication
- **Secure Registration & Login:** Robust identity management.
- **Forgot Password:** Secure email-based recovery flow with automated email notifications.
- **Secure Session:** HTTP-only cookies with automatic timeouts.
- **BCrypt Password Encryption:** Industry-standard cryptographic hashing.

### 🛍️ Shopping Experience
- **Product Listing:** Dynamic product catalog with category filtering.
- **Product Details:** Rich product views supporting sizes and descriptions.
- **Category Browsing:** Intuitive navigation across various fashion categories.
- **Wishlist:** Save favorite items for later.
- **Shopping Cart:** Persistent cart management and real-time total calculation.

### 📦 Order Management
- **Checkout:** Seamless checkout workflow.
- **Order Placement:** Transactional order and inventory updates with a robust order success workflow.
- **Order Details:** Downloadable PDF invoices generated on-the-fly.
- **Order History:** Customer dashboard for tracking past purchases.

### 🛡️ Admin & Business
- **Dashboard:** High-level metrics and system health.
- **Inventory:** Real-time SKU-level inventory tracking linked to specific product sizes.
- **Product Management:** CRUD operations for the product catalog.
- **Customer Management:** Supervise and manage registered user accounts.
- **Analytics:** Visualized sales and growth data using Chart.js.

### 🔒 Enterprise Security
- **SQL Injection Protection:** Enforced usage of parameterized Prepared Statements.
- **XSS Protection:** Automatic output encoding and input sanitization.
- **Security Headers:** Strict HTTP headers for anti-clickjacking and MIME-sniffing protections.
- **CSP:** Content Security Policy allowing only trusted CDNs.
- **Session Timeout:** Automatic session expiration to prevent hijacking.

---

## 📸 Screenshots

<details>
<summary>Click to view Application Screenshots</summary>

### Home
![Home](screenshots/home.png)

### Products
![Products](screenshots/products.png)

### Product Details
![Product Details](screenshots/product-details.png)

### Login
![Login](screenshots/login.png)

### Register
![Register](screenshots/register.png)

### Forgot Password
![Forgot Password](screenshots/forgot-password.png)

### Wishlist
![Wishlist](screenshots/wishlist.png)

### Checkout
![Checkout](screenshots/checkout.png)

### Order Details
![Order Details](screenshots/order-details.png)

### Order Success
![Order Success](screenshots/order-success.png)

### Admin Dashboard
![Admin Dashboard](screenshots/admin-dashboard.png)

</details>

---

## 🛠️ Tech Stack

| Category | Technology | Purpose |
| :--- | :--- | :--- |
| **Backend** | Java 21, Servlets, JSP | Core application logic, routing, and server-side UI rendering. |
| **Database** | MySQL, JDBC | Relational data persistence and driver connectivity. |
| **Frontend** | HTML5, CSS3, JavaScript, Bootstrap | Responsive client-side interface and interactivity. |
| **Build & Deploy**| Maven, Apache Tomcat | Dependency management, build automation, and web server deployment. |
| **Security** | jBCrypt | Cryptographic hashing for user passwords. |
| **Utilities** | JavaMail, OpenPDF, ZXing | Email delivery, dynamic invoice generation, and QR Code rendering. |

---

## 🏗️ Architecture

HiDrip utilizes a classic **Model-View-Controller (MVC)** architecture with the Data Access Object (DAO) pattern to enforce clean separation of concerns.

```mermaid
flowchart TD
    Client[Web Browser] -->|HTTP Request| View[JSP Pages]
    View -->|Form Submission / API| Controller[Servlet Controllers]
    Controller -->|Business Logic| Business[Business Layer]
    Business -->|Database Operations| DAO[DAO Layer]
    DAO -->|JDBC Queries| DB[(MySQL Database)]
    DB -->|ResultSets| DAO
    DAO -->|Mapped Entities| Business
    Business -->|Processed Data| Controller
    Controller -->|Attributes| View
    View -->|HTML Response| Client
```

---

## 📁 Project Structure

```text
HiDrip/
├── src/
│   ├── main/
│   │   ├── java/com/hidrip/
│   │   │   ├── controller/      # Servlet Controllers (MVC)
│   │   │   ├── dao/             # Data Access Objects & Implementations
│   │   │   ├── model/           # Java Bean Entities
│   │   │   ├── filter/          # Security & Auth Filters
│   │   │   └── util/            # Helpers (DB, Mail, Validation)
│   │   ├── resources/           # Configuration files
│   │   └── webapp/
│   │       ├── assets/          # Static files (CSS, JS, Images)
│   │       ├── WEB-INF/
│   │       │   ├── admin/       # Secured Admin JSP Views
│   │       │   ├── views/       # Public & Customer JSP Views
│   │       │   └── web.xml      # Deployment Descriptor
│   └── test/                    # Unit & Integration Tests
├── screenshots/                 # Repository Imagery
├── pom.xml                      # Maven Dependencies
└── README.md                    # Project Documentation
```

---

## 🗄️ Database Design

The relational database is carefully normalized for e-commerce transactional integrity.

- **`users`**: Securely stores authentication credentials, roles (admin/customer), and profile details.
- **`categories`**: Defines the product taxonomy and hierarchical organization for catalog navigation.
- **`products`**: Contains core catalog entries (name, price, brand, description).
- **`product_sizes`**: Handles SKU-level inventory tracking linked directly to specific products.
- **`wishlist`**: A join table mapping users to their personally saved favorite products.
- **`cart`**: Maintains active, persistent shopping sessions uniquely tied to users.
- **`cart_items`**: Granular item records (including selected sizes and quantities) inside a user's active cart.
- **`orders`**: Immutable historical records of finalized checkouts (status, total amounts, dates).
- **`order_items`**: A permanent snapshot of products and prices accurately captured at the exact time of order placement.

---

## 🔐 Security Features

Security is treated as a first-class citizen in HiDrip. The platform implements robust, production-ready security measures:

- **BCrypt Password Hashing:** Passwords are never stored in plain text. They are salted and securely hashed using jBCrypt with a high work factor.
- **SQL Injection Prevention:** All database queries exclusively utilize JDBC `PreparedStatement` to absolutely neutralize SQL Injection vectors.
- **Session Management:** Sessions are strictly validated on every secure route. Cookies are configured with `HttpOnly` flags to prevent client-side hijacking.
- **Session Fixation Protection:** The system proactively invalidates old sessions and issues new Session IDs upon privilege escalation (e.g., login).
- **XSS Protection:** User-generated content is sanitized and encoded before rendering using custom HTML escaping utilities.
- **Security Headers:** The application injects OWASP-recommended HTTP headers via a global `SecurityHeadersFilter`, including anti-sniffing, anti-framing (Clickjacking), and strict Referrer-Policies.
- **Content Security Policy (CSP):** A robust CSP enforces that only trusted CDNs and internal domains can execute scripts or load fonts, mitigating unauthorized data exfiltration.
- **Authentication Flow:** All sensitive endpoints are guarded by a centralized authentication filter that intercepts unauthorized access and redirects to the secure login gateway.

---

## 🚀 Installation Guide

### Prerequisites
- JDK 21+
- Apache Maven
- MySQL Server 8.0+
- Apache Tomcat 10+

### Step-by-Step

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Harshith9611/HiDrip-Ecommerce.git
   cd HiDrip-Ecommerce
   ```

2. **Initialize the Database:**
   Import the SQL schema into your MySQL instance.
   ```sql
   CREATE DATABASE ecommerce_db;
   USE ecommerce_db;
   SOURCE /path/to/schema.sql;
   ```

3. **Configure Environment:**
   Update the database credentials in `src/main/resources/db.properties`.
   ```properties
   db.url=jdbc:mysql://localhost:3306/ecommerce_db
   db.user=root
   db.password=your_password
   ```

4. **Build the Application:**
   ```bash
   mvn clean package
   ```

5. **Deploy:**
   Copy the generated `target/HiDrip.war` to your Tomcat `webapps/` directory.

6. **Start Server:**
   Start Tomcat and access the application at `http://localhost:8080/HiDrip`.

---

## ⚙️ Configuration

Application configurations are modularized within the `src/main/resources/` directory.

- **`db.properties`**: JDBC connection string, database username, and password.
- **`mail.properties`**: SMTP server settings required for automated emails (e.g., password recovery, invoices).
- **`payment.properties`**: API keys for external payment gateways.

> ⚠️ **Security Note:** Sensitive configuration files are strictly included in `.gitignore` and must never contain production secrets inside GitHub. Production environments inject these credentials via secure environment variables or dedicated vault systems.

---

## 🌐 Live Demo

**Production Status**

✅ Development Completed  
🟡 Deployment in Progress  
🔜 Live Demo will be available after deployment.

---

## 🛣️ Future Roadmap

The platform is under active development. Upcoming features include:

- [ ] **REST APIs:** Exposing standard JSON endpoints to decouple the frontend from the backend.
- [ ] **Docker:** Full containerization of the application and database for simplified deployment.
- [ ] **AI Product Recommendation:** Integrating collaborative filtering models for personalized suggestions.
- [ ] **Product Reviews:** Allowing verified buyers to submit ratings, reviews, and images.
- [ ] **Coupon Engine:** Implementing advanced promotional code and discount logic.
- [ ] **Mobile App:** Developing a cross-platform mobile application companion.
- [ ] **Cloud Deployment:** Fully automated CI/CD pipelines targeting AWS Elastic Beanstalk or Heroku.

---

## 🤝 Contributing

Contributions are what make the open-source community an amazing place to learn, inspire, and create.

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📜 License

Licensed under the MIT License.

---

## 📈 Project Statistics

• MVC Architecture  
• DAO Pattern  
• Java Enterprise  
• JSP & Servlets  
• JDBC  
• MySQL  
• Maven  
• Secure Authentication  
• Shopping Cart  
• Wishlist  
• PDF Invoice  
• Email Notifications  
• Admin Dashboard

---

## 👨‍💻 Author

**Harshith Yadav**  
*Java Full Stack Developer*

- **GitHub:** [https://github.com/Harshith9611](https://github.com/Harshith9611)
- **LinkedIn:** [https://www.linkedin.com/in/harshith-yadav-dev](https://www.linkedin.com/in/harshith-yadav-dev)
- **Portfolio:** Coming Soon
- **Email:** harshithyadav662@gmail.com

<div align="center">
  <br />
  <sub>Built with ❤️ for fashion & code.</sub>
</div>
