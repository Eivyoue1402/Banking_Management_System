package banking.model;

import banking.exception.BankOperationException;

/**
 * Represents a bank customer who owns one or more bank accounts.
 * Demonstrates encapsulation with private fields and validated setters.
 */
public class Customer {
    private final String customerId;
    private String fullName;
    private String phoneNumber;
    private String email;
    private String address;

    public Customer(String customerId, String fullName, String phoneNumber, String email, String address)
            throws BankOperationException {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new BankOperationException("Customer ID cannot be empty.");
        }
        this.customerId = customerId.trim();
        setFullName(fullName);
        setPhoneNumber(phoneNumber);
        setEmail(email);
        setAddress(address);
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) throws BankOperationException {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new BankOperationException("Customer full name cannot be empty.");
        }
        this.fullName = fullName.trim();
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) throws BankOperationException {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new BankOperationException("Phone number cannot be empty.");
        }
        this.phoneNumber = phoneNumber.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = (email == null) ? "" : email.trim();
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = (address == null) ? "" : address.trim();
    }

    @Override
    public String toString() {
        return fullName + " (" + customerId + ")";
    }
}
