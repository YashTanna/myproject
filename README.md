🏖️ Leave Management System

A full-stack Leave Management System designed to streamline employee leave requests, approvals, tracking, and reporting.
This system helps organizations manage leave workflows efficiently with role-based access and real-time updates.

🚀 Features
👨‍💼 Employee

Apply for leave (Casual, Sick, Paid, etc.)

View leave status (Pending / Approved / Rejected / Cancelled)

Cancel leave requests

View monthly leave summary

🧑‍💼 Manager / Admin

Approve or reject leave requests

View employee-wise leave reports

Monthly leave reporting

Leave balance management

⚙️ System

Role-based authentication & authorization

Secure REST APIs

Centralized error handling

Clean and scalable architecture

🛠️ Tech Stack
Backend

Java

Spring Boot

Spring Security

JPA / Hibernate

MySQL / H2 (for testing)

JWT Authentication

Frontend

React / React Native

Axios

Context API

React Navigation

🏗️ Project Structure
Leave-Management-System
│
├── backend
│   ├── controller
│   ├── service
│   ├── repository
│   ├── dto
│   ├── entity
│   └── security
│
├── frontend
│   ├── components
│   ├── screens
│   ├── context
│   ├── services
│   └── utils
│
└── README.md

🔐 Authentication Flow

User logs in with credentials

Backend generates JWT token

Token stored securely on frontend

Axios interceptor attaches token to every request

Unauthorized requests redirect to login

🧪 Testing

Backend tested using JUnit

In-memory H2 Database for test environment

API validation & error response handling

⚙️ Environment Setup
Backend Configuration (application.yml or application.properties)
spring.datasource.url=jdbc:mysql://localhost:3306/leave_management
spring.datasource.username=root
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
jwt.secret=your_secret_key

Frontend Setup
npm install
npm start


For React Native:

npx react-native run-android

📦 Build for Production
Backend
mvn clean package

Frontend
npm run build

📊 Future Enhancements

Leave balance auto-reset yearly

Email notifications

Dashboard with charts

Public holidays integration

Export reports to PDF/Excel

🤝 Contributing

Contributions are welcome!
Feel free to fork the repository and submit a pull request.

📄 License

This project is licensed under the MIT License.

🙌 Author

Your Name
GitHub: [[your-github-profile-link]](https://github.com/YashTanna-APL)
