# Notes App

A full-stack notes application built with Java, JavaScript, Tailwind CSS, and SQLite. I built this project to learn more about backend development, HTTP requests, authentication, and database integration without relying on a web framework.

## Features

* User registration and authentication
* Password hashing
* Create, view, edit, and delete notes
* Persistent note storage with SQLite
* Web-based user interface
* Java HTTP backend

## Technologies

* **Java** — backend and application logic
* **Java HttpServer** — HTTP server and request handling
* **SQLite** — persistent data storage
* **JDBC** — database communication
* **JavaScript** — frontend functionality
* **HTML / Tailwind CSS** — user interface

## How It Works

The backend is built using Java's built-in HTTP server. HTTP requests are handled by Java endpoints that process requests, authenticate users, and interact with the SQLite database through JDBC.

The frontend communicates with the backend to provide the interface for authentication and note management.

## Running the Project

1. Clone the repository.
2. Make sure Java is installed.
3. Keep the required dependency JARs in the `lib` directory.
4. Compile the Java source files with the dependencies included in the classpath.
5. Run the server.
6. Launch fronted.

The application creates and uses a local SQLite database for persistent storage.

## Future Improvements

* Migrate dependency management to Maven or Gradle
* Improve error handling and validation
* Add additional note organization features
* Continue improving the user interface
