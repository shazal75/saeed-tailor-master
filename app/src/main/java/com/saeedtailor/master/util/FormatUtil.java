package com.saeedtailor.master.util;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class FormatUtil {
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0");

    public static String money(double amount, String currency) {
        return MONEY.format(Math.round(amount)) + " " + currency;
    }

    public static String moneyPlain(double amount) {
        return MONEY.format(Math.round(amount));
    }

    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String currentMonth() {
        return new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date());
    }

    public static String addDays(int days) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, days);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }

    public static String nowStamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
    }

    public static String safe(String s) {
        return s == null ? "" : s.trim();
    }

    public static double parseDouble(String s) {
        if (s == null) return 0;
        String cleaned = s.replaceAll("[^0-9.]", "");
        if (cleaned.isEmpty()) return 0;
        try {
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static int parseInt(String s, int def) {
        if (s == null) return def;
        String cleaned = s.replaceAll("[^0-9]", "");
        if (cleaned.isEmpty()) return def;
        try {
            return Math.max(1, Integer.parseInt(cleaned));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public static String normalizePkPhone(String phone) {
        if (phone == null) return "";
        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.startsWith("0092")) digits = digits.substring(2);
        if (digits.startsWith("0") && digits.length() >= 10) {
            digits = "92" + digits.substring(1);
        }
        return digits;
    }
}
