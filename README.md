# 📚 ShelfWise – Library Management System

ShelfWise is a Spring Boot-based Library Management System designed to manage books, students, and issue/return workflows efficiently. The application follows a layered architecture (Controller–Service–Repository) and uses Thymeleaf for server-side rendering with integrated frontend assets.

ShelfWise helps streamline library operations by providing structured modules for book management, student management, and transaction tracking.

Tech Stack:
- Java
- Spring Boot
- Spring MVC
- Spring Data JPA (Hibernate)
- Thymeleaf
- Maven
- HTML / CSS / JavaScript
- H2 / MySQL (based on configuration)

Key Features:
- Add, Edit, Delete, and View Books
- Manage Student Records
- Issue and Return Books
- Structured MVC Architecture
- Database persistence using JPA
- Clean and maintainable layered codebase

Project Structure:

src/main/java/com/selfwise
- controller (Handles HTTP requests)
- service (Business logic layer)
- repository (JPA repositories)
- model (Entity classes)
- SelfwiseApplication.java

src/main/resources
- templates (Thymeleaf templates)
- static (CSS and JS files)
- application.properties

Architecture Flow:
Controller → Service → Repository → Database

This layered approach ensures separation of concerns, better maintainability, and scalability.

How to Run:

1. Clone the repository:
git clone https://github.com/tanisha-0203/ShelfWise.git

2. Navigate into the project:
cd ShelfWise

3. Run using Maven:
mvn spring-boot:run

OR run SelfwiseApplication.java directly from your IDE (IntelliJ / Eclipse).

4. Open browser and access:
http://localhost:8080

Modules Overview:

Book Module:
- Create new books
- Update book details
- Delete books
- View book listings

Student Module:
- Register new students
- Update student details
- View student list

Issue Module:
- Issue books to students
- Return books
- Maintain issue history

Future Improvements:
- Add Spring Security authentication
- Implement role-based access control
- Convert to REST API-based architecture
- Deploy to cloud platforms (AWS / Render)

Author:
Tanisha Manchanda
GitHub: https://github.com/tanisha-0203
