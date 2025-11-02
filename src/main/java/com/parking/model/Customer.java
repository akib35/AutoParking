package com.parking.model;

// This class represents a customer who wants to park their car
public class Customer {
    private VehicleType vehicleType;      // What type of car they drive
    private CustomerType customerType;    // What kind of customer they are (regular, VIP, handicapped)
    private Integer preferredLevel;       // Which floor they prefer to park on (can be null)

    // Constructor to create a new Customer
    public Customer(VehicleType vehicleType, CustomerType customerType, Integer preferredLevel) {
        this.vehicleType = vehicleType;
        this.customerType = customerType;
        this.preferredLevel = preferredLevel;
    }

    // Getters and setters (methods to get and set the values)
    public VehicleType getVehicleType() { return vehicleType; }
    public void setVehicleType(VehicleType vehicleType) { this.vehicleType = vehicleType; }

    public CustomerType getCustomerType() { return customerType; }
    public void setCustomerType(CustomerType customerType) { this.customerType = customerType; }

    public Integer getPreferredLevel() { return preferredLevel; }
    public void setPreferredLevel(Integer preferredLevel) { this.preferredLevel = preferredLevel; }

    // Enum for different types of vehicles
    public enum VehicleType {
        COMPACT,    // Small cars
        STANDARD,   // Normal cars
        SUV         // Large SUVs
    }

    // Enum for different types of customers
    public enum CustomerType {
        REGULAR,    // Normal customers
        VIP,        // Important customers who get priority
        HANDICAPPED // Customers with special needs
    }
}
