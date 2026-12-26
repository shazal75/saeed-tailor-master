package com.saeedtailor.master.ui;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.saeedtailor.master.R;
import com.saeedtailor.master.TailorApp;
import com.saeedtailor.master.model.Order;

import java.util.Calendar;
import java.util.Locale;

public class UiKit {

    public static int dp(Context ctx, float dp) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }

    public static int color(Context ctx, int resId) {
        return ctx.getResources().getColor(resId, ctx.getTheme());
    }

    public static GradientDrawable roundBg(int fillColor, int strokeColor, float strokeDp, float radiusDp, Context ctx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fillColor);
        d.setCornerRadius(dp(ctx, radiusDp));
        if (strokeDp > 0) d.setStroke(dp(ctx, strokeDp), strokeColor);
        return d;
    }

    public static GradientDrawable gradientBg(int startColor, int endColor, float radiusDp, Context ctx) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{startColor, endColor});
        d.setCornerRadius(dp(ctx, radiusDp));
        return d;
    }

    public static TextView text(Context ctx, String str, float sp, int color, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(str);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        tv.setTypeface(bold ? TailorApp.naskhBold : TailorApp.naskhRegular);
        tv.setTextDirection(View.TEXT_DIRECTION_RTL);
        tv.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        return tv;
    }

    public static TextView nastaliq(Context ctx, String str, float sp, int color, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(str);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        tv.setTypeface(bold ? TailorApp.nastaliqBold : TailorApp.nastaliqRegular);
        tv.setTextDirection(View.TEXT_DIRECTION_RTL);
        tv.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        tv.setIncludeFontPadding(true);
        return tv;
    }

    public static TextView pill(Context ctx, String label, int textColor, int bgColor) {
        TextView tv = text(ctx, label, 11.5f, textColor, true);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(ctx, 10), dp(ctx, 4), dp(ctx, 10), dp(ctx, 4));
        tv.setBackground(roundBg(bgColor, 0, 0, 99, ctx));
        return tv;
    }

    public static LinearLayout card(Context ctx) {
        LinearLayout ll = new LinearLayout(ctx);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setBackground(roundBg(color(ctx, R.color.surface), color(ctx, R.color.border), 1f, 14, ctx));
        ll.setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12));
        ll.setElevation(dp(ctx, 2));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(ctx, 10);
        ll.setLayoutParams(lp);
        return ll;
    }

    public static LinearLayout row(Context ctx) {
        LinearLayout ll = new LinearLayout(ctx);
        ll.setOrientation(LinearLayout.HORIZONTAL);
        ll.setGravity(Gravity.CENTER_VERTICAL);
        ll.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return ll;
    }

    public static Button actionBtn(Context ctx, String label, int bgColor, int textColor) {
        Button b = new Button(ctx);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        b.setTextColor(textColor);
        b.setTypeface(TailorApp.naskhBold);
        b.setBackground(roundBg(bgColor, 0, 0, 10, ctx));
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(dp(ctx, 10), dp(ctx, 7), dp(ctx, 10), dp(ctx, 7));
        b.setStateListAnimator(null);
        return b;
    }

    public static Button outlineBtn(Context ctx, String label, int strokeColor, int textColor) {
        Button b = new Button(ctx);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        b.setTextColor(textColor);
        b.setTypeface(TailorApp.naskhBold);
        b.setBackground(roundBg(Color.WHITE, strokeColor, 1.2f, 10, ctx));
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
        b.setStateListAnimator(null);
        return b;
    }

    public static EditText inputField(Context ctx, String hint, String value, int inputType) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        if (value != null) et.setText(value);
        et.setInputType(inputType);
        et.setTypeface(TailorApp.naskhRegular);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        et.setTextColor(color(ctx, R.color.text_primary));
        et.setHintTextColor(color(ctx, R.color.text_secondary));
        et.setPadding(dp(ctx, 12), dp(ctx, 10), dp(ctx, 12), dp(ctx, 10));
        et.setBackground(roundBg(Color.WHITE, color(ctx, R.color.border), 1.2f, 10, ctx));
        et.setTextDirection(inputType == InputType.TYPE_CLASS_PHONE ? View.TEXT_DIRECTION_LTR : View.TEXT_DIRECTION_RTL);
        et.setGravity(inputType == InputType.TYPE_CLASS_PHONE ? Gravity.LEFT : Gravity.RIGHT);
        return et;
    }

    public static LinearLayout labeledInput(Context ctx, String label, EditText et) {
        LinearLayout wrap = new LinearLayout(ctx);
        wrap.setOrientation(LinearLayout.VERTICAL);
        TextView tv = text(ctx, label, 12.5f, color(ctx, R.color.primary_dark), true);
        tv.setPadding(0, dp(ctx, 6), 0, dp(ctx, 3));
        wrap.addView(tv);
        wrap.addView(et, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return wrap;
    }

    public static void space(LinearLayout parent, Context ctx, float dpHeight) {
        View v = new View(ctx);
        parent.addView(v, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, dpHeight)));
    }

    public static void hSpace(LinearLayout parent, Context ctx, float dpWidth) {
        View v = new View(ctx);
        parent.addView(v, new LinearLayout.LayoutParams(dp(ctx, dpWidth), 1));
    }

    public static void confirmDelete(Context ctx, String itemLabel, Runnable onConfirm) {
        AlertDialog d = new AlertDialog.Builder(ctx, R.style.TailorDialog)
                .setTitle("حذف کرنے کی تصدیق")
                .setMessage("کیا آپ واقعی «" + itemLabel + "» کو حذف کرنا چاہتے ہیں؟ یہ عمل واپس نہیں ہو سکے گا۔")
                .setPositiveButton("جی ہاں، حذف کریں", (dialog, which) -> onConfirm.run())
                .setNegativeButton("منسوخ", null)
                .show();
        Button pos = d.getButton(AlertDialog.BUTTON_POSITIVE);
        if (pos != null) pos.setTextColor(color(ctx, R.color.danger));
    }

    public static int statusTextColor(Context ctx, String status) {
        if (Order.STATUS_PENDING.equals(status)) return color(ctx, R.color.status_pending);
        if (Order.STATUS_STITCHING.equals(status)) return color(ctx, R.color.status_stitching);
        if (Order.STATUS_READY.equals(status)) return color(ctx, R.color.status_ready);
        return color(ctx, R.color.status_delivered);
    }

    public static int statusBgColor(Context ctx, String status) {
        if (Order.STATUS_PENDING.equals(status)) return color(ctx, R.color.status_pending_bg);
        if (Order.STATUS_STITCHING.equals(status)) return color(ctx, R.color.status_stitching_bg);
        if (Order.STATUS_READY.equals(status)) return color(ctx, R.color.status_ready_bg);
        return color(ctx, R.color.status_delivered_bg);
    }

    public static void pickDate(Context ctx, String initialYmd, OnDateSelected cb) {
        Calendar cal = Calendar.getInstance();
        try {
            if (initialYmd != null && initialYmd.matches("\\d{4}-\\d{2}-\\d{2}")) {
                String[] parts = initialYmd.split("-");
                cal.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
            }
        } catch (Exception ignored) {}
        new DatePickerDialog(ctx, (view, y, m, d) -> {
            cb.onSelected(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    public interface OnDateSelected {
        void onSelected(String ymd);
    }

    public static View emptyState(Context ctx, String emoji, String title, String subtitle) {
        LinearLayout ll = new LinearLayout(ctx);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setGravity(Gravity.CENTER);
        ll.setPadding(dp(ctx, 24), dp(ctx, 40), dp(ctx, 24), dp(ctx, 40));
        TextView em = text(ctx, emoji, 40, color(ctx, R.color.text_secondary), false);
        em.setGravity(Gravity.CENTER);
        TextView t = text(ctx, title, 16, color(ctx, R.color.text_primary), true);
        t.setGravity(Gravity.CENTER);
        TextView s = text(ctx, subtitle, 13, color(ctx, R.color.text_secondary), false);
        s.setGravity(Gravity.CENTER);
        ll.addView(em);
        space(ll, ctx, 8);
        ll.addView(t);
        space(ll, ctx, 4);
        ll.addView(s);
        return ll;
    }
}
