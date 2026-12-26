package com.saeedtailor.master.model;

public class Measurement {
    public long id;
    public long customerId;
    public String name;           // نام
    public String phone;          // موبائل نمبر
    public String address;        // پتہ
    public String garmentType;    // کپڑے کی قسم
    public String length;         // لمبائی
    public String shoulder;       // کندھا
    public String chest;          // سینہ
    public String sleeve;         // آستین
    public String collar;         // کالر
    public String shalwarLength;  // شلوار لمبائی
    public String pancha;         // پائنچہ
    public String otherNotes;     // دیگر پیمائش
    public String createdAt;
    public String updatedAt;

    public Measurement() {}

    @Override
    public String toString() {
        return name + " — " + (garmentType != null ? garmentType : "");
    }
}
