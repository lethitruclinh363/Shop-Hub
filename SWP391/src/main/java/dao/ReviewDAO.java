package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Review;
import utils.DBContext;

public class ReviewDAO extends DBContext {

    public ReviewDAO() {
        super();
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        if (conn == null) {
            System.err.println("ReviewDAO: DB Connection is null. Cannot create table.");
            return;
        }
        try (java.sql.Statement stmt = conn.createStatement()) {
            // Product Reviews Table (Separate from 'reviews' table to allow non-purchase reviews)
            // Try standard creation first
            String sqlReviews = "CREATE TABLE IF NOT EXISTS product_reviews (" +
                         "id BIGSERIAL PRIMARY KEY, " +
                         "product_id BIGINT NOT NULL, " +
                         "user_id BIGINT NOT NULL, " +
                         "rating INT CHECK (rating >= 1 AND rating <= 5), " +
                         "title VARCHAR(255), " +
                         "comment TEXT, " +
                         "status INT DEFAULT 1, " +
                         "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                         "FOREIGN KEY (product_id) REFERENCES products(id), " +
                         "FOREIGN KEY (user_id) REFERENCES users(id)" +
                         ")";
            try {
                stmt.execute(sqlReviews);
            } catch (SQLException e) {
                // Ignore if it fails (might be SQL Server or table exists)
            }
            
            // Attempt to add columns if they are missing (for existing table from previous runs)
            try {
                stmt.execute("ALTER TABLE product_reviews ADD COLUMN title VARCHAR(255)");
            } catch (SQLException e) {}
            try {
                stmt.execute("ALTER TABLE product_reviews ADD COLUMN status INT DEFAULT 1");
            } catch (SQLException e) {}
            // For SQL Server syntax (ADD without COLUMN)
            try {
                stmt.execute("ALTER TABLE product_reviews ADD title NVARCHAR(255)");
            } catch (SQLException e) {}
            try {
                stmt.execute("ALTER TABLE product_reviews ADD status INT DEFAULT 1");
            } catch (SQLException e) {}

            
            // Review Replies Table
            String sqlReplies = "CREATE TABLE IF NOT EXISTS review_replies (" +
                         "id BIGSERIAL PRIMARY KEY, " +
                         "review_id BIGINT NOT NULL, " +
                         "user_id BIGINT NOT NULL, " +
                         "comment TEXT, " +
                         "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                         "FOREIGN KEY (review_id) REFERENCES product_reviews(id) ON DELETE CASCADE, " +
                         "FOREIGN KEY (user_id) REFERENCES users(id)" +
                         ")";
            try {
                stmt.execute(sqlReplies);
            } catch (SQLException e) {}

            // Review Likes Table
            String sqlLikes = "CREATE TABLE IF NOT EXISTS review_likes (" +
                         "id BIGSERIAL PRIMARY KEY, " +
                         "review_id BIGINT NOT NULL, " +
                         "user_id BIGINT NOT NULL, " +
                         "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                         "UNIQUE(review_id, user_id), " +
                         "FOREIGN KEY (review_id) REFERENCES product_reviews(id) ON DELETE CASCADE, " +
                         "FOREIGN KEY (user_id) REFERENCES users(id)" +
                         ")";
            try {
                stmt.execute(sqlLikes);
            } catch (SQLException e) {}
            
            System.out.println("ReviewDAO: Tables checked/created successfully.");
        } catch (SQLException e) {
            // If syntax error (e.g. SQL Server), try SQL Server syntax for creation
            try (java.sql.Statement stmt = conn.createStatement()) {
                 String sqlReviews = "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='product_reviews' and xtype='U') " +
                         "CREATE TABLE product_reviews (" +
                         "id BIGINT IDENTITY(1,1) PRIMARY KEY, " +
                         "product_id BIGINT NOT NULL, " +
                         "user_id BIGINT NOT NULL, " +
                         "rating INT CHECK (rating >= 1 AND rating <= 5), " +
                         "title NVARCHAR(255), " +
                         "comment NVARCHAR(MAX), " +
                         "status INT DEFAULT 1, " +
                         "created_at DATETIME DEFAULT GETDATE(), " +
                         "FOREIGN KEY (product_id) REFERENCES products(id), " +
                         "FOREIGN KEY (user_id) REFERENCES users(id)" +
                         ")";
                stmt.execute(sqlReviews);
                
                // Add columns for SQL Server if needed
                try {
                    stmt.execute("ALTER TABLE product_reviews ADD title NVARCHAR(255)");
                } catch (SQLException ex) {}
                try {
                    stmt.execute("ALTER TABLE product_reviews ADD status INT DEFAULT 1");
                } catch (SQLException ex) {}
                
                String sqlReplies = "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='review_replies' and xtype='U') " +
                         "CREATE TABLE review_replies (" +
                         "id BIGINT IDENTITY(1,1) PRIMARY KEY, " +
                         "review_id BIGINT NOT NULL, " +
                         "user_id BIGINT NOT NULL, " +
                         "comment NVARCHAR(MAX), " +
                         "created_at DATETIME DEFAULT GETDATE(), " +
                         "FOREIGN KEY (review_id) REFERENCES product_reviews(id) ON DELETE CASCADE, " +
                         "FOREIGN KEY (user_id) REFERENCES users(id)" +
                         ")";
                stmt.execute(sqlReplies);
                
                 String sqlLikes = "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='review_likes' and xtype='U') " +
                         "CREATE TABLE review_likes (" +
                         "id BIGINT IDENTITY(1,1) PRIMARY KEY, " +
                         "review_id BIGINT NOT NULL, " +
                         "user_id BIGINT NOT NULL, " +
                         "created_at DATETIME DEFAULT GETDATE(), " +
                         "UNIQUE(review_id, user_id), " +
                         "FOREIGN KEY (review_id) REFERENCES product_reviews(id) ON DELETE CASCADE, " +
                         "FOREIGN KEY (user_id) REFERENCES users(id)" +
                         ")";
                stmt.execute(sqlLikes);
                 System.out.println("ReviewDAO: Tables created (SQL Server fallback).");
            } catch (SQLException ex) {
                System.err.println("ReviewDAO: Error creating tables (both Postgres and SQL Server syntax failed).");
                ex.printStackTrace();
            }
        }
    }

    public List<Review> findByProductId(Long productId) {
        return findByProductId(productId, null);
    }

    public List<Review> findByProductId(Long productId, Long currentUserId) {
        List<Review> list = new ArrayList<>();
        if (conn == null) return list;
        
        String sql = "SELECT r.*, u.full_name, " +
                     "(SELECT COUNT(*) FROM review_likes rl WHERE rl.review_id = r.id) as like_count " +
                     "FROM product_reviews r " +
                     "JOIN users u ON r.user_id = u.id " +
                     "WHERE r.product_id = ? " +
                     "ORDER BY r.created_at DESC";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Review r = new Review();
                    r.setId(rs.getLong("id"));
                    r.setProductId(rs.getLong("product_id"));
                    r.setUserId(rs.getLong("user_id"));
                    r.setRating(rs.getInt("rating"));
                    
                    // Handle potential missing columns if ALTER failed silently (though unlikely)
                    try { r.setTitle(rs.getString("title")); } catch (SQLException e) {}
                    try { r.setStatus(rs.getInt("status")); } catch (SQLException e) {}
                    
                    r.setComment(rs.getString("comment"));
                    r.setCreatedAt(rs.getTimestamp("created_at"));
                    r.setUserFullName(rs.getString("full_name"));
                    r.setLikeCount(rs.getInt("like_count"));
                    
                    if (currentUserId != null) {
                        r.setLikedByCurrentUser(hasUserLiked(r.getId(), currentUserId));
                    }
                    
                    // Fetch replies
                    r.setReplies(getRepliesByReviewId(r.getId()));
                    
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<model.ReviewReply> getRepliesByReviewId(Long reviewId) {
        List<model.ReviewReply> replies = new ArrayList<>();
        if (conn == null) return replies;

        String sql = "SELECT rr.*, u.full_name FROM review_replies rr " +
                     "JOIN users u ON rr.user_id = u.id " +
                     "WHERE rr.review_id = ? ORDER BY rr.created_at ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, reviewId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.ReviewReply reply = new model.ReviewReply();
                    reply.setId(rs.getLong("id"));
                    reply.setReviewId(rs.getLong("review_id"));
                    reply.setUserId(rs.getLong("user_id"));
                    reply.setComment(rs.getString("comment"));
                    reply.setCreatedAt(rs.getTimestamp("created_at"));
                    reply.setUserFullName(rs.getString("full_name"));
                    replies.add(reply);
                }
            }
        } catch (SQLException e) {
            System.err.println("ReviewDAO: Error fetching replies - " + e.getMessage());
        }
        return replies;
    }

    public boolean insertReply(model.ReviewReply reply) {
        if (conn == null) return false;

        String sql = "INSERT INTO review_replies (review_id, user_id, comment, created_at) VALUES (?, ?, ?, CURRENT_TIMESTAMP)";
        // Fallback for SQL Server if needed (CURRENT_TIMESTAMP is standard)
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, reply.getReviewId());
            ps.setLong(2, reply.getUserId());
            ps.setString(3, reply.getComment());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean toggleLike(Long reviewId, Long userId) {
        if (conn == null) return false;

        if (hasUserLiked(reviewId, userId)) {
            String sql = "DELETE FROM review_likes WHERE review_id = ? AND user_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, reviewId);
                ps.setLong(2, userId);
                ps.executeUpdate();
                return false; // Liked removed
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            String sql = "INSERT INTO review_likes (review_id, user_id, created_at) VALUES (?, ?, CURRENT_TIMESTAMP)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, reviewId);
                ps.setLong(2, userId);
                ps.executeUpdate();
                return true; // Liked added
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    public boolean hasUserLiked(Long reviewId, Long userId) {
        if (conn == null) return false;

        String sql = "SELECT 1 FROM review_likes WHERE review_id = ? AND user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, reviewId);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean insert(Review review) {
        if (conn == null) {
            System.err.println("ReviewDAO: Connection is null, cannot insert review");
            return false;
        }
        
        // No order_item_id check anymore
        
        String sql = "INSERT INTO product_reviews (product_id, user_id, rating, title, comment, status, created_at) VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, review.getProductId());
            ps.setLong(2, review.getUserId());
            ps.setInt(3, review.getRating());
            ps.setString(4, review.getTitle());
            ps.setString(5, review.getComment());
            ps.setInt(6, 1); // Default status = 1 (visible)
            
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("ReviewDAO: Insert failed");
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean hasReviewed(Long productId, Long userId) {
        if (conn == null) return false;
        
        String sql = "SELECT COUNT(*) FROM product_reviews WHERE product_id = ? AND user_id = ?";
         try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public List<Review> getAllReviews() {
        List<Review> list = new ArrayList<>();
        if (conn == null) return list;

        String sql = "SELECT r.*, u.full_name, p.name as product_name " +
                     "FROM product_reviews r " +
                     "JOIN users u ON r.user_id = u.id " +
                     "JOIN products p ON r.product_id = p.id " +
                     "ORDER BY r.created_at DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Review r = new Review();
                r.setId(rs.getLong("id"));
                r.setProductId(rs.getLong("product_id"));
                r.setUserId(rs.getLong("user_id"));
                r.setRating(rs.getInt("rating"));
                
                try { r.setTitle(rs.getString("title")); } catch (SQLException e) {}
                try { r.setStatus(rs.getInt("status")); } catch (SQLException e) {}
                
                r.setComment(rs.getString("comment"));
                r.setCreatedAt(rs.getTimestamp("created_at"));
                r.setUserFullName(rs.getString("full_name"));
                r.setProductName(rs.getString("product_name"));
                
                // We don't need replies/likes for the admin list view generally, 
                // but can add if needed. Keeping it simple for now.
                
                list.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateStatus(Long reviewId, int status) {
        if (conn == null) return false;
        String sql = "UPDATE product_reviews SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, status);
            ps.setLong(2, reviewId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteReview(Long reviewId) {
        if (conn == null) return false;
        String sql = "DELETE FROM product_reviews WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, reviewId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void close() {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}