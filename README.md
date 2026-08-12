# Bus Reservation System

A Java-based desktop Bus Reservation System built using Java Swing,
JDBC and MySQL.

## Features

- User login
- Role-based authentication
- Admin dashboard
- Passenger booking
- Bus management/viewing
- Booking management/viewing
- MySQL database integration
- Ticket generation

## Technologies

- Java
- Java Swing
- JDBC
- MySQL
- MySQL Connector/J
- iText PDF

## User Roles

### Admin
- Login
- View users
- View buses
- View bookings

### Passenger
- Login
- Search/select bus
- Enter journey details
- Select seat
- Book ticket

## Database

Database name:

bus_reservation

Tables:

- users
- buses
- bookings

## Requirements

- JDK 24 or compatible JDK
- MySQL Server
- MySQL Connector/J
- iText PDF library

## Configuration

Set the following environment variables:

DB_USER
DB_PASSWORD
DB_URL

Example:

DB_USER=root
DB_PASSWORD=your_password
DB_URL=jdbc:mysql://localhost:3306/bus_reservation

## Run

Compile:

javac -cp ".;lib/mysql-connector-j-9.4.0.jar;lib/itextpdf-5.5.13.3.jar" *.java

Run:

java -cp ".;lib/mysql-connector-j-9.4.0.jar;lib/itextpdf-5.5.13.3.jar" BusReservationSystem

## Project Structure

BusReservationProject/
├── src/
├── lib/
├── database/
├── .gitignore
├── README.md
└── build.xml
