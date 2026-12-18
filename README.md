# Train Ticketing System

A Spring Boot web application I built for my application to a Siemens internship. It supports train route searches and ticket bookings. The application uses **server-side rendering with Thymeleaf**: Spring MVC controllers build a model and return HTML templates from `src/main/resources/templates`. PostgreSQL stores stations, trains, routes, users, and bookings; Spring Security handles sign-in and admin access.

## Features

- Register and sign in with BCrypt-hashed passwords.
- Search direct routes and, when none are found, routes with one train change and a connection of more than 15 minutes.
- Book tickets as a signed-in user or guest. Seat availability is checked for each booked segment.
- Send booking confirmation and train-delay emails through the configured SMTP server.
- Manage stations, trains, routes, stops, bookings, and train delays from the admin pages.

## Requirements

- Java 21
- PostgreSQL
- The included Gradle wrapper (no separate Gradle installation needed)
- Mailtrap SMTP credentials if you want to test email delivery

## Local setup

1. Create an empty PostgreSQL database named `trainticketingdb` (or use another name and update `DB_URL`). The app uses `spring.jpa.hibernate.ddl-auto=update` to create or update its schema on startup.
2. Edit the root `.env` file with your local PostgreSQL credentials and, optionally, Mailtrap sandbox credentials. Use `.env.example` as the list of required keys. `.env` is ignored by Git. Spring Boot imports it as a properties file from the **project root**, so run the app with that directory as the working directory. You can also supply these keys as operating-system environment variables; those take precedence.
3. Start the app from the project root:

   ```powershell
   .\gradlew.bat bootRun
   ```

   On macOS or Linux, use `./gradlew bootRun` instead. Open <http://localhost:8080>.

The mail host is currently `sandbox.smtp.mailtrap.io` on port `2525` in `application.properties`. Booking succeeds even if sending a confirmation email fails; email delivery requires valid SMTP credentials.

## First admin account and sample data

Registration creates a `REGISTERED` account. To grant admin access, change that account's `user_type` in PostgreSQL to `2` (`ADMIN`). For example, after registering:

```sql
UPDATE users SET user_type = 2 WHERE email = 'you@example.com';
```

The optional `startscripts.txt` contains sample station and train inserts plus a demo admin account. Run it only after the app has created the tables. The demo admin credentials are known (`admin@trainapp.com` / `admin`), so change the password before using it outside local development.

## How it works

`/` shows the station search form. `/search` renders matching routes. Selecting one opens `/checkout`, and `/book` records the booking before rendering the success page. `/register` and `/login` manage accounts. `/admin/dashboard` and `/admin/bookings` require the `ADMIN` authority.

The Java code is organized into `controller`, `service`, `repository`, `domain`, and `dto` packages. HTML pages are rendered on the server with Thymeleaf; this is not a separate JavaScript front end or a JSON API.

## Checks

Run the existing test suite with:

```powershell
.\gradlew.bat test
```

The current test is a Spring application-context test, so it needs a reachable PostgreSQL database and valid database settings in `.env` or the environment.

## Current limitations

- The search currently returns direct routes first and only searches routes with a change when no direct route exists.
- A booking with multiple train segments is saved one segment at a time; the whole checkout is not wrapped in one transaction.
- Automatic schema updates are intended for local development. Use database migrations for a deployed environment.
