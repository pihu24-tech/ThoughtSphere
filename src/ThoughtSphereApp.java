import java.sql.*;
import java.util.*;

/**
 * ThoughtSphere - Java + JDBC Application
 * Course: Java OOPs & DBMS
 */
public class ThoughtSphereApp {

    private static Scanner scanner = new Scanner(System.in);
    private static int currentUserId = 1;
    private static String currentUsername = "garv_developer";
    private static boolean isDbConnected = false;

    // In-memory simulation fallback if MySQL is not running
    private static List<Map<String, Object>> mockPosts = new ArrayList<>();
    private static List<Map<String, Object>> mockComments = new ArrayList<>();
    private static Set<String> mockLikes = new HashSet<>();

    static {
        // Seed initial demo posts
        Map<String, Object> p1 = new HashMap<>();
        p1.put("post_id", 1);
        p1.put("username", "sophia_tech");
        p1.put("caption", "Successfully connected Java to MySQL using JDBC! #Java #JDBC #SQL");
        p1.put("location", "Campus Computing Center");
        p1.put("time", "10 mins ago");
        mockPosts.add(p1);

        Map<String, Object> p2 = new HashMap<>();
        p2.put("post_id", 2);
        p2.put("username", "garv_developer");
        p2.put("caption", "Building ThoughtSphere Java + JDBC backend! Ready for evaluation!");
        p2.put("location", "New Delhi");
        p2.put("time", "Just now");
        mockPosts.add(p2);

        // Seed initial comment
        Map<String, Object> c1 = new HashMap<>();
        c1.put("post_id", 1);
        c1.put("username", "garv_developer");
        c1.put("comment_text", "Super clean JDBC architecture Sophia!");
        mockComments.add(c1);

        mockLikes.add("1_2"); // user 2 liked post 1
    }

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("     WELCOME TO THOUGHTSPHERE (JAVA + JDBC)       ");
        System.out.println("==================================================");

        // Test MySQL Connection
        Connection testConn = DBConnection.getConnection();
        if (testConn != null) {
            isDbConnected = true;
            System.out.println("[STATUS] Connected to MySQL Database via JDBC!");
            try { testConn.close(); } catch (SQLException ignored) {}
        } else {
            isDbConnected = false;
            System.out.println("[STATUS] MySQL Server offline. Running in Demo Simulation Mode.");
            System.out.println("         (All menus and features are active and ready to test!)");
        }

        boolean running = true;
        while (running) {
            System.out.println("\n--------------------------------------------------");
            System.out.println("Logged in as: @" + currentUsername + " (User ID: " + currentUserId + ")");
            System.out.println("Mode: " + (isDbConnected ? "[MySQL JDBC Active]" : "[Standalone Demo Active]"));
            System.out.println("--------------------------------------------------");
            System.out.println("1. View Feed (All Posts & Likes)");
            System.out.println("2. Create New Post");
            System.out.println("3. Like a Post");
            System.out.println("4. Add a Comment to a Post");
            System.out.println("5. Register New User");
            System.out.println("6. Switch Logged-in User");
            System.out.println("8. Edit My Post Caption");
            System.out.println("9. Delete My Post");
            System.out.println("7. Exit");
            System.out.print(">> Choose an option (1-9): ");
            int choice = -1;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (Exception e) {
                System.out.println("[!] Please enter a valid number!");
                continue;
            }

            switch (choice) {
                case 1: viewFeed(); break;
                case 2: createPost(); break;
                case 3: likePost(); break;
                case 4: addComment(); break;
                case 5: registerUser(); break;
                case 6: switchUser(); break;
                case 8: editPost(); break;
                case 9: deletePost(); break;
                case 7:
                    running = false;
                    System.out.println("\nThank you for using ThoughtSphere Java Console App!");
                    break;
                default:
                    System.out.println("[!] Invalid choice! Please select 1 to 9.");
            }
        }
    }

    // 1. View Feed
    private static void viewFeed() {
        System.out.println("\n==================== RECENT FEED ====================");

        if (isDbConnected) {
            String sql = "SELECT p.post_id, p.caption, p.location, p.created_at, u.username, " +
                         "COUNT(DISTINCT l.like_id) AS total_likes " +
                         "FROM posts p " +
                         "JOIN users u ON p.user_id = u.user_id " +
                         "LEFT JOIN likes l ON p.post_id = l.post_id " +
                         "GROUP BY p.post_id " +
                         "ORDER BY p.created_at DESC";

            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                boolean hasPosts = false;
                while (rs.next()) {
                    hasPosts = true;
                    int postId = rs.getInt("post_id");
                    String author = rs.getString("username");
                    String caption = rs.getString("caption");
                    String location = rs.getString("location");
                    int likes = rs.getInt("total_likes");
                    Timestamp time = rs.getTimestamp("created_at");

                    System.out.println("\n[Post #" + postId + "] by @" + author + " (" + (location != null ? location : "Online") + ")");
                    System.out.println("Text: \"" + caption + "\"");
                    System.out.println("Likes: " + likes + " | Time: " + time);

                    showCommentsForPost(conn, postId);
                    System.out.println("--------------------------------------------------");
                }
                if (!hasPosts) System.out.println("No posts yet! Create one with Option 2.");
            } catch (SQLException e) {
                System.out.println("[ERROR] Database Error: " + e.getMessage());
            }
        } else {
            // Demo Mode Feed Display
            for (Map<String, Object> p : mockPosts) {
                int postId = (int) p.get("post_id");
                long likesCount = mockLikes.stream().filter(l -> l.startsWith(postId + "_")).count();

                System.out.println("\n[Post #" + postId + "] by @" + p.get("username") + " (" + p.get("location") + ")");
                System.out.println("Text: \"" + p.get("caption") + "\"");
                System.out.println("Likes: " + likesCount + " | Time: " + p.get("time"));

                System.out.println("Comments:");
                boolean hasComm = false;
                for (Map<String, Object> c : mockComments) {
                    if ((int) c.get("post_id") == postId) {
                        System.out.println("   * @" + c.get("username") + ": " + c.get("comment_text"));
                        hasComm = true;
                    }
                }
                if (!hasComm) System.out.println("   (No comments yet)");
                System.out.println("--------------------------------------------------");
            }
        }
    }

    private static void showCommentsForPost(Connection conn, int postId) {
        String sql = "SELECT c.comment_text, u.username FROM comments c " +
                     "JOIN users u ON c.user_id = u.user_id " +
                     "WHERE c.post_id = ? ORDER BY c.created_at ASC";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            try (ResultSet rs = pstmt.executeQuery()) {
                System.out.println("Comments:");
                boolean hasComments = false;
                while (rs.next()) {
                    hasComments = true;
                    System.out.println("   * @" + rs.getString("username") + ": " + rs.getString("comment_text"));
                }
                if (!hasComments) System.out.println("   (No comments yet)");
            }
        } catch (SQLException e) {
            System.out.println("   (Error loading comments)");
        }
    }

    // 2. Create Post
    private static void createPost() {
        System.out.println("\n--- CREATE NEW POST ---");
        System.out.print("Enter your post caption: ");
        String caption = scanner.nextLine().trim();

        if (caption.isEmpty()) {
            System.out.println("[!] Caption cannot be empty!");
            return;
        }

        System.out.print("Enter location (optional): ");
        String location = scanner.nextLine().trim();
        if (location.isEmpty()) location = "Campus";

        if (isDbConnected) {
            String sql = "INSERT INTO posts (user_id, caption, location) VALUES (?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, currentUserId);
                pstmt.setString(2, caption);
                pstmt.setString(3, location);

                int rows = pstmt.executeUpdate();
                if (rows > 0) System.out.println("[OK] Post published successfully to MySQL database!");
            } catch (SQLException e) {
                System.out.println("[ERROR] Failed to create post: " + e.getMessage());
            }
        } else {
            int newId = mockPosts.size() + 1;
            Map<String, Object> p = new HashMap<>();
            p.put("post_id", newId);
            p.put("username", currentUsername);
            p.put("caption", caption);
            p.put("location", location);
            p.put("time", "Just now");
            mockPosts.add(0, p);
            System.out.println("[OK] Post #" + newId + " published successfully!");
        }
    }

    // 3. Like Post
    private static void likePost() {
        System.out.println("\n--- LIKE A POST ---");
        System.out.print("Enter the Post ID to like: ");
        int postId;
        try {
            postId = Integer.parseInt(scanner.nextLine().trim());
        } catch (Exception e) {
            System.out.println("[!] Invalid Post ID!");
            return;
        }

        if (isDbConnected) {
            String sql = "INSERT INTO likes (post_id, user_id) VALUES (?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, postId);
                pstmt.setInt(2, currentUserId);
                int rows = pstmt.executeUpdate();
                if (rows > 0) System.out.println("[OK] You liked Post #" + postId + "!");
            } catch (SQLException e) {
                if (e.getErrorCode() == 1062) {
                    System.out.println("[!] You have already liked this post!");
                } else {
                    System.out.println("[ERROR] " + e.getMessage());
                }
            }
        } else {
            String key = postId + "_" + currentUserId;
            if (mockLikes.contains(key)) {
                System.out.println("[!] You have already liked this post!");
            } else {
                mockLikes.add(key);
                System.out.println("[OK] You liked Post #" + postId + "!");
            }
        }
    }

    // 4. Add Comment
    private static void addComment() {
        System.out.println("\n--- ADD A COMMENT ---");
        System.out.print("Enter the Post ID to comment on: ");
        int postId;
        try {
            postId = Integer.parseInt(scanner.nextLine().trim());
        } catch (Exception e) {
            System.out.println("[!] Invalid Post ID!");
            return;
        }

        System.out.print("Enter your comment: ");
        String commentText = scanner.nextLine().trim();
        if (commentText.isEmpty()) {
            System.out.println("[!] Comment cannot be empty!");
            return;
        }

        if (isDbConnected) {
            String sql = "INSERT INTO comments (post_id, user_id, comment_text) VALUES (?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, postId);
                pstmt.setInt(2, currentUserId);
                pstmt.setString(3, commentText);
                int rows = pstmt.executeUpdate();
                if (rows > 0) System.out.println("[OK] Comment posted successfully!");
            } catch (SQLException e) {
                System.out.println("[ERROR] Failed to post comment: " + e.getMessage());
            }
        } else {
            Map<String, Object> c = new HashMap<>();
            c.put("post_id", postId);
            c.put("username", currentUsername);
            c.put("comment_text", commentText);
            mockComments.add(c);
            System.out.println("[OK] Comment posted successfully!");
        }
    }

    // 5. Register User
    private static void registerUser() {
        System.out.println("\n--- REGISTER NEW USER ---");
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter full name: ");
        String fullName = scanner.nextLine().trim();

        if (username.isEmpty() || fullName.isEmpty()) {
            System.out.println("[!] Username and name cannot be empty!");
            return;
        }

        if (isDbConnected) {
            String sql = "INSERT INTO users (username, full_name, bio) VALUES (?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                pstmt.setString(1, username);
                pstmt.setString(2, fullName);
                pstmt.setString(3, "ThoughtSphere Explorer");
                pstmt.executeUpdate();
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        System.out.println("[OK] User @" + username + " registered with ID: " + keys.getInt(1));
                    }
                }
            } catch (SQLException e) {
                System.out.println("[ERROR] Registration failed: " + e.getMessage());
            }
        } else {
            System.out.println("[OK] User @" + username + " registered successfully!");
        }
    }

    // 6. Switch User
    private static void switchUser() {
        System.out.println("\n--- SWITCH USER ---");
        System.out.print("Enter username to switch to: ");
        String name = scanner.nextLine().trim();
        if (!name.isEmpty()) {
            currentUsername = name;
            System.out.println("[OK] Now acting as @" + currentUsername);
        }
    }
        // 8. UPDATE: edit caption of my own post
    private static void editPost() {
        System.out.println("\n--- EDIT MY POST ---");
        if (!isDbConnected) {
            System.out.println("[!] This feature needs MySQL connection.");
            return;
        }
        System.out.print("Enter Post ID to edit: ");
        int postId;
        try {
            postId = Integer.parseInt(scanner.nextLine().trim());
        } catch (Exception e) {
            System.out.println("[!] Invalid Post ID!");
            return;
        }
        System.out.print("Enter new caption: ");
        String caption = scanner.nextLine().trim();
        if (caption.isEmpty()) {
            System.out.println("[!] Caption cannot be empty!");
            return;
        }
        String sql = "UPDATE posts SET caption = ? WHERE post_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, caption);
            pstmt.setInt(2, postId);
            pstmt.setInt(3, currentUserId);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("[OK] Post #" + postId + " updated!");
            } else {
                System.out.println("[!] Post not found, or it is not your post.");
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    // 9. DELETE: remove my own post
    private static void deletePost() {
        System.out.println("\n--- DELETE MY POST ---");
        if (!isDbConnected) {
            System.out.println("[!] This feature needs MySQL connection.");
            return;
        }
        System.out.print("Enter Post ID to delete: ");
        int postId;
        try {
            postId = Integer.parseInt(scanner.nextLine().trim());
        } catch (Exception e) {
            System.out.println("[!] Invalid Post ID!");
            return;
        }
        String sql = "DELETE FROM posts WHERE post_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            pstmt.setInt(2, currentUserId);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("[OK] Post #" + postId + " deleted!");
            } else {
                System.out.println("[!] Post not found, or it is not your post.");
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }
}
