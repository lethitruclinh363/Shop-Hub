package service;

import java.util.List;

import dao.AddressDAO;
import model.Address;

public class AddressService {
    private AddressDAO dao = new AddressDAO();
    
    public List<Address> getAddressesByUserId(Long userId, String userType) {
        return dao.getAddressesByUserId(userId, userType);
    }
    
    public List<Address> findByCustomerId(long customerId) {
        return dao.findByCustomerId(customerId);
    }
    
    /**
     * Validate dữ liệu khi tạo address mới
     * @return null nếu hợp lệ, chuỗi thông báo lỗi nếu không hợp lệ
     */
    public String validateCreate(Address address) {
        // Validate Receiver Name: không được để trống, chỉ cho phép chữ cái và khoảng trắng
        if (address.getReceiverName() == null || address.getReceiverName().trim().isEmpty()) {
            return "Receiver name is required.";
        }
        
        String receiverName = address.getReceiverName().trim();
        if (!receiverName.matches("^[a-zA-ZÀ-ỹ\\s]+$")) {
            return "Receiver name may only include letters and spaces.";
        }

        // Validate Receiver Phone: không được để trống, phải là 10 số bắt đầu bằng 0
        if (address.getReceiverPhone() == null || address.getReceiverPhone().trim().isEmpty()) {
            return "Phone number is required.";
        }
        
        String receiverPhone = address.getReceiverPhone().trim();
        // Kiểm tra chỉ chứa số
        if (!receiverPhone.matches("^\\d+$")) {
            return "Phone number must contain digits only.";
        }
        // Kiểm tra format: 10 số bắt đầu bằng 0
        if (!receiverPhone.matches("^0[0-9]{9}$")) {
            return "Phone number must be 10 digits and start with 0.";
        }

        // Validate Address Details: không được để trống
        if (address.getAddressDetails() == null || address.getAddressDetails().trim().isEmpty()) {
            return "Detailed address is required.";
        }

        return null;
    }
    
    /**
     * Validate dữ liệu khi cập nhật address
     * @return null nếu hợp lệ, chuỗi thông báo lỗi nếu không hợp lệ
     */
    public String validateUpdate(Address address) {
        // Validate Receiver Name: không được để trống, chỉ cho phép chữ cái và khoảng trắng
        if (address.getReceiverName() == null || address.getReceiverName().trim().isEmpty()) {
            return "Receiver name is required.";
        }
        
        String receiverName = address.getReceiverName().trim();
        if (!receiverName.matches("^[a-zA-ZÀ-ỹ\\s]+$")) {
            return "Receiver name may only include letters and spaces.";
        }

        // Validate Receiver Phone: không được để trống, phải là 10 số bắt đầu bằng 0
        if (address.getReceiverPhone() == null || address.getReceiverPhone().trim().isEmpty()) {
            return "Phone number is required.";
        }
        
        String receiverPhone = address.getReceiverPhone().trim();
        // Kiểm tra chỉ chứa số
        if (!receiverPhone.matches("^\\d+$")) {
            return "Phone number must contain digits only.";
        }
        // Kiểm tra format: 10 số bắt đầu bằng 0
        if (!receiverPhone.matches("^0[0-9]{9}$")) {
            return "Phone number must be 10 digits and start with 0.";
        }

        // Validate Address Details: không được để trống
        if (address.getAddressDetails() == null || address.getAddressDetails().trim().isEmpty()) {
            return "Detailed address is required.";
        }

        return null;
    }
    
    /**
     * Tạo address mới: validate và lưu vào database
     * @return ID của address mới tạo nếu thành công, -1 nếu thất bại
     */
    public long create(Address address) {
        String error = validateCreate(address);
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        return dao.create(address);
    }
    
    /**
     * Cập nhật address: validate và lưu vào database
     * @return true nếu thành công, false nếu thất bại
     */
    public boolean update(Address address) {
        String error = validateUpdate(address);
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        return dao.updateAddress(address);
    }
    
    public void setDefault(long customerId, long addressId) {
        dao.setDefault(customerId, addressId);
    }
    
    public boolean delete(long addressId) {
        return dao.deleteAddress(addressId);
    }
}
