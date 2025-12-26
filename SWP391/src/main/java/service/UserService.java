package service;

import dao.UserDAO;
import model.Role;
import model.User;
import utils.MD5;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class UserService {
    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    public User login(String usernameOrEmail, String password) throws Exception {
        String hashedPassword = MD5.getMd5(password);
        System.out.println("UserService.login: input=" + usernameOrEmail + ", hash=" + hashedPassword);
        
        Optional<User> userOpt = userDAO.findByUsernameOrEmail(usernameOrEmail);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String storedPassword = user.getPasswordHash();
            System.out.println("UserService.login: stored=" + storedPassword);

            // 1. Check if password matches the hash first
            if (storedPassword != null && storedPassword.equals(hashedPassword)) {
                // 2. Password is correct, now check if account is locked (status != 1)
                if (user.getStatus() != 1) {
                    throw new Exception("Account is locked");
                }
                return user;
            }
            // Password is incorrect, return null (don't check status)
        } else {
            System.out.println("UserService.login: User not found for " + usernameOrEmail);
        }
        
        return null;
    }

    public User loginWithGoogle(String email, String name, String picture) throws Exception {
        Optional<User> existingUser = userDAO.findByEmail(email);
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            
            // Check if account is locked (status != 1)
            if (user.getStatus() != 1) {
                throw new Exception("Account is locked");
            }
            
            // Check if the user is a CUSTOMER
            if (!"CUSTOMER".equalsIgnoreCase(user.getRole().getName())) {
                throw new Exception("Only CUSTOMER accounts can login via Google.");
            }
            return user;
        }

        // Create new user
        User newUser = new User();
        newUser.setUsername(email); // Use email as username
        newUser.setEmail(email);
        newUser.setFullName(name);
        newUser.setPasswordHash(""); // No password
        
        Role role = new Role();
        role.setName("CUSTOMER"); // Default role
        newUser.setRole(role);
        
        newUser.setStatus((byte) 1); // Active
        newUser.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        
        userDAO.save(newUser);
        
        // Retrieve the saved user to get the ID (since save doesn't return ID and ID is auto-gen)
        // This might be tricky if save doesn't return ID.
        // But we can look up by email again.
        return userDAO.findByEmail(email).orElse(newUser);
    }

    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    public List<User> searchUsers(String query, String roleName, Integer status) {
        return userDAO.searchUsers(query, roleName, status);
    }

    public User getUserById(int id) {
        return userDAO.findById(id).orElse(null);
    }

    public void registerUser(User user) throws Exception {
        if (userDAO.findByEmail(user.getEmail()).isPresent()) {
            throw new Exception("Username already exists");
        }
        if ( userDAO.findByUsername(user.getUsername()).isPresent()) {
            throw new Exception("Email already exists");
        }
       
        // Set default values
        user.setStatus((byte) 1); // Active
        user.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        
        Role role = new Role();
        role.setName("CUSTOMER");
        user.setRole(role);
        
        userDAO.save(user);
    }
    
    public void checkUserExistence(String username, String email) throws Exception {
        if (userDAO.findByUsername(username).isPresent()) {
            throw new Exception("Username already exists");
        }
        if (userDAO.findByEmail(email).isPresent()) {
            throw new Exception("Email already exists");
        }
    }
    
    public void checkFullNameExistence(String fullName) throws Exception {
        if (userDAO.findByFullName(fullName).isPresent()) {
            throw new Exception("Full Name already exists");
        }
    }
    
    public boolean isFullNameTaken(String fullName) {
        return userDAO.findByFullName(fullName).isPresent();
    }
    
    public boolean isUsernameTaken(String username) {
        return userDAO.findByUsername(username).isPresent();
    }
//    public void checkUserExistence(String username, String email) throws Exception {
//        if (userDAO.findByEmail(email).isPresent()) {
//            throw new Exception("Email already exists");
//        }
//    }
    public boolean isEmailTaken(String email) {
        return userDAO.findByEmail(email).isPresent();
    }

    public void createUser(User user) {
        // userDAO.save(user) should handle duplicate checks if constraints exist, 
        // but typically we check before calling this method.
        userDAO.save(user);
    }

    public void updateUser(User user) {
        userDAO.update(user);
    }

    public void updatePassword(String email, String newPassword) throws Exception {
        String hashedPassword = MD5.getMd5(newPassword);
        System.out.println("UserService.updatePassword: email=" + email + ", newHash=" + hashedPassword);
        boolean success = userDAO.updatePassword(email, hashedPassword);
        if (!success) {
            throw new Exception("Failed to update password in database (User not found?)");
        }
    }

    public void updatePassword(int userId, String newPassword) throws Exception {
        String hashedPassword = MD5.getMd5(newPassword);
        System.out.println("UserService.updatePassword: userId=" + userId + ", newHash=" + hashedPassword);
        boolean success = userDAO.updatePasswordById(userId, hashedPassword);
        if (!success) {
            throw new Exception("Failed to update password in database (User ID not found?)");
        }
    }

    public void deleteUser(int id) {
        userDAO.delete(id);
    }
}
