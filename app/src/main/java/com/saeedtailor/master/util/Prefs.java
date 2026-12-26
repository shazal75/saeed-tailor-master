package com.saeedtailor.master.util;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String PREF = "saeed_tailor_prefs";

    public static final String KEY_SHOW_DELETE = "show_delete_buttons";
    public static final String KEY_SHOP_NAME_UR = "shop_name_ur";
    public static final String KEY_SHOP_NAME_EN = "shop_name_en";
    public static final String KEY_LOCATION_UR = "location_ur";
    public static final String KEY_LOCATION_EN = "location_en";
    public static final String KEY_PHONE_1 = "phone_1";
    public static final String KEY_PHONE_2 = "phone_2";
    public static final String KEY_CURRENCY = "currency";
    public static final String KEY_SIZE_CHART_PATH = "custom_size_chart_path";

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public static boolean showDeleteButtons(Context c) {
        return sp(c).getBoolean(KEY_SHOW_DELETE, true);
    }

    public static void setShowDeleteButtons(Context c, boolean show) {
        sp(c).edit().putBoolean(KEY_SHOW_DELETE, show).apply();
    }

    public static String getShopNameUr(Context c) {
        return sp(c).getString(KEY_SHOP_NAME_UR, "سعید ٹیلر ماسٹر");
    }

    public static String getShopNameEn(Context c) {
        return sp(c).getString(KEY_SHOP_NAME_EN, "Saeed Tailor Master");
    }

    public static String getLocationUr(Context c) {
        return sp(c).getString(KEY_LOCATION_UR, "نیو آبادی رسول پور");
    }

    public static String getLocationEn(Context c) {
        return sp(c).getString(KEY_LOCATION_EN, "New Abadi Rasool Pur");
    }

    public static String getPhone1(Context c) {
        return sp(c).getString(KEY_PHONE_1, "0345-4801441");
    }

    public static String getPhone2(Context c) {
        return sp(c).getString(KEY_PHONE_2, "0316-3957826");
    }

    public static String getCurrency(Context c) {
        return sp(c).getString(KEY_CURRENCY, "روپے");
    }

    public static void saveShopInfo(Context c, String nameUr, String nameEn, String locUr, String locEn, String p1, String p2, String currency) {
        sp(c).edit()
                .putString(KEY_SHOP_NAME_UR, nameUr)
                .putString(KEY_SHOP_NAME_EN, nameEn)
                .putString(KEY_LOCATION_UR, locUr)
                .putString(KEY_LOCATION_EN, locEn)
                .putString(KEY_PHONE_1, p1)
                .putString(KEY_PHONE_2, p2)
                .putString(KEY_CURRENCY, currency)
                .apply();
    }

    public static String getCustomSizeChartPath(Context c) {
        return sp(c).getString(KEY_SIZE_CHART_PATH, null);
    }

    public static void setCustomSizeChartPath(Context c, String path) {
        if (path == null) {
            sp(c).edit().remove(KEY_SIZE_CHART_PATH).apply();
        } else {
            sp(c).edit().putString(KEY_SIZE_CHART_PATH, path).apply();
        }
    }
}
