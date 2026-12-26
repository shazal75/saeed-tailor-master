package com.saeedtailor.master.model;

public class Order {
    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_STITCHING = "Stitching";
    public static final String STATUS_READY = "Ready";
    public static final String STATUS_DELIVERED = "Delivered";

    public static final String PAY_PAID = "Paid";
    public static final String PAY_UNPAID = "Unpaid";

    public long id;
    public long customerId;
    public long measurementId;
    public String orderNo;
    public String customerName;
    public String customerPhone;
    public String customerAddress;
    public String garmentType;
    public int quantity = 1;
    public double rate;
    public double totalBill;
    public double advancePayment;
    public double remainingAmount;
    public String paymentStatus; // Paid / Unpaid
    public String orderStatus;   // Pending / Stitching / Ready / Delivered
    public String orderDate;     // yyyy-MM-dd
    public String deliveryDate;  // yyyy-MM-dd
    public String notes;
    public String createdAt;

    public Order() {}

    public static String statusLabelUr(String status) {
        if (STATUS_PENDING.equals(status)) return "زیر التواء";
        if (STATUS_STITCHING.equals(status)) return "سلائی جاری";
        if (STATUS_READY.equals(status)) return "تیار";
        if (STATUS_DELIVERED.equals(status)) return "حوالہ کیا گیا";
        return "زیر التواء";
    }

    public static String payStatusLabelUr(String status) {
        return PAY_PAID.equals(status) ? "ادا شدہ" : "بقایا";
    }

    public static String nextStatus(String current) {
        if (STATUS_PENDING.equals(current)) return STATUS_STITCHING;
        if (STATUS_STITCHING.equals(current)) return STATUS_READY;
        if (STATUS_READY.equals(current)) return STATUS_DELIVERED;
        return STATUS_DELIVERED;
    }

    public void recalculate() {
        if (quantity < 1) quantity = 1;
        if (rate > 0 && totalBill <= 0) {
            totalBill = quantity * rate;
        }
        remainingAmount = Math.max(0, totalBill - advancePayment);
        paymentStatus = remainingAmount <= 0.01 && totalBill > 0 ? PAY_PAID : PAY_UNPAID;
    }
}
