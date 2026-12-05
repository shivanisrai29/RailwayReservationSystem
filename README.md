# Railway Reservation System

## About the Project
The Railway Reservation System is a Java-based application developed using Java Swing and MySQL. It allows users to register, log in, search trains, book tickets, generate PNR numbers, view booking history and cancel tickets.

## Technologies Used
- Java
- Java Swing
- MySQL
- JDBC
- MySQL Connector/J
- Visual Studio Code

## Features
- User Registration and Login
- Train Search
- Ticket Booking
- Automatic PNR Generation
- Passenger Details Management
- Booking History
- Ticket Cancellation
- Database Integration

## Database Setup

1. Install MySQL Server and MySQL Workbench.
2. Open MySQL Workbench.
3. Run the SQL files in the following order:

   - `sql/create_database.sql`
   - `sql/create_tables.sql`
   - `sql/insert_sample_data.sql`

## Database Configuration

The application uses environment variables for database credentials.

Set these environment variables on your computer:

- `RAILWAY_DB_USER`
- `RAILWAY_DB_PASSWORD`

Do not share or upload your database password.

## Running the Project

1. Install the Java JDK.
2. Add MySQL Connector/J to the project.
3. Configure the database credentials.
4. Open the project in Visual Studio Code.
5. Run `Main.java`.

## Project Structure

```text
RailwayReservationSystem/
│
├── src/
├── sql/
│   ├── create_database.sql
│   ├── create_tables.sql
│   └── insert_sample_data.sql
│
├── README.md
└── .gitignore
```

## Team Project
Developed as a college mini-project by a team of four members.