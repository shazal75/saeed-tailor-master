package com.saeedtailor.master.model;

public class Customer {
    public long id;
    public String name;
    public String phone;
    public String address;
    public String notes;
    public String createdAt;

    // Aggregated stats for display
    public int orderCount;
    public double totalBalance;
    public int measurementCount;

    public Customer() {}

    public Customer(String name, String phone, String address, String notes) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.notes = notes;
    }

    @Override
    public String toString() {
        return name + (phone != null && !phone.isEmpty() ? " (" + phone + ")" : "");
    }
}
