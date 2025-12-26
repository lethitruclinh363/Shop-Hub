package utils;

import dao.ReviewDAO;
import model.Review;
import java.util.List;

public class TestReviewDB {
    public static void main(String[] args) {
        System.out.println("Starting ReviewDAO Test...");
        try {
            ReviewDAO dao = new ReviewDAO();
            System.out.println("ReviewDAO instantiated.");

            // Try to fetch reviews for a dummy product ID
            System.out.println("Fetching reviews for product 1...");
            List<Review> reviews = dao.findByProductId(1L);
            System.out.println("Reviews found: " + reviews.size());

            // Check if table exists by trying to insert a dummy review if user exists
            // This is risky if we don't know valid user/product IDs. 
            // So we just rely on the fact that findByProductId didn't throw exception.
            
            System.out.println("Test completed successfully.");
        } catch (Exception e) {
            System.out.println("Test failed with exception:");
            e.printStackTrace();
        }
    }
}
