# Online Exam Portal

Online Exam Portal is a full-stack exam management system built with Spring Boot, Angular, and MySQL.

## Tech Stack

- Backend: Spring Boot 3.4.4, Java 17, Spring Data JPA, Spring Security
- Frontend: Angular 19 (standalone components)
- Database: MySQL

## Implemented Features

- User registration and login (ADMIN/STUDENT)
- Admin exam management (create, update, list)
- Question management per exam
- Student exam attempt flow
- Timer with auto-submit on timeout
- Result evaluation and result views

## Project Structure

- `Backend` - Spring Boot API
- `Front End` - Angular application
- `screenshots` - UI screenshots

## Setup and Run (Local)

### 1) Clone

```bash
git clone https://github.com/jaikumar760/online-Examination-system-.git
cd online-Examination-system-
```

### 2) Backend

```bash
cd Backend
```

Update `src/main/resources/application.properties` with your DB settings:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/online_exam
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
server.port=8081
```

Run backend:

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

### 3) Frontend

```bash
cd "Front End"
npm install
ng serve
```

Frontend runs on `http://localhost:4200` and uses backend on `http://localhost:8081`.

## Future Enhancements

- OTP-based authentication
- PDF generation for results/certificates
- Real-time monitoring for online exams
- Analytics dashboard for admin users
