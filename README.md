# VELORA — Restaurant Website & Management System

VELORA is a full-stack restaurant website and management system built with Java 21, Spring Boot, MySQL, HTML, CSS and JavaScript.

The platform combines a customer-facing restaurant website with an administrative dashboard. Customers can explore the menu, request table reservations and submit enquiries, while administrators can manage menu items, reservations, restaurant tables and customer enquiries through a centralized dashboard.

## Live Demo

- **Website:** https://velora-fine-dine.parmarharshid23.workers.dev/
- **Backend:** https://velora-backend-5ct1.onrender.com
- **GitHub Repository:** https://github.com/harshidkumar07/velora-restaurant-management-system

## Screenshots

### Customer Website

**Home**

![Home](screenshots/home.jpg)

**Menu and Reservations**

| Menu | Reservations |
|---|---|
| ![Menu](screenshots/menu.jpg) | ![Reservations](screenshots/reservation.jpg) |

**Contact**

![Contact](screenshots/contact.jpg)

### Admin Dashboard

![Admin Dashboard](screenshots/admin.jpg)

## Features

### Customer Side

- Browse menu categories and menu items.
- View item descriptions, prices and images.
- Submit table reservation requests.
- Receive a unique booking reference after submitting a reservation.
- Submit contact enquiries.
- Responsive layouts for desktop and mobile devices.

### Admin Dashboard

- Admin authentication and session management.
- Centralized dashboard for restaurant operations.
- Create, update and delete menu categories.
- Add, edit and manage menu items.
- Manage menu item availability.
- View reservations and update their status.
- View customer booking references.
- Assign tables to reservations.
- Add, update and manage restaurant tables.
- View and manage customer enquiries.

### Backend & Security

- REST APIs built with Spring Boot.
- MySQL integration using Spring Data JPA and Hibernate.
- Spring Security for admin authentication.
- CSRF protection for state-changing requests.
- Login lockout after five consecutive failed attempts.
- Honeypot and in-memory rate limiting for public forms.
- Server-side validation for reservation requests.
- Table capacity and overlapping booking validation.
- Safe DOM-based rendering of menu content.

## Tech Stack

| Technology | Usage |
|---|---|
| Java 21 | Backend development |
| Spring Boot | REST APIs and application logic |
| Spring Security | Authentication and security |
| Spring Data JPA | Database operations |
| Hibernate | Object-relational mapping |
| MySQL | Database |
| HTML5 | Page structure |
| CSS3 | Styling and responsive layouts |
| JavaScript | Frontend functionality |
| Maven | Build and dependency management |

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
├── menu-data.sql
├── menu-data-production.sql
├── .gitignore
└── README.md
```

## How It Works

The frontend communicates with the Spring Boot backend through REST APIs.

The backend handles:

- Request processing and validation.
- Admin authentication and session management.
- Menu and reservation management.
- Table assignment and availability checks.
- Customer enquiries.
- Database operations.

MySQL stores the application data, while Spring Data JPA and Hibernate handle database interactions.

## Reservation Logic

Reservations follow predefined restaurant operating hours.

| Session | Time |
|---|---|
| Lunch | 11 AM – 1 PM |
| Dinner | 7 PM – 9 PM |

The reservation system includes the following rules:

- Reservations cannot be created for past dates or past times.
- Reservation start times must be within the lunch or dinner window.
- Bookings must fall within the defined dining hours.
- Each reservation occupies a table for two hours.
- The selected table must be active and have sufficient capacity.
- A table cannot be assigned to another overlapping, non-cancelled reservation.
- Cancelled reservations do not block table availability.
- Each submitted reservation receives a unique booking reference.

These validations are handled on the backend rather than relying exclusively on frontend checks.

## Running Locally

### Requirements

- Java 21
- MySQL
- Visual Studio Code
- Live Server extension

### 1. Clone the Repository

```bash
git clone https://github.com/harshidkumar07/velora-restaurant-management-system.git
cd velora-restaurant-management-system
```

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
echo
```

Set the initial admin credentials:

```bash
export APP_ADMIN_USERNAME="your-admin-username"
export APP_ADMIN_PASSWORD="a-password-of-at-least-12-characters"
```

Do not commit real database or admin credentials.

### 4. Import the Menu Data

Create the schema and start the backend once so JPA creates the tables, or create/import the database from the SQL dump.

To load the included menu seed data:

```bash
mysql -u root -p velora_db < ../menu-data.sql
```

Use `menu-data-production.sql` instead when preparing a production MySQL import. Review and adjust credentials and SQL settings for the target database before importing.

### 5. Run the Backend

```bash
./mvnw spring-boot:run
```

The Spring Boot application runs on port `8080`.

### 6. Run the Frontend

Open the project in Visual Studio Code and use Live Server to launch:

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
- Generated build directories and sensitive configuration files are excluded from version control.

For production deployment, database credentials, API URLs, CORS settings and session-cookie configuration must match the hosting environment.

## Deployment

VELORA uses separate hosting services for its frontend and backend.

| Component | Platform |
|---|---|
| Frontend | Cloudflare Workers |
| Backend | Render |
| Database | TiDB Cloud |
| Source Code | GitHub |

Frontend updates are uploaded to Cloudflare manually. Backend updates are deployed through the connected GitHub repository.

Production configuration includes:

- Setting `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `APP_ADMIN_USERNAME`, `APP_ADMIN_PASSWORD` and `PORT` in the backend hosting environment.
- Configuring `frontend/js/config.js` with the deployed backend `/api` URL.
- Keeping the backend origin in the CORS allowlist.
- Configuring session cookies securely with `SameSite=None` for cross-origin admin sessions.
- Importing `menu-data-production.sql` only after reviewing its database and SQL-mode settings.
- Using HTTPS for both frontend and backend.

## Project Status

**Development:** Core functionality implemented.

**Deployment:** Live.

The customer website, admin dashboard, backend APIs, database integration and core reservation management functionality have been implemented and deployed.

Further improvements may be introduced in future updates.

## Author

**Harshid Kumar**

[GitHub Profile](https://github.com/harshidkumar07)

## Copyright

Copyright (c) 2026 Harshid Kumar. All rights reserved.

No license is granted to copy, modify, distribute or reuse this project's source code without prior written permission from the author.
