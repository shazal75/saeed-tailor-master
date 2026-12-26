package com.saeedtailor.master;

import android.app.Application;
import android.graphics.Typeface;

public class TailorApp extends Application {
    public static Typeface naskhRegular;
    public static Typeface naskhBold;
    public static Typeface nastaliqRegular;
    public static Typeface nastaliqBold;

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            naskhRegular = Typeface.createFromAsset(getAssets(), "fonts/noto_naskh_arabic_400.ttf");
            naskhBold = Typeface.createFromAsset(getAssets(), "fonts/noto_naskh_arabic_700.ttf");
            nastaliqRegular = Typeface.createFromAsset(getAssets(), "fonts/noto_nastaliq_urdu_400.ttf");
            nastaliqBold = Typeface.createFromAsset(getAssets(), "fonts/noto_nastaliq_urdu_700.ttf");
        } catch (Exception e) {
            naskhRegular = Typeface.DEFAULT;
            naskhBold = Typeface.DEFAULT_BOLD;
            nastaliqRegular = Typeface.DEFAULT;
            nastaliqBold = Typeface.DEFAULT_BOLD;
        }
    }
}
