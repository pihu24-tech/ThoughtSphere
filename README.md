# ThoughtSphere (Java + JDBC + MySQL)

A social-media style backend built with core Java, JDBC and MySQL. Users can create posts, like posts, comment on posts, edit their own posts and delete their own posts. All data is stored in a MySQL database and accessed through JDBC.

## Tech Stack
- Java (JDK 17 or above)
- JDBC with MySQL Connector/J (included in `lib/`)
- MySQL 8 and MySQL Workbench

## Project Structure
```text
src/DBConnection.java        JDBC driver loading and connection
src/ThoughtSphereApp.java    Console menu application (main program)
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

Foreign keys use `ON DELETE CASCADE`, so deleting a post also deletes its likes and comments.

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
- Like a post (duplicate like blocked by UNIQUE key, MySQL error 1062)
- Comment on a post
- Register new user
- Update caption of own post (PreparedStatement UPDATE)
- Delete own post (PreparedStatement DELETE)
- Input validation for menu, post ID and empty text

CRUD summary: Create (new post), Read (feed), Update (edit caption), Delete (delete post).

## Known Limitations
- The HTTP server (`ThoughtSphereServer`) saves new posts to MySQL, but its likes and comments are not yet saved to the database. They work through the console app.
- No login system. The console app uses a switchable current user.
- Data is handled as `Map` objects. `User` and `Post` classes and a custom exception are future work.

## Test Cases

| # | Test | Input | Expected | Actual | Result |
|---|---|---|---|---|---|
| 1 | Database connection | Run app | "Connected to MySQL Database via JDBC!" | Connected | Pass |
| 2 | Invalid menu input | `abc` | "Please enter a valid number!" | Message shown | Pass |
| 3 | Create post with empty caption | (empty) | "Caption cannot be empty!" | Message shown | Pass |
| 4 | Create post | Caption "Hii" | Post saved in `posts` table | Row visible in MySQL | Pass |
| 5 | Like a post | Post ID 1 | "You liked Post #1!" | Row added in `likes` | Pass |
| 6 | Duplicate like | Post ID 1 again | "You have already liked this
