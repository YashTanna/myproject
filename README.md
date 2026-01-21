# 🏖️ Leave Management System

![Build Status](https://img.shields.io/badge/Build-Passing-brightgreen)
![License](https://img.shields.io/badge/License-MIT-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.0-green)
![React Native](https://img.shields.io/badge/React_Native-0.72-blue)

A full-stack **Leave Management System** designed to streamline employee leave requests, approvals, tracking, and reporting.  
The system enables efficient leave workflows with secure role-based access and real-time updates.

---

## 🚀 Features

### 👨‍💼 Employee
- Apply for leave (Casual, Sick, Paid, etc.)
- Track leave status (Pending / Approved / Rejected / Cancelled)
- Cancel pending leave requests
- View monthly summaries and leave history

### 🧑‍💼 Manager / Admin
- Approve or reject leave requests
- View employee-wise and monthly leave reports
- Manage and update employee leave balances

### ⚙️ System Highlights
- Role-based authentication and authorization (RBAC)
- Secure JWT-based authentication
- Clean and scalable architecture
- Centralized exception handling
- RESTful API design

---

## 🛠️ Tech Stack

| Layer | Technology |
|------|------------|
| **Backend** | Java, Spring Boot, Spring Security, JPA/Hibernate |
| **Database** | MySQL (Production), H2 (Testing) |
| **Authentication** | JWT (JSON Web Tokens) |
| **Frontend** | React Native, Context API, Axios, React Navigation |

---

## 🏗️ Project Structure

Leave-Management-System
│
├── backend
│   └── src/main/java/com/app
│       ├── controller      # REST Controllers
│       ├── service         # Business Logic
│       ├── repository      # Data Access Layer
│       ├── dto             # Data Transfer Objects
│       ├── entity          # JPA Entities
│       └── security        # JWT & Security Configuration
│
├── frontend
│   └── src
│       ├── components      # Reusable UI Components
│       ├── screens         # App Screens
│       ├── context         # Context API State Management
│       ├── services        # API Calls (Axios)
│       └── utils           # Utility Functions
│
└── README.md

🔐 Authentication Flow


User logs in with valid credentials.


Backend validates credentials and generates a JWT token.


Token is securely stored on the frontend (AsyncStorage / SecureStore).


Axios interceptor attaches the token to every request.


Unauthorized requests (401) redirect the user to the login screen.



⚙️ Environment Setup
Backend Configuration
Update application.yml or application.properties:
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/leave_management
spring.datasource.username=root
spring.datasource.password=your_password

# Hibernate
spring.jpa.hibernate.ddl-auto=update

# JWT
jwt.secret=your_secure_secret_key_here

Frontend Setup
cd frontend
npm install


📦 Build & Run
Backend
mvn clean package
mvn spring-boot:run

Frontend (React Native)
npm start
npx react-native run-android


🧪 Testing


Unit Testing: JUnit 5


Test Database: H2 (In-memory)


Validation: API validation and error response handling



📊 Future Enhancements


 Email notifications for leave approval/rejection


 Dashboard with graphical leave analytics


 Public holiday calendar integration


 Export reports as PDF / Excel

📄 License
This project is licensed under the MIT License.

## 🙌 Author

**Yash Tanna**  
GitHub: [@YashTanna-APL](https://github.com/YashTanna-APL)
