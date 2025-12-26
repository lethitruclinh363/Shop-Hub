package model;

import java.sql.Timestamp;

public class ReviewReply {
    private Long id;
    private Long reviewId;
    private Long userId;
    private String comment;
    private Timestamp createdAt;
    
    // Helper field for display
    private String userFullName;

    public ReviewReply() {
    }

    public ReviewReply(Long id, Long reviewId, Long userId, String comment, Timestamp createdAt) {
        this.id = id;
        this.reviewId = reviewId;
        this.userId = userId;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getReviewId() {
        return reviewId;
    }

    public void setReviewId(Long reviewId) {
        this.reviewId = reviewId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getUserFullName() {
        return userFullName;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
    }
}
