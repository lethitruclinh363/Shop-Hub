package dao.userDAO;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Role;
import model.User;
import utils.DBContext;

public class UserDAO extends DBContext {

    /**
     * Lấy danh sách user với tìm kiếm, lọc theo role/status và phân trang
     */
    public List<User> getUsers(String search, String role, Integer status, int page, int size) {
        List<User> list = new ArrayList<>();

        String sql = "SELECT * FROM users WHERE 1=1 ";
        
        // Luôn loại bỏ ADMIN khỏi danh sách
        sql += " AND UPPER(role) != 'ADMIN' ";

        if (search != null && !search.isEmpty()) {
            sql += " AND (LOWER(username) LIKE LOWER(?) OR LOWER(email) LIKE LOWER(?) OR LOWER(full_name) LIKE LOWER(?)) ";
        }

        if (role != null && !role.isEmpty()) {
            sql += " AND role = ? ";
        }

        if (status != null) {
            sql += " AND status = ? ";
        }

        sql += " ORDER BY id DESC LIMIT ? OFFSET ?";

        try {
            PreparedStatement ps = conn.prepareStatement(sql);

            int index = 1;

            if (search != null && !search.isEmpty()) {
                ps.setString(index++, "%" + search + "%");
                ps.setString(index++, "%" + search + "%");
                ps.setString(index++, "%" + search + "%");
            }

            if (role != null && !role.isEmpty()) {
                ps.setString(index++, role);
            }

            if (status != null) {
                ps.setInt(index++, status);
            }

            ps.setInt(index++, size);
            ps.setInt(index++, (page - 1) * size);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(extractUser(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    /**
     * Đếm tổng số user (cho phân trang)
     */
    public int countUsers(String search, String role, Integer status) {
        String sql = "SELECT COUNT(*) FROM users WHERE 1=1 ";
        
        // Luôn loại bỏ ADMIN khỏi danh sách
        sql += " AND UPPER(role) != 'ADMIN' ";

        if (search != null && !search.isEmpty()) {
            sql += " AND (LOWER(username) LIKE LOWER(?) OR LOWER(email) LIKE LOWER(?) OR LOWER(full_name) LIKE LOWER(?)) ";
        }

        if (role != null && !role.isEmpty()) {
            sql += " AND role = ? ";
        }

        if (status != null) {
            sql += " AND status = ? ";
        }

        try {
            PreparedStatement ps = conn.prepareStatement(sql);

            int index = 1;

            if (search != null && !search.isEmpty()) {
                ps.setString(index++, "%" + search + "%");
                ps.setString(index++, "%" + search + "%");
                ps.setString(index++, "%" + search + "%");
            }

            if (role != null && !role.isEmpty()) {
                ps.setString(index++, role);
            }

            if (status != null) {
                ps.setInt(index++, status);
            }

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    /**
     * Lấy user theo ID
     */
    public User getUserById(long id) {
        try {
            String sql = "SELECT * FROM users WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return extractUser(rs);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Kiểm tra username đã tồn tại trong database chưa
     */
    public boolean usernameExists(String username) {
        try {
            String sql = "SELECT 1 FROM users WHERE LOWER(username) = LOWER(?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Kiểm tra email đã tồn tại trong database chưa
     */
    public boolean emailExists(String email) {
        try {
            String sql = "SELECT 1 FROM users WHERE LOWER(email) = LOWER(?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Kiểm tra số điện thoại đã tồn tại trong database chưa
     */
    public boolean phoneExists(String phone) {
        try {
            String sql = "SELECT 1 FROM users WHERE phone = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, phone);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Kiểm tra số điện thoại đã tồn tại chưa (loại trừ user hiện tại - dùng cho update)
     */
    public boolean phoneExistsExcludingUser(String phone, long excludeUserId) {
        try {
            String sql = "SELECT 1 FROM users WHERE phone = ? AND id != ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, phone);
            ps.setLong(2, excludeUserId);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Tạo user mới trong database
     */
    public boolean createUser(User u) {
        try {
            String sql = "INSERT INTO users (username, password_hash, full_name, email, phone, role, status) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getFullName());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getPhone());
            ps.setString(6, getRoleName(u));
            ps.setInt(7, u.getStatus());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Cập nhật thông tin user trong database
     */
    public boolean updateUser(User u) {
        try {
            String sql = "UPDATE users SET full_name=?, email=?, phone=?, role=?, status=? WHERE id=?";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, u.getFullName());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPhone());
            ps.setString(4, getRoleName(u));
            ps.setInt(5, u.getStatus());
            ps.setLong(6, u.getId());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Cập nhật mật khẩu của user theo ID
     */
    public boolean updatePasswordById(long userId, String passwordHash) {
        try {
            String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, passwordHash);
            ps.setLong(2, userId);
            
            int rowsAffected = ps.executeUpdate();
            ps.close();
            
            System.out.println("UserDAO.updatePasswordById: id=" + userId + ", rows=" + rowsAffected);
            return rowsAffected > 0;
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error updating password for user id=" + userId + ": " + e.getMessage());
        }
        return false;
    }

    /**
     * Vô hiệu hóa user (soft delete - set status = 0)
     */
    public boolean softDelete(long id) {
        try {
            if (conn != null && conn.getAutoCommit() == false) {
                conn.setAutoCommit(true);
            }
            
            String sql = "UPDATE users SET status = 0 WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);

            int rowsAffected = ps.executeUpdate();
            ps.close();
            
            System.out.println("Soft delete executed: id=" + id + ", rows affected=" + rowsAffected);
            return rowsAffected > 0;

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error in softDelete for id=" + id + ": " + e.getMessage());
        }
        return false;
    }

    /**
     * Kích hoạt lại user (reactivate - set status = 1)
     */
    public boolean reactivate(long id) {
        try {
            // Ensure auto-commit is enabled
            if (conn != null && conn.getAutoCommit() == false) {
                conn.setAutoCommit(true);
            }
            
            String sql = "UPDATE users SET status = 1 WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);

            int rowsAffected = ps.executeUpdate();
            ps.close();
            
            System.out.println("Reactivate executed: id=" + id + ", rows affected=" + rowsAffected);
            return rowsAffected > 0;

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error in reactivate for id=" + id + ": " + e.getMessage());
        }
        return false;
    }

    /**
     * Map dữ liệu từ ResultSet sang đối tượng User
     */
    private User extractUser(ResultSet rs) throws SQLException {
        User u = new User();

        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setRole(mapRole(rs.getString("role")));
        u.setStatus((byte) rs.getInt("status"));
        u.setCreatedAt(rs.getTimestamp("created_at"));

        return u;
    }

    /**
     * Lấy tên role từ đối tượng User
     */
    private String getRoleName(User u) {
        return u.getRole() != null ? u.getRole().getName() : null;
    }

    /**
     * Map tên role (string) sang đối tượng Role
     */
    private Role mapRole(String roleName) {
        if (roleName == null || roleName.isEmpty()) {
            return null;
        }
        return new Role(0, roleName, null);
    }
}

