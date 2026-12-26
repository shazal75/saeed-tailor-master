package com.saeedtailor.master.model;

public class Payment {
    public long id;
    public long orderId;
    public long customerId;
    public String customerName;
    public String orderNo;
    public double amount;
    public String paymentDate;
    public String method;
    public String notes;

    public Payment() {}
}
