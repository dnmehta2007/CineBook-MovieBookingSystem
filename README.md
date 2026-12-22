# CineBook – Movie Ticket Booking System

CineBook is a movie ticket booking application developed using Java, HTML, CSS, JavaScript and MySQL. It provides both a console-based interface and a web-based interface for browsing movies and managing bookings through a Java backend connected to a MySQL database.

## Technologies Used

- **Frontend:** HTML, CSS, JavaScript
- **Backend:** Java
- **Database:** MySQL
- **Database Connectivity:** JDBC
- **API:** Java HTTP Server (`jdk.httpserver`)
- **Database Driver:** MySQL Connector/J

## Features

- Console-based movie ticket booking system.
- Web-based user interface.
- Movie browsing.
- Movie ticket booking.
- Backend API for handling movie-related operations.
- MySQL database integration.
- Database operations using JDBC.

## Project Structure


CineBook/
│
├── frontend/
│   ├── index.html
│   ├── script.js
│   └── style.css
│
├── lib/
│   └── mysql-connector-j-26.10.0.jar
│
├── Booking.java
├── BookingAPI.java
├── BookingDAO.java
├── BookingManager.java
├── Customer.java
├── CustomerDAO.java
├── DBConnection.java
├── Main.java
├── Movie.java
├── MovieDAO.java
├── Payment.java
├── PaymentDAO.java
├── TestConnection.java
├── TestMovies.java
└── .gitignore
```

## Prerequisites

- Java Development Kit (JDK).
- MySQL Server.
- MySQL Connector/J.
- A web browser (for the web-based application).

## Database Setup

1. Start your MySQL Server.
2. Create a database named `MovieSystem`.
3. Create the required tables in the database.
4. Configure your local MySQL username and password in `DBConnection.java`.

## How to Run

The following instructions are for Windows.

### Option 1: Console-Based Application

Open the terminal in the project directory and execute:

java -cp "lib/*;." Main


This opens the console menu, where users can view movies, book tickets and exit the application.

### Option 2: Web-Based Application

**Step 1: Compile the Backend**


javac --add-modules jdk.httpserver -cp ".;lib\\mysql-connector-j-26.10.0.jar" BookingAPI.java


**Step 2: Start the Backend**


java --add-modules jdk.httpserver -cp ".;lib\\mysql-connector-j-26.10.0.jar" BookingAPI


**Step 3: Access CineBook**

Once the backend starts successfully, open your browser and visit:

- **CineBook Website:** http://localhost:8080
- **Movies API:** http://localhost:8080/api/movies

**Note:** The backend must remain running in the terminal while using the website. These URLs are accessible locally on the computer running the application.

## Important Notes

- Make sure Java JDK and MySQL Server are installed.
- Create and configure the `MovieSystem` database before running the application.
- Configure your own local MySQL username and password in `DBConnection.java`.
- Keep the MySQL Connector/J `.jar` file inside the `lib` folder.
- The console-based and web-based applications have separate entry points.

## Future Improvements

- Improved user interface and user experience.
- Enhanced booking and cancellation functionality.
- Additional movie management features.
- Online deployment.

## Author

Developed by Dhara Mehta as an academic project.