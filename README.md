# ThoughtSphere (Java + JDBC + MySQL)

A social-media style backend built with core Java, JDBC and MySQL. Users can create posts, like posts and comment on posts. The data is stored in a MySQL database and accessed through JDBC.

## Tech Stack
- Java (JDK 17 or above)
- JDBC with MySQL Connector/J (included in `lib/`)
- MySQL 8 and MySQL Workbench

## Project Structure
```text
src/DBConnection.java        JDBC driver loading and connection
src/ThoughtSphereApp.java    Console menu application
src/ThoughtSphereServer.java Simple Java HTTP server (port 8080)
database.sql                 Database schema and sample data
lib/                         MySQL JDBC driver jar
docs/screenshots/            Test evidence screenshots
```

## Database Design
Database: `thoughtsphere_db`

| Table | Purpose | Key points |
|---|---|---|
| users | stores users | PK `user_id`, `username` is UNIQUE |
| posts | stores posts | FK `user_id` references users |
| likes | stores likes | UNIQUE (post_id, user_id) stops duplicate likes |
| comments | stores comments | FKs to posts and users |

Foreign keys use `ON DELETE CASCADE`.

## Setup
1. Install MySQL and MySQL Workbench.
2. Open `database.sql` in Workbench and run it once.
3. Open `src/DBConnection.java` and set your own MySQL password in `PASSWORD`.
4. Make sure `lib/mysql-connector-j-26.10.0.jar` is present.

## How to Run
Open a terminal in the project folder:
```bash
javac -d bin src\*.java
java -cp "bin;lib\*" ThoughtSphereApp
```
You should see: `Connected to MySQL Database via JDBC!`

## Features Done
- View feed (JOIN query with like counts)
- Create post (PreparedStatement INSERT)
- Like a post (duplicate like blocked by UNIQUE key)
- Comment on a post
- Register user
- Input validation for menu, post ID and empty text

## Pending Work
- Save likes and comments from the HTTP server to MySQL
- Update and Delete operations
- User and Post classes, custom exception

## Test Evidence
Screenshots are in `docs/screenshots/`.