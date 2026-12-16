# VELORA

### Restaurant Website & Management System

VELORA is a full-stack restaurant management project built using Java, Spring Boot, MySQL, HTML, CSS and JavaScript.

The application includes a customer-facing restaurant website and an admin dashboard. Customers can browse menu items, submit reservations and send enquiries. Administrators can manage menu items, reservations, restaurant tables and customer enquiries.

## Screenshots

### Customer Website

**Home**

![Home](screenshots/home.jpg)

**Menu and Reservations**

| Menu                          | Reservations                                 |
| ----------------------------- | -------------------------------------------- |
| ![Menu](screenshots/menu.jpg) | ![Reservations](screenshots/reservation.jpg) |

**Contact**

![Contact](screenshots/contact.jpg)

### Admin Dashboard

![Admin Dashboard](screenshots/admin.jpg)

## Features

### Customer Side

- View menu categories and menu items.
- View item descriptions, prices and images.
- Submit table reservation requests.
- Submit contact enquiries.
- Responsive layouts for mobile and desktop.

### Admin Side

- Admin login and session management.
- Dashboard for managing restaurant operations.
- Create, update and delete menu categories.
- Add, edit and manage menu items.
- Change menu item availability.
- View reservations and update their status.
- Assign tables to reservations.
- Add, update and manage restaurant tables.
- View and manage customer enquiries.

### Backend & Security

- REST API endpoints using Spring Boot.
- MySQL database integration using Spring Data JPA and Hibernate.
- Spring Security for admin authentication.
- CSRF protection for state-changing requests.
- Login lockout after five consecutive failed attempts.
- Honeypot and in-memory rate limiting for public forms.
- Server-side validation for reservation requests.
- Validation for table capacity and overlapping bookings.
- Safe DOM-based rendering of menu content.

## Tech Stack

| Technology      | Usage                           |
| --------------- | ------------------------------- |
| Java 21         | Backend development             |
| Spring Boot     | REST APIs and application logic |
| Spring Security | Authentication and security     |
| Spring Data JPA | Database operations             |
| Hibernate       | ORM                             |
| MySQL           | Database                        |
| HTML5           | Page structure                  |
| CSS3            | Styling and responsive layouts  |
| JavaScript      | Frontend functionality          |
| Maven           | Build and dependency management |

## Project Structure

```text
VELORA/
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/velora/backend/
│   │       │       ├── config/
│   │       │       ├── controller/
│   │       │       ├── dto/
│   │       │       ├── entity/
│   │       │       ├── enums/
│   │       │       ├── exception/
│   │       │       ├── repository/
│   │       │       └── service/
│   │       └── resources/
│   ├── .mvn/
│   ├── mvnw
│   └── pom.xml
│
├── frontend/
│   ├── admin/
│   ├── css/
│   ├── images/
│   ├── js/
│   ├── index.html
│   ├── menu.html
│   ├── reservations.html
│   └── contact.html
│
├── screenshots/
│   ├── home.jpg
│   ├── menu.jpg
│   ├── reservation.jpg
│   ├── contact.jpg
│   └── admin.jpg
│
├── .gitignore
└── README.md
```

## How It Works

The frontend communicates with the Spring Boot backend through REST APIs.

The backend handles:

- Request processing and validation.
- Admin authentication and session handling.
- Menu and reservation management.
- Table assignment and availability checks.
- Database operations.

MySQL stores the application data. Spring Data JPA and Hibernate are used to interact with the database.

## Reservation Logic

Reservations follow predefined restaurant operating hours.

| Session | Time         |
| ------- | ------------ |
| Lunch   | 11 AM – 3 PM |
| Dinner  | 7 PM – 11 PM |

The reservation system includes the following rules:

- Reservations cannot be created for past dates.
- Bookings must fall within the defined dining hours.
- Each reservation occupies a table for two hours.
- The selected table must be active and have sufficient capacity.
- A table cannot be assigned to another overlapping, non-cancelled reservation.
- Cancelled reservations do not block table availability.

These checks are performed on the backend rather than relying only on frontend validation.

## Running Locally

### Requirements

- Java 21
- MySQL
- Visual Studio Code
- Live Server extension

### 1. Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd velora-restaurant-management-system
```

Replace the URL with the actual GitHub repository URL.

### 2. Create the Database

Run the following query in MySQL:

```sql
CREATE DATABASE velora_db;
```

### 3. Configure Database Variables

Navigate to the backend directory:

```bash
cd backend
```

Set the database environment variables:

```bash
export DB_URL="jdbc:mysql://localhost:3306/velora_db"
export DB_USERNAME="root"

read -s "DB_PASSWORD?Enter MySQL password: "
export DB_PASSWORD
```

Enter your MySQL password when prompted.

### 4. Run the Backend

```bash
./mvnw spring-boot:run
```

The Spring Boot application runs on port `8080`.

### 5. Run the Frontend

Open the project in Visual Studio Code.

Use Live Server to launch:

```text
frontend/index.html
```

The frontend is typically available at:

```text
http://127.0.0.1:5500/frontend/
```

## Configuration

- Database credentials are read from environment variables.
- The frontend API base URL is configured separately.
- Environment files containing credentials are excluded from Git.
- Session cookie files and generated build directories are also excluded.

For production deployment, database credentials, API URLs, CORS settings and session-cookie configuration must be updated for the hosting environment.

## Project Status

**Development: Completed**

**Deployment: Pending**

The customer website, admin dashboard, backend APIs, database integration and core reservation management functionality have been implemented.

Production deployment is not yet configured.

---

**Built with Java, Spring Boot, MySQL and JavaScript.**
