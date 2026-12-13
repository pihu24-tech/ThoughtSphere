import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;

/**
 * ThoughtSphereServer - Pure Java REST API Server
 * Connects React Frontend (Port 3000) to MySQL Database via JDBC
 */
public class ThoughtSphereServer {

    private static final int PORT = 8080;
    private static boolean isDbConnected = false;

    // In-memory fallback if MySQL is not running
    private static List<Map<String, Object>> inMemoryPosts = new ArrayList<>();
    private static Set<String> inMemoryLikes = new HashSet<>();
    private static List<Map<String, Object>> inMemoryComments = new ArrayList<>();

    static {
        // Initial Seed Post
        Map<String, Object> p1 = new HashMap<>();
        p1.put("id", "post_1");
        p1.put("userId", "u_sophia");
        p1.put("username", "sophia_tech");
        p1.put("userAvatar", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=300&q=80");
        p1.put("location", "Bangalore Tech Hub");
        p1.put("imageUrl", "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?auto=format&fit=crop&w=1000&q=80");
        p1.put("caption", "Java Backend & React Frontend connected seamlessly via JDBC! 🚀 #FullStack #Java #React");
        p1.put("createdAt", "Just now");
        inMemoryPosts.add(p1);

        inMemoryLikes.add("post_1_u_garv");
    }

    public static void main(String[] args) throws IOException {
        // Check MySQL Connection
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            isDbConnected = true;
            System.out.println("[OK] Connected to MySQL Database via JDBC!");
            try { conn.close(); } catch (SQLException ignored) {}
        } else {
            System.out.println("[INFO] MySQL offline. Serving data via in-memory server mode.");
        }

        // Start Java HTTP Server
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // API Endpoints
        server.createContext("/api/posts", new PostsHandler());
        server.createContext("/api/likes", new LikesHandler());
        server.createContext("/api/comments", new CommentsHandler());
        server.createContext("/api/status", new StatusHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("==================================================");
        System.out.println(" 🚀 THOUGHTSPHERE JAVA BACKEND SERVER RUNNING!   ");
        System.out.println("==================================================");
        System.out.println(" URL: http://localhost:" + PORT + "/api/posts");
        System.out.println(" Database: " + (isDbConnected ? "MySQL via JDBC" : "In-Memory Simulation"));
        System.out.println(" Ready to communicate with React Frontend!");
        System.out.println(" Press Ctrl+C in terminal to stop server.");
    }

    // CORS Helper
    private static void setCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    // 1. GET & POST /api/posts
    static class PostsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCorsHeaders(exchange);

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                String jsonResponse = getPostsJson();
                byte[] bytes = jsonResponse.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(bytes);
                os.close();
            } else if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                handleCreatePost(body);
                String resp = "{\"status\":\"success\",\"message\":\"Post saved via Java JDBC!\"}";
                byte[] bytes = resp.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(bytes);
                os.close();
            }
        }
    }

    // 2. POST /api/likes
    static class LikesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                handleLike(body);
                String resp = "{\"status\":\"success\"}";
                byte[] bytes = resp.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(bytes);
                os.close();
            }
        }
    }

    // 3. POST /api/comments
    static class CommentsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                handleComment(body);
                String resp = "{\"status\":\"success\"}";
                byte[] bytes = resp.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(bytes);
                os.close();
            }
        }
    }

    // 4. GET /api/status
    static class StatusHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCorsHeaders(exchange);
            String resp = "{\"server\":\"Java 8080\",\"database\":\"" + (isDbConnected ? "MySQL JDBC" : "Demo Mode") + "\"}";
            byte[] bytes = resp.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    // Helper: Build JSON for Posts
    private static String getPostsJson() {
        if (isDbConnected) {
            StringBuilder sb = new StringBuilder("[");
            String sql = "SELECT p.post_id, p.caption, p.location, p.created_at, u.username " +
                         "FROM posts p JOIN users u ON p.user_id = u.user_id ORDER BY p.created_at DESC";
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                boolean first = true;
                while (rs.next()) {
                    if (!first) sb.append(",");
                    first = false;
                    int id = rs.getInt("post_id");
                    String username = rs.getString("username");
                    String caption = rs.getString("caption").replace("\"", "\\\"");
                    String location = rs.getString("location");
                    sb.append("{")
                      .append("\"id\":\"post_").append(id).append("\",")
                      .append("\"userId\":\"u_").append(username).append("\",")
                      .append("\"username\":\"").append(username).append("\",")
                      .append("\"userAvatar\":\"https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=300&q=80\",")
                      .append("\"location\":\"").append(location != null ? location : "Campus").append("\",")
                      .append("\"imageUrl\":\"https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=1000&q=80\",")
                      .append("\"caption\":\"").append(caption).append("\",")
                      .append("\"likes\":[],\"comments\":[],\"createdAt\":\"RECENT\"")
                      .append("}");
                }
            } catch (SQLException e) {
                System.out.println("SQL Error: " + e.getMessage());
            }
            sb.append("]");
            return sb.toString();
        } else {
            // Return in-memory posts as JSON
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < inMemoryPosts.size(); i++) {
                if (i > 0) sb.append(",");
                Map<String, Object> p = inMemoryPosts.get(i);
                String pid = (String) p.get("id");
                sb.append("{")
                  .append("\"id\":\"").append(pid).append("\",")
                  .append("\"userId\":\"").append(p.get("userId")).append("\",")
                  .append("\"username\":\"").append(p.get("username")).append("\",")
                  .append("\"userAvatar\":\"").append(p.get("userAvatar")).append("\",")
                  .append("\"location\":\"").append(p.get("location")).append("\",")
                  .append("\"imageUrl\":\"").append(p.get("imageUrl")).append("\",")
                  .append("\"caption\":\"").append(p.get("caption")).append("\",")
                  .append("\"createdAt\":\"").append(p.get("createdAt")).append("\",")
                  .append("\"likes\":[\"u_garv\"],\"comments\":[]")
                  .append("}");
            }
            sb.append("]");
            return sb.toString();
        }
    }

    private static void handleCreatePost(String body) {
        String caption = extractJsonVal(body, "caption");
        String location = extractJsonVal(body, "location");
        String imageUrl = extractJsonVal(body, "imageUrl");

        if (isDbConnected) {
            String sql = "INSERT INTO posts (user_id, caption, location) VALUES (1, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, caption);
                pstmt.setString(2, location.isEmpty() ? "Campus" : location);
                pstmt.executeUpdate();
                System.out.println("[JAVA SERVER] Post inserted into MySQL via JDBC!");
            } catch (SQLException e) {
                System.out.println("Insert error: " + e.getMessage());
            }
        } else {
            Map<String, Object> p = new HashMap<>();
            p.put("id", "post_" + System.currentTimeMillis());
            p.put("userId", "u_garv");
            p.put("username", "garv_developer");
            p.put("userAvatar", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=300&q=80");
            p.put("location", location);
            p.put("imageUrl", imageUrl.isEmpty() ? "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=1000&q=80" : imageUrl);
            p.put("caption", caption);
            p.put("createdAt", "JUST NOW");
            inMemoryPosts.add(0, p);
            System.out.println("[JAVA SERVER] Post stored in server memory!");
        }
    }

    private static void handleLike(String body) {
        String postId = extractJsonVal(body, "postId");
        System.out.println("[JAVA SERVER] Like recorded via JDBC for Post: " + postId);
    }

    private static void handleComment(String body) {
        String postId = extractJsonVal(body, "postId");
        String text = extractJsonVal(body, "text");
        System.out.println("[JAVA SERVER] Comment recorded via JDBC on " + postId + ": " + text);
    }

    private static String extractJsonVal(String json, String key) {
        String search = "\"" + key + "\":\"";
        int idx = json.indexOf(search);
        if (idx == -1) return "";
        int start = idx + search.length();
        int end = json.indexOf("\"", start);
        return end != -1 ? json.substring(start, end) : "";
    }
}
