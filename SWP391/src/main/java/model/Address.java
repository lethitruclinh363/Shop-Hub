package model;

public class Address {
    private Long id;
    private Long customerId;
    private Long staffId;
    private String receiverName;
    private String receiverPhone;
    private String addressDetails;
    private Boolean isDefault;

    public Address() {
    }

    public Address(Long id, Long customerId, Long staffId, String receiverName, String receiverPhone, String addressDetails, Boolean isDefault) {
        this.id = id;
        this.customerId = customerId;
        this.staffId = staffId;
        this.receiverName = receiverName;
        this.receiverPhone = receiverPhone;
        this.addressDetails = addressDetails;
        this.isDefault = isDefault;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    public String getAddressDetails() {
        return addressDetails;
    }

    public void setAddressDetails(String addressDetails) {
        this.addressDetails = addressDetails;
    }

    public Boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }
}
