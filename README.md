# 🌐 ThoughtSphere (Full-Stack React + Java JDBC + MySQL)

A complete **Full-Stack Application** connecting a **React Frontend** to a **Pure Java Backend Server** with **MySQL Database Connectivity via JDBC**.

---

## 🏗️ System Architecture:
```text
  [ React Website ]        <--->      [ Java Server ]       <--->   [ MySQL Database ]
(Browser: localhost:3000)        (Port 8080: ThoughtSphereServer)      (JDBC Connector)
```

---

## 🚀 How to Run the Full-Stack Application:

### 1. Start the Java Backend Server (Port 8080)
Open a terminal inside `thoughtsphere-java-jdbc` and run:
```bash
cd C:\Users\Garv\.gemini\antigravity\scratch\thoughtsphere-java-jdbc
javac src/*.java
java -cp "src;." ThoughtSphereServer
```
*(Or simply double-click `run.bat` and press `1`!)*

You will see:
```text
==================================================
 🚀 THOUGHTSPHERE JAVA BACKEND SERVER RUNNING!   
==================================================
 URL: http://localhost:8080/api/posts
 Ready to communicate with React Frontend!
```

---

### 2. Start the React Frontend (Port 3000)
In another terminal, run your React app:
```bash
cd C:\Users\Garv\.gemini\antigravity\scratch\instagram-react-app
npm run dev
```

Open **`http://localhost:3000`** in your browser!  
You will see: **`🟢 Java Backend Active (Port 8080)`** in the right sidebar!

---

## 🎯 How the Integration Works:
* **Posts**: When you click **Share Post** in React, it sends a `POST` request to `http://localhost:8080/api/posts`.
* **Java Server**: Receives the request and executes an SQL `INSERT` statement into MySQL using JDBC `PreparedStatement`.
* **Likes & Comments**: Synced in real-time between React and Java.
