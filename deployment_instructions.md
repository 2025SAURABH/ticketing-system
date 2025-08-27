# Deployment Instructions for Ticketing System

This document outlines the steps to deploy the full-stack Ticketing System.

## Prerequisites

*   Java Development Kit (JDK) 8 or higher
*   Maven
*   PostgreSQL database
*   Node.js and npm (or yarn)
*   Git

## Backend Deployment (Spring Boot)

1.  **Clone the repository:**
    ```bash
    git clone [repository_url]
    cd ticketing-system
    ```

2.  **Configure PostgreSQL:**
    *   Ensure PostgreSQL is running.
    *   Create a database named `ticketing_system`.
    *   Update the database connection details in `src/main/resources/application.properties`:
        ```properties
        spring.datasource.url=jdbc:postgresql://localhost:5432/ticketing_system
        spring.datasource.username=postgres
        spring.datasource.password=password
        ```
        (Replace `postgres` and `password` with your PostgreSQL credentials if different.)

3.  **Build the backend:**
    ```bash
    cd src/main/java/org/example
    mvn clean install
    ```

4.  **Run the backend:**
    ```bash
    java -jar target/Ticketing_System-1.0-SNAPSHOT.jar
    ```
    The backend will start on `http://localhost:8080`.

## Frontend Deployment (Next.js)

1.  **Navigate to the frontend directory:**
    ```bash
    cd frontend
    ```

2.  **Install dependencies:**
    ```bash
    npm install
    # or
    yarn install
    ```

3.  **Build the frontend:**
    ```bash
    npm run build
    # or
    yarn build
    ```

4.  **Start the frontend:**
    ```bash
    npm start
    # or
    yarn start
    ```
    The frontend will start on `http://localhost:3000`.

## Accessing the Application

Once both the backend and frontend are running, you can access the application in your web browser at `http://localhost:3000`.

## Initial Setup (Optional)

You may need to register an admin user initially to access the admin panel functionalities.

1.  Navigate to `http://localhost:3000/register`.
2.  Register a new user and select the "ADMIN" role.
3.  Log in with the newly created admin credentials.