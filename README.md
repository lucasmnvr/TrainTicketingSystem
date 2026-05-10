# Train Ticketing System

A full-stack web application designed for managing train ticket reservations. Built with Spring Boot and PostgreSQL, this project implements a clean MVC architecture and handles the entire passenger journey. From smart route searching (including layovers) to overbooking prevention and automated email notifications.

## Setup and Installation

**1. Database Setup**
Ensure you have PostgreSQL installed. Create a new, empty database named `trainticketingdb`. Hibernate will automatically generate the database schema upon the first run.

**2. Environment Variables**
Configure the following variables in your IDE (e.g., Run/Debug Configurations -> Edit Configurations -> Environment variables) to securely connect to the database and mail server:
* `DB_URL` = `jdbc:postgresql://localhost:5432/trainticketingdb`
* `DB_USERNAME` = `[your_postgres_username]`
* `DB_PASSWORD` = `[your_postgres_password]`
* `MAIL_USERNAME` = `[your_mailtrap_username]`
* `MAIL_PASSWORD` = `[your_mailtrap_password]`

**3. Running the Application**
Run the `AppApplication.java` main class. The app will be available at `http://localhost:8080`.

**4. Admin Account**
When first running, create a normal account using `Register`. For marking this account as ADMIN, open the database, go to `users` table and modify manually the value of `user_type` in `2` for your account.
Also, you can use the insert queries in resources/startscript.sql to insert some initial data, it has an admin account with password admin.

---

## Supported Functionalities:

Below are detailed examples of how the system processes data for all core functionalities.

### 1. User Registration and Authentication
* **Functionality:** Allows users to create an account and log in securely.
* **Input (Register):** `Name: "John Doe"`, `Email: "john@gmail.com"`, `Password: "securepass"`
* **Output:** A new user record is saved in the database with role `REGISTERED` and a BCrypt-hashed password. The user is redirected to the login page with a success message.
* **Input (Login):** `Email: "john@email.com"`, `Password: "securepass"`
* **Output:** Spring Security validates the hash, creates a `JSESSIONID` cookie, and redirects the user to the homepage.

### 2. Smart Route Searching
* **Functionality:** Finds valid travel paths between two stations, supporting both direct trains and 1-stop layovers.
* **Input:** `Departure Station: "Cluj-Napoca"`, `Arrival Station: "Constanta"`
* **Output:** A UI list of available options.
    * *Example Direct Output:* Train IR123 (Cluj-Napoca -> Constanta).
    * *Example Layover Output:* Segment 1: Train R400 (Cluj-Napoca -> Bucuresti Nord) + Segment 2: Train IR900 (Bucuresti Nord -> Constanta).

### 3. Ticket Booking & Overbooking Prevention
* **Functionality:** Processes ticket bookings, verifies seat availability against train capacity, and emails a confirmation.
* **Input:** `Selected Route: Train IR123`, `Number of Tickets: 3`, `Guest Email (if not logged in): "guest@gmail.com"`.
* **Output (Success):** The system deducts 3 seats from the available capacity for that specific segment. A `GUEST` user is automatically created in the database (if applicable). An email stating *"You have successfully booked 3 tickets..."* is sent via SMTP. UI shows a green success page.
* **Output (Failure - Overbooking):** If the train capacity is 100 and 99 seats are booked, an input of 2 tickets will throw an exception. The database transaction is rolled back, and the UI redirects to the search page displaying: *"A problem has occurred: Not enough seats available."*

### 4. Admin Functionalities
* **Functionality:** Admins can define the physical trains and logical travel routes.
* **Input (Add Train):** `Type: "IR-1932"`, `Capacity: 120`
* **Output:** A new train entity is persisted in the database.
* **Input (Add Route Stop):** `Route: "Transylvania Line"`, `Train: "IR-1932"`, `Station: "Brașov"`, `Arrival: "2026-05-15T14:30"`, `Departure: "2026-05-15T14:45"`, `Stop Order: 2`
* **Output:** The stop is linked to the route. The Search Algorithm immediately includes this data for passenger queries.

### 5. Delay Registration
* **Functionality:** Admins can flag a train as delayed, automatically alerting all booked passengers.
* **Input:** `Train: "IR-1932"`, `Delay Minutes: 45`, `Reason: "Severe weather"`
* **Output:** The system queries the `bookings` table for all users associated with Train IR-1932. It iterates through the list and dispatches an alert email to each user. (Note: Exceptions like Mailtrap API rate limits are caught silently to ensure the Admin UI remains responsive).

---

## Architectural Details
* **Layered Architecture:** Strict separation between `Controllers` (HTTP routing), `Services` (business logic), and `Repositories` (database queries).
* **Fault Tolerance:** Third-party failures (e.g., SMTP rate-limiting) are handled inside `try-catch` blocks, ensuring database transactions and user experience are not disrupted.