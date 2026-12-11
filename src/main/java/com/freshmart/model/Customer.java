package com.freshmart.model;

import java.util.Objects;

// customer account with registration details
public class Customer extends User {

    private final String nic;
    private String contactNumber;
    private String deliveryAddress;

    // create customer
    public Customer(String id, String fullName, String email, String passwordHash,
                    String nic, String contactNumber, String deliveryAddress) {
        super(id, fullName, email, passwordHash);
        this.nic = Objects.requireNonNull(nic, "nic");
        setContactNumber(contactNumber);
        setDeliveryAddress(deliveryAddress);
    }

    // customer role
    @Override
    public Role getRole() {
        return Role.CUSTOMER;
    }

    // customer getters
    public String getNic() {
        return nic;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    // update contact number
    public void setContactNumber(String number) {
        this.contactNumber = Objects.requireNonNull(number, "contactNumber");
    }

    // update delivery address
    public void setDeliveryAddress(String address) {
        this.deliveryAddress = Objects.requireNonNull(address, "deliveryAddress");
    }
}
