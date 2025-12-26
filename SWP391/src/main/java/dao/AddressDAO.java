package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Address;
import utils.DBContext;

public class AddressDAO extends DBContext {

    /**
     * Lấy danh sách địa chỉ theo customer
     */
    public List<Address> findByCustomerId(long customerId) {
        return getAddressesByUserId(customerId, "CUSTOMER");
    }

    /**
     * Tạo địa chỉ mới và trả về ID
     */
    public long create(Address address) {
        Long id = createAddress(address);
        return id != null ? id : 0;
    }

    /**
     * Đặt địa chỉ làm mặc định cho customer
     */
    public void setDefault(long customerId, long addressId) {
        setDefaultAddress(customerId, "CUSTOMER", addressId);
    }

    /**
     * Lấy danh sách địa chỉ theo customer_id hoặc staff_id
     */
    public List<Address> getAddressesByUserId(Long userId, String userType) {
        List<Address> list = new ArrayList<>();
        
        if (conn == null) {
            System.err.println("ERROR: Database connection is null in AddressDAO.getAddressesByUserId");
            return list;
        }
        
        String sql;
        
        if ("CUSTOMER".equalsIgnoreCase(userType)) {
            sql = "SELECT * FROM addresses WHERE customer_id = ? ORDER BY is_default DESC, id DESC";
        } else {
            sql = "SELECT * FROM addresses WHERE staff_id = ? ORDER BY is_default DESC, id DESC";
        }

        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(extractAddress(rs));
            }
            
            rs.close();
            ps.close();
        } catch (Exception e) {
            System.err.println("ERROR in getAddressesByUserId - userId: " + userId + ", userType: " + userType);
            e.printStackTrace();
        }

        return list;
    }

    /**
     * Lấy địa chỉ theo ID
     */
    public Address getAddressById(Long id) {
        try {
            String sql = "SELECT * FROM addresses WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return extractAddress(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Tạo địa chỉ mới trong database và trả về ID
     */
    public Long createAddress(Address address) {
        try {
            String sql = "INSERT INTO addresses (customer_id, staff_id, receiver_name, receiver_phone, address_details, is_default) "
                    + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
            PreparedStatement ps = conn.prepareStatement(sql);

            if (address.getCustomerId() != null) {
                ps.setLong(1, address.getCustomerId());
                ps.setNull(2, java.sql.Types.BIGINT);
            } else {
                ps.setNull(1, java.sql.Types.BIGINT);
                ps.setLong(2, address.getStaffId());
            }

            ps.setString(3, address.getReceiverName());
            ps.setString(4, address.getReceiverPhone());
            ps.setString(5, address.getAddressDetails());
            ps.setInt(6, address.getIsDefault() != null && address.getIsDefault() ? 1 : 0);

            try {
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return rs.getLong("id");
                }
            } catch (SQLException e) {
                // Nếu không hỗ trợ RETURNING (MySQL/MSSQL), dùng cách khác
                ps.close();
                sql = "INSERT INTO addresses (customer_id, staff_id, receiver_name, receiver_phone, address_details, is_default) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);

                if (address.getCustomerId() != null) {
                    ps.setLong(1, address.getCustomerId());
                    ps.setNull(2, java.sql.Types.BIGINT);
                } else {
                    ps.setNull(1, java.sql.Types.BIGINT);
                    ps.setLong(2, address.getStaffId());
                }

                ps.setString(3, address.getReceiverName());
                ps.setString(4, address.getReceiverPhone());
                ps.setString(5, address.getAddressDetails());
                ps.setInt(6, address.getIsDefault() != null && address.getIsDefault() ? 1 : 0);

                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Cập nhật thông tin địa chỉ trong database
     */
    public boolean updateAddress(Address address) {
        try {
            String sql = "UPDATE addresses SET receiver_name=?, receiver_phone=?, address_details=?, is_default=? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, address.getReceiverName());
            ps.setString(2, address.getReceiverPhone());
            ps.setString(3, address.getAddressDetails());
            ps.setInt(4, address.getIsDefault() != null && address.getIsDefault() ? 1 : 0);
            ps.setLong(5, address.getId());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Xóa địa chỉ khỏi database
     */
    public boolean deleteAddress(Long id) {
        try {
            String sql = "DELETE FROM addresses WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Đặt địa chỉ mặc định (bỏ default của các địa chỉ khác)
    public boolean setDefaultAddress(Long userId, String userType, Long addressId) {
        try {
            conn.setAutoCommit(false);

            // Bỏ default của tất cả địa chỉ của user này
            String sql1;
            if ("CUSTOMER".equalsIgnoreCase(userType)) {
                sql1 = "UPDATE addresses SET is_default = 0 WHERE customer_id = ?";
            } else {
                sql1 = "UPDATE addresses SET is_default = 0 WHERE staff_id = ?";
            }
            PreparedStatement ps1 = conn.prepareStatement(sql1);
            ps1.setLong(1, userId);
            ps1.executeUpdate();

            // Đặt địa chỉ này làm default
            String sql2 = "UPDATE addresses SET is_default = 1 WHERE id = ? AND customer_id = ?";
            PreparedStatement ps2 = conn.prepareStatement(sql2);
            ps2.setLong(1, addressId);
            ps2.setLong(2, userId);
            int updated = ps2.executeUpdate();
            
            // Kiểm tra địa chỉ có tồn tại và thuộc user này không
            if (updated == 0) {
                throw new SQLException("Address not found or does not belong to this customer");
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    /**
     * Map dữ liệu từ ResultSet sang đối tượng Address
     */
    private Address extractAddress(ResultSet rs) throws SQLException {
        Address address = new Address();
        address.setId(rs.getLong("id"));
        
        Long customerId = rs.getLong("customer_id");
        if (!rs.wasNull()) {
            address.setCustomerId(customerId);
        } else {
            address.setCustomerId(null);
        }
        
        Long staffId = rs.getLong("staff_id");
        if (!rs.wasNull()) {
            address.setStaffId(staffId);
        } else {
            address.setStaffId(null);
        }
        
        address.setReceiverName(rs.getString("receiver_name"));
        address.setReceiverPhone(rs.getString("receiver_phone"));
        address.setAddressDetails(rs.getString("address_details"));
        
        int isDefaultInt = rs.getInt("is_default");
        address.setIsDefault(isDefaultInt == 1);
        
        return address;
    }
}