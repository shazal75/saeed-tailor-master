package com.saeedtailor.master.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.saeedtailor.master.R;
import com.saeedtailor.master.TailorApp;
import com.saeedtailor.master.data.DatabaseHelper;
import com.saeedtailor.master.model.Customer;
import com.saeedtailor.master.model.Measurement;
import com.saeedtailor.master.model.Order;
import com.saeedtailor.master.util.FormatUtil;
import com.saeedtailor.master.util.PdfInvoiceUtil;
import com.saeedtailor.master.util.Prefs;
import com.saeedtailor.master.util.ShareUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FormsHelper {

    public static final String[] GARMENT_TYPES = {
            "شلوار قمیض", "کرتا پاجامہ", "واسکٹ", "پینٹ کوٹ", "شروانی", "بچوں کا سوٹ", "دیگر"
    };

    public static final String[] PAY_METHODS = {
            "نقد", "ایزی پیسہ", "جاز کیش", "بینک ٹرانسفر"
    };

    public static final String[] STATUS_CODES = {
            Order.STATUS_PENDING, Order.STATUS_STITCHING, Order.STATUS_READY, Order.STATUS_DELIVERED
    };

    public static final String[] STATUS_LABELS_UR = {
            "زیر التواء (Pending)", "سلائی جاری (Stitching)", "تیار (Ready)", "حوالہ کیا گیا (Delivered)"
    };

    public static void showCustomerDialog(Context ctx, Customer existing, Runnable onSaved) {
        DatabaseHelper db = DatabaseHelper.getInstance(ctx);
        boolean isEdit = existing != null;

        ScrollView sv = new ScrollView(ctx);
        LinearLayout form = new LinearLayout(ctx);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(UiKit.dp(ctx, 18), UiKit.dp(ctx, 10), UiKit.dp(ctx, 18), UiKit.dp(ctx, 10));
        form.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        sv.addView(form);

        EditText etName = UiKit.inputField(ctx, "کسٹمر کا نام لکھیں", isEdit ? existing.name : "", InputType.TYPE_CLASS_TEXT);
        EditText etPhone = UiKit.inputField(ctx, "03XX-XXXXXXX", isEdit ? existing.phone : "", InputType.TYPE_CLASS_PHONE);
        EditText etAddr = UiKit.inputField(ctx, "محلہ / گاؤں / پتہ", isEdit ? existing.address : "", InputType.TYPE_CLASS_TEXT);
        EditText etNotes = UiKit.inputField(ctx, "اضافی نوٹ (اختیاری)", isEdit ? existing.notes : "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        etNotes.setMinLines(2);

        form.addView(UiKit.labeledInput(ctx, "نام *", etName));
        form.addView(UiKit.labeledInput(ctx, "موبائل نمبر", etPhone));
        form.addView(UiKit.labeledInput(ctx, "پتہ", etAddr));
        form.addView(UiKit.labeledInput(ctx, "نوٹس", etNotes));

        AlertDialog dialog = new AlertDialog.Builder(ctx, R.style.TailorDialog)
                .setTitle(isEdit ? "کسٹمر کی ترمیم کریں" : "نیا کسٹمر شامل کریں")
                .setView(sv)
                .setPositiveButton("محفوظ کریں", null)
                .setNegativeButton("منسوخ", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button saveBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            saveBtn.setTypeface(TailorApp.naskhBold);
            saveBtn.setTextColor(UiKit.color(ctx, R.color.primary));
            saveBtn.setOnClickListener(v -> {
                String name = FormatUtil.safe(etName.getText().toString());
                if (name.isEmpty()) {
                    etName.setError("نام لکھنا ضروری ہے");
                    return;
                }
                Customer c = isEdit ? existing : new Customer();
                c.name = name;
                c.phone = FormatUtil.safe(etPhone.getText().toString());
                c.address = FormatUtil.safe(etAddr.getText().toString());
                c.notes = FormatUtil.safe(etNotes.getText().toString());
                db.saveCustomer(c);
                Toast.makeText(ctx, isEdit ? "کسٹمر اپڈیٹ ہو گیا" : "نیا کسٹمر شامل ہو گیا", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                if (onSaved != null) onSaved.run();
            });
        });
        dialog.show();
    }

    public static void showCustomerHistoryDialog(Context ctx, Customer c, Runnable onChanged) {
        DatabaseHelper db = DatabaseHelper.getInstance(ctx);
        String cur = Prefs.getCurrency(ctx);
        List<Order> orders = db.getOrders("", "All", "All", c.id);
        List<Measurement> measures = db.getMeasurements("", c.id);

        ScrollView sv = new ScrollView(ctx);
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(UiKit.dp(ctx, 16), UiKit.dp(ctx, 12), UiKit.dp(ctx, 16), UiKit.dp(ctx, 12));
        box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        sv.addView(box);

        // Info summary
        LinearLayout info = UiKit.card(ctx);
        info.setBackground(UiKit.roundBg(UiKit.color(ctx, R.color.primary_light), UiKit.color(ctx, R.color.primary), 1f, 12, ctx));
        info.addView(UiKit.text(ctx, "نام: " + c.name, 15, UiKit.color(ctx, R.color.primary_dark), true));
        if (c.phone != null && !c.phone.isEmpty())
            info.addView(UiKit.text(ctx, "موبائل: " + c.phone, 13.5f, UiKit.color(ctx, R.color.text_primary), false));
        if (c.address != null && !c.address.isEmpty())
            info.addView(UiKit.text(ctx, "پتہ: " + c.address, 13.5f, UiKit.color(ctx, R.color.text_primary), false));
        info.addView(UiKit.text(ctx, "کل آرڈرز: " + orders.size() + "   |   پیمائش: " + measures.size() + "   |   بقایا: " + FormatUtil.money(c.totalBalance, cur),
                12.5f, UiKit.color(ctx, R.color.primary_dark), true));
        box.addView(info);

        // Quick action row
        LinearLayout quick = UiKit.row(ctx);
        Button btnCall = UiKit.actionBtn(ctx, "📞 کال", UiKit.color(ctx, R.color.primary), UiKit.color(ctx, R.color.text_white));
        Button btnWa = UiKit.actionBtn(ctx, "واٹس ایپ", UiKit.color(ctx, R.color.whatsapp), UiKit.color(ctx, R.color.text_white));
        Button btnSms = UiKit.actionBtn(ctx, "SMS", UiKit.color(ctx, R.color.sms), UiKit.color(ctx, R.color.text_white));
        btnCall.setOnClickListener(v -> ShareUtil.dialPhone(ctx, c.phone));
        btnWa.setOnClickListener(v -> ShareUtil.shareWhatsApp(ctx, c.phone, buildCustomerSummaryText(ctx, c, orders)));
        btnSms.setOnClickListener(v -> ShareUtil.shareSms(ctx, c.phone, buildCustomerSummaryText(ctx, c, orders)));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        blp.setMarginEnd(UiKit.dp(ctx, 6));
        quick.addView(btnCall, blp);
        LinearLayout.LayoutParams blp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        blp2.setMarginEnd(UiKit.dp(ctx, 6));
        quick.addView(btnWa, blp2);
        quick.addView(btnSms, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(quick);
        UiKit.space(box, ctx, 12);

        // Orders History
        box.addView(UiKit.text(ctx, "آرڈر ہسٹری (" + orders.size() + ")", 14.5f, UiKit.color(ctx, R.color.primary_dark), true));
        UiKit.space(box, ctx, 6);
        if (orders.isEmpty()) {
            box.addView(UiKit.text(ctx, "ابھی کوئی آرڈر درج نہیں ہے۔", 13, UiKit.color(ctx, R.color.text_secondary), false));
        } else {
            for (Order o : orders) {
                LinearLayout oc = UiKit.card(ctx);
                LinearLayout top = UiKit.row(ctx);
                top.addView(UiKit.text(ctx, o.orderNo + " • " + o.garmentType + " (" + o.quantity + ")", 13.5f, UiKit.color(ctx, R.color.text_primary), true),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                top.addView(UiKit.pill(ctx, Order.statusLabelUr(o.orderStatus), UiKit.statusTextColor(ctx, o.orderStatus), UiKit.statusBgColor(ctx, o.orderStatus)));
                oc.addView(top);
                oc.addView(UiKit.text(ctx, "تاریخ: " + o.orderDate + "  |  ڈیلیوری: " + o.deliveryDate, 12, UiKit.color(ctx, R.color.text_secondary), false));
                oc.addView(UiKit.text(ctx, "بل: " + FormatUtil.money(o.totalBill, cur) + "  |  وصول: " + FormatUtil.money(o.advancePayment, cur) + "  |  بقایا: " + FormatUtil.money(o.remainingAmount, cur),
                        12, UiKit.color(ctx, o.remainingAmount > 0 ? R.color.unpaid : R.color.paid), true));
                box.addView(oc);
            }
        }

        UiKit.space(box, ctx, 10);
        // Measurements History
        box.addView(UiKit.text(ctx, "محفوظ پیمائش (" + measures.size() + ")", 14.5f, UiKit.color(ctx, R.color.primary_dark), true));
        UiKit.space(box, ctx, 6);
        if (measures.isEmpty()) {
            box.addView(UiKit.text(ctx, "ابھی کوئی پیمائش درج نہیں ہے۔", 13, UiKit.color(ctx, R.color.text_secondary), false));
        } else {
            for (Measurement m : measures) {
                LinearLayout mc = UiKit.card(ctx);
                mc.addView(UiKit.text(ctx, "📏 " + m.garmentType + " (" + m.updatedAt + ")", 13.5f, UiKit.color(ctx, R.color.primary), true));
                mc.addView(UiKit.text(ctx,
                        "لمبائی: " + dash(m.length) + "  |  کندھا: " + dash(m.shoulder) + "  |  سینہ: " + dash(m.chest) + "  |  آستین: " + dash(m.sleeve) +
                        "\nکالر: " + dash(m.collar) + "  |  شلوار: " + dash(m.shalwarLength) + "  |  پائنچہ: " + dash(m.pancha),
                        12.5f, UiKit.color(ctx, R.color.text_primary), false));
                if (m.otherNotes != null && !m.otherNotes.isEmpty()) {
                    mc.addView(UiKit.text(ctx, "دیگر: " + m.otherNotes, 12, UiKit.color(ctx, R.color.text_secondary), false));
                }
                box.addView(mc);
            }
        }

        new AlertDialog.Builder(ctx, R.style.TailorDialog)
                .setTitle("کسٹمر ریکارڈ اور ہسٹری")
                .setView(sv)
                .setPositiveButton("بند کریں", null)
                .show();
    }

    public static void showMeasurementDialog(Context ctx, Measurement existing, Customer prefillCustomer, Runnable onSaved) {
        DatabaseHelper db = DatabaseHelper.getInstance(ctx);
        boolean isEdit = existing != null;

        ScrollView sv = new ScrollView(ctx);
        LinearLayout form = new LinearLayout(ctx);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(UiKit.dp(ctx, 18), UiKit.dp(ctx, 10), UiKit.dp(ctx, 18), UiKit.dp(ctx, 10));
        form.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        sv.addView(form);

        // Quick Size Chart Reference button
        Button chartBtn = UiKit.outlineBtn(ctx, "📷 سائز چارٹ دیکھیں (ریفرنس)", UiKit.color(ctx, R.color.accent_dark), UiKit.color(ctx, R.color.accent_dark));
        chartBtn.setOnClickListener(v -> showSizeChartPopup(ctx));
        form.addView(chartBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        UiKit.space(form, ctx, 6);

        String defName = isEdit ? existing.name : (prefillCustomer != null ? prefillCustomer.name : "");
        String defPhone = isEdit ? existing.phone : (prefillCustomer != null ? prefillCustomer.phone : "");
        String defAddr = isEdit ? existing.address : (prefillCustomer != null ? prefillCustomer.address : "");

        EditText etName = UiKit.inputField(ctx, "نام لکھیں", defName, InputType.TYPE_CLASS_TEXT);
        EditText etPhone = UiKit.inputField(ctx, "03XX-XXXXXXX", defPhone, InputType.TYPE_CLASS_PHONE);
        EditText etAddr = UiKit.inputField(ctx, "پتہ لکھیں", defAddr, InputType.TYPE_CLASS_TEXT);

        form.addView(UiKit.labeledInput(ctx, "نام *", etName));
        form.addView(UiKit.labeledInput(ctx, "موبائل نمبر", etPhone));
        form.addView(UiKit.labeledInput(ctx, "پتہ", etAddr));

        // Garment type spinner
        TextView gLabel = UiKit.text(ctx, "کپڑے کی قسم", 12.5f, UiKit.color(ctx, R.color.primary_dark), true);
        gLabel.setPadding(0, UiKit.dp(ctx, 8), 0, UiKit.dp(ctx, 4));
        form.addView(gLabel);
        Spinner spGarment = new Spinner(ctx);
        spGarment.setBackground(UiKit.roundBg(UiKit.color(ctx, R.color.surface), UiKit.color(ctx, R.color.border), 1.2f, 10, ctx));
        ArrayAdapter<String> gAdapter = makeUrduSpinnerAdapter(ctx, Arrays.asList(GARMENT_TYPES));
        spGarment.setAdapter(gAdapter);
        if (isEdit && existing.garmentType != null) {
            int idx = Arrays.asList(GARMENT_TYPES).indexOf(existing.garmentType);
            if (idx >= 0) spGarment.setSelection(idx);
        }
        form.addView(spGarment, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(ctx, 46)));

        // Measurement pairs (2 columns)
        EditText etLen = UiKit.inputField(ctx, "انچ", isEdit ? existing.length : "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText etSh = UiKit.inputField(ctx, "انچ", isEdit ? existing.shoulder : "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText etCh = UiKit.inputField(ctx, "انچ", isEdit ? existing.chest : "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText etSl = UiKit.inputField(ctx, "انچ", isEdit ? existing.sleeve : "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText etCol = UiKit.inputField(ctx, "انچ", isEdit ? existing.collar : "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText etShLen = UiKit.inputField(ctx, "انچ", isEdit ? existing.shalwarLength : "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText etPan = UiKit.inputField(ctx, "انچ", isEdit ? existing.pancha : "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText etOther = UiKit.inputField(ctx, "کالر ڈیزائن، پاکٹ، کف، کلف وغیرہ...", isEdit ? existing.otherNotes : "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        etOther.setMinLines(2);

        form.addView(pairRow(ctx, "لمبائی", etLen, "کندھا", etSh));
        form.addView(pairRow(ctx, "سینہ", etCh, "آستین", etSl));
        form.addView(pairRow(ctx, "کالر", etCol, "شلوار لمبائی", etShLen));
        form.addView(UiKit.labeledInput(ctx, "پائنچہ", etPan));
        form.addView(UiKit.labeledInput(ctx, "دیگر پیمائش", etOther));

        AlertDialog dialog = new AlertDialog.Builder(ctx, R.style.TailorDialog)
                .setTitle(isEdit ? "پیمائش کی ترمیم کریں" : "نئی پیمائش فارم")
                .setView(sv)
                .setPositiveButton("محفوظ کریں", null)
                .setNegativeButton("منسوخ", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button saveBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            saveBtn.setTypeface(TailorApp.naskhBold);
            saveBtn.setTextColor(UiKit.color(ctx, R.color.primary));
            saveBtn.setOnClickListener(v -> {
                String name = FormatUtil.safe(etName.getText().toString());
                if (name.isEmpty()) {
                    etName.setError("نام لکھنا ضروری ہے");
                    return;
                }
                Measurement m = isEdit ? existing : new Measurement();
                if (!isEdit && prefillCustomer != null) m.customerId = prefillCustomer.id;
                m.name = name;
                m.phone = FormatUtil.safe(etPhone.getText().toString());
                m.address = FormatUtil.safe(etAddr.getText().toString());
                m.garmentType = GARMENT_TYPES[spGarment.getSelectedItemPosition()];
                m.length = FormatUtil.safe(etLen.getText().toString());
                m.shoulder = FormatUtil.safe(etSh.getText().toString());
                m.chest = FormatUtil.safe(etCh.getText().toString());
                m.sleeve = FormatUtil.safe(etSl.getText().toString());
                m.collar = FormatUtil.safe(etCol.getText().toString());
                m.shalwarLength = FormatUtil.safe(etShLen.getText().toString());
                m.pancha = FormatUtil.safe(etPan.getText().toString());
                m.otherNotes = FormatUtil.safe(etOther.getText().toString());
                db.saveMeasurement(m);
                Toast.makeText(ctx, isEdit ? "پیمائش اپڈیٹ ہو گئی" : "پیمائش محفوظ ہو گئی", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                if (onSaved != null) onSaved.run();
            });
        });
        dialog.show();
    }

    public static void showOrderDialog(Context ctx, Order existing, Customer prefillCustomer, Runnable onSaved) {
        DatabaseHelper db = DatabaseHelper.getInstance(ctx);
        boolean isEdit = existing != null;
        List<Customer> customers = db.getCustomers("");
        if (customers.isEmpty()) {
            Toast.makeText(ctx, "پہلے کم از کم ایک کسٹمر شامل کریں", Toast.LENGTH_LONG).show();
            showCustomerDialog(ctx, null, () -> showOrderDialog(ctx, existing, prefillCustomer, onSaved));
            return;
        }

        ScrollView sv = new ScrollView(ctx);
        LinearLayout form = new LinearLayout(ctx);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(UiKit.dp(ctx, 18), UiKit.dp(ctx, 10), UiKit.dp(ctx, 18), UiKit.dp(ctx, 10));
        form.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        sv.addView(form);

        // Customer spinner
        form.addView(fieldTitle(ctx, "کسٹمر منتخب کریں *"));
        Spinner spCustomer = new Spinner(ctx);
        spCustomer.setBackground(UiKit.roundBg(UiKit.color(ctx, R.color.surface), UiKit.color(ctx, R.color.border), 1.2f, 10, ctx));
        List<String> cLabels = new ArrayList<>();
        int selCIdx = 0;
        for (int i = 0; i < customers.size(); i++) {
            cLabels.add(customers.get(i).toString());
            if (isEdit && customers.get(i).id == existing.customerId) selCIdx = i;
            else if (!isEdit && prefillCustomer != null && customers.get(i).id == prefillCustomer.id) selCIdx = i;
        }
        spCustomer.setAdapter(makeUrduSpinnerAdapter(ctx, cLabels));
        spCustomer.setSelection(selCIdx);
        form.addView(spCustomer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(ctx, 46)));

        // Measurement spinner (updates when customer changes)
        form.addView(fieldTitle(ctx, "منسلک پیمائش (اختیاری)"));
        Spinner spMeasure = new Spinner(ctx);
        spMeasure.setBackground(UiKit.roundBg(UiKit.color(ctx, R.color.surface), UiKit.color(ctx, R.color.border), 1.2f, 10, ctx));
        final List<Measurement> customerMeasures = new ArrayList<>();
        form.addView(spMeasure, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(ctx, 46)));

        Runnable refreshMeasures = () -> {
            Customer sc = customers.get(spCustomer.getSelectedItemPosition());
            customerMeasures.clear();
            customerMeasures.addAll(db.getMeasurements("", sc.id));
            List<String> mLabels = new ArrayList<>();
            mLabels.add("— کوئی پیمائش منتخب نہیں —");
            int selM = 0;
            for (int i = 0; i < customerMeasures.size(); i++) {
                Measurement mm = customerMeasures.get(i);
                mLabels.add(mm.garmentType + " (" + mm.length + " / " + mm.chest + ")");
                if (isEdit && mm.id == existing.measurementId) selM = i + 1;
            }
            spMeasure.setAdapter(makeUrduSpinnerAdapter(ctx, mLabels));
            spMeasure.setSelection(selM);
        };
        spCustomer.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) { refreshMeasures.run(); }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        refreshMeasures.run();

        // Garment type
        form.addView(fieldTitle(ctx, "کپڑے کی قسم"));
        Spinner spGarment = new Spinner(ctx);
        spGarment.setBackground(UiKit.roundBg(UiKit.color(ctx, R.color.surface), UiKit.color(ctx, R.color.border), 1.2f, 10, ctx));
        spGarment.setAdapter(makeUrduSpinnerAdapter(ctx, Arrays.asList(GARMENT_TYPES)));
        if (isEdit && existing.garmentType != null) {
            int gi = Arrays.asList(GARMENT_TYPES).indexOf(existing.garmentType);
            if (gi >= 0) spGarment.setSelection(gi);
        }
        form.addView(spGarment, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(ctx, 46)));

        // Qty & Rate
        EditText etQty = UiKit.inputField(ctx, "1", isEdit ? String.valueOf(existing.quantity) : "1", InputType.TYPE_CLASS_NUMBER);
        EditText etRate = UiKit.inputField(ctx, "0", isEdit ? String.valueOf((long) existing.rate) : "1800", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        form.addView(pairRow(ctx, "تعداد (جوڑے)", etQty, "فی جوڑا ریٹ", etRate));

        EditText etTotal = UiKit.inputField(ctx, "کل بل", isEdit ? String.valueOf((long) existing.totalBill) : "1800", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText etAdv = UiKit.inputField(ctx, "ایڈوانس رقم", isEdit ? String.valueOf((long) existing.advancePayment) : "0", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        form.addView(pairRow(ctx, "کل بل", etTotal, "ایڈوانس ادائیگی", etAdv));

        String cur = Prefs.getCurrency(ctx);
        TextView tvRem = UiKit.text(ctx, "بقایا رقم: " + FormatUtil.money(isEdit ? existing.remainingAmount : 1800, cur), 13.5f, UiKit.color(ctx, R.color.primary_dark), true);
        tvRem.setBackground(UiKit.roundBg(UiKit.color(ctx, R.color.accent_light), UiKit.color(ctx, R.color.accent), 1f, 10, ctx));
        tvRem.setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 8), UiKit.dp(ctx, 12), UiKit.dp(ctx, 8));
        UiKit.space(form, ctx, 6);
        form.addView(tvRem);

        final boolean[] autoCalc = {!isEdit};
        TextWatcher remWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                double tot = FormatUtil.parseDouble(etTotal.getText().toString());
                double adv = FormatUtil.parseDouble(etAdv.getText().toString());
                double rem = Math.max(0, tot - adv);
                tvRem.setText("بقایا رقم: " + FormatUtil.money(rem, cur) + (rem <= 0 && tot > 0 ? "  (ادا شدہ)" : "  (بقایا)"));
            }
        };
        TextWatcher rateWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                int q = FormatUtil.parseInt(etQty.getText().toString(), 1);
                double r = FormatUtil.parseDouble(etRate.getText().toString());
                if (r > 0) etTotal.setText(String.valueOf(Math.round(q * r)));
            }
        };
        etQty.addTextChangedListener(rateWatcher);
        etRate.addTextChangedListener(rateWatcher);
        etTotal.addTextChangedListener(remWatcher);
        etAdv.addTextChangedListener(remWatcher);

        // Dates
        final String[] oDate = {isEdit && existing.orderDate != null ? existing.orderDate : FormatUtil.today()};
        final String[] dDate = {isEdit && existing.deliveryDate != null ? existing.deliveryDate : FormatUtil.addDays(4)};

        LinearLayout dateRow = UiKit.row(ctx);
        Button btnOrderDate = UiKit.outlineBtn(ctx, "آرڈر: " + oDate[0], UiKit.color(ctx, R.color.primary), UiKit.color(ctx, R.color.primary_dark));
        Button btnDelivDate = UiKit.outlineBtn(ctx, "ڈیلیوری: " + dDate[0], UiKit.color(ctx, R.color.accent_dark), UiKit.color(ctx, R.color.accent_dark));
        btnOrderDate.setOnClickListener(v -> UiKit.pickDate(ctx, oDate[0], d -> {
            oDate[0] = d;
            btnOrderDate.setText("آرڈر: " + d);
        }));
        btnDelivDate.setOnClickListener(v -> UiKit.pickDate(ctx, dDate[0], d -> {
            dDate[0] = d;
            btnDelivDate.setText("ڈیلیوری: " + d);
        }));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        dlp.setMarginEnd(UiKit.dp(ctx, 6));
        dateRow.addView(btnOrderDate, dlp);
        dateRow.addView(btnDelivDate, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        UiKit.space(form, ctx, 10);
        form.addView(dateRow);

        // Status spinner
        form.addView(fieldTitle(ctx, "آرڈر کی کیفیت"));
        Spinner spStatus = new Spinner(ctx);
        spStatus.setBackground(UiKit.roundBg(UiKit.color(ctx, R.color.surface), UiKit.color(ctx, R.color.border), 1.2f, 10, ctx));
        spStatus.setAdapter(makeUrduSpinnerAdapter(ctx, Arrays.asList(STATUS_LABELS_UR)));
        if (isEdit && existing.orderStatus != null) {
            int si = Arrays.asList(STATUS_CODES).indexOf(existing.orderStatus);
            if (si >= 0) spStatus.setSelection(si);
        }
        form.addView(spStatus, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(ctx, 46)));

        EditText etNotes = UiKit.inputField(ctx, "خصوصی ہدایات / ڈیزائن نوٹ", isEdit ? existing.notes : "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        form.addView(UiKit.labeledInput(ctx, "نوٹس", etNotes));

        AlertDialog dialog = new AlertDialog.Builder(ctx, R.style.TailorDialog)
                .setTitle(isEdit ? "آرڈر کی ترمیم (" + existing.orderNo + ")" : "نیا آرڈر درج کریں")
                .setView(sv)
                .setPositiveButton("محفوظ کریں", null)
                .setNegativeButton("منسوخ", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button saveBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            saveBtn.setTypeface(TailorApp.naskhBold);
            saveBtn.setTextColor(UiKit.color(ctx, R.color.primary));
            saveBtn.setOnClickListener(v -> {
                Customer selC = customers.get(spCustomer.getSelectedItemPosition());
                Order o = isEdit ? existing : new Order();
                o.customerId = selC.id;
                int mPos = spMeasure.getSelectedItemPosition();
                o.measurementId = (mPos > 0 && mPos - 1 < customerMeasures.size()) ? customerMeasures.get(mPos - 1).id : 0;
                o.garmentType = GARMENT_TYPES[spGarment.getSelectedItemPosition()];
                o.quantity = FormatUtil.parseInt(etQty.getText().toString(), 1);
                o.rate = FormatUtil.parseDouble(etRate.getText().toString());
                o.totalBill = FormatUtil.parseDouble(etTotal.getText().toString());
                o.advancePayment = FormatUtil.parseDouble(etAdv.getText().toString());
                o.orderDate = oDate[0];
                o.deliveryDate = dDate[0];
                o.orderStatus = STATUS_CODES[spStatus.getSelectedItemPosition()];
                o.notes = FormatUtil.safe(etNotes.getText().toString());
                o.recalculate();
                db.saveOrder(o);
                Toast.makeText(ctx, isEdit ? "آرڈر اپڈیٹ ہو گیا" : "نیا آرڈر محفوظ ہو گیا", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                if (onSaved != null) onSaved.run();
            });
        });
        dialog.show();
    }

    public static void showAddPaymentDialog(Context ctx, Order order, Runnable onSaved) {
        DatabaseHelper db = DatabaseHelper.getInstance(ctx);
        String cur = Prefs.getCurrency(ctx);

        LinearLayout form = new LinearLayout(ctx);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(UiKit.dp(ctx, 18), UiKit.dp(ctx, 12), UiKit.dp(ctx, 18), UiKit.dp(ctx, 10));
        form.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        TextView info = UiKit.text(ctx,
                order.orderNo + " — " + order.customerName + "\nکل بل: " + FormatUtil.money(order.totalBill, cur) +
                "  |  بقایا: " + FormatUtil.money(order.remainingAmount, cur),
                13.5f, UiKit.color(ctx, R.color.primary_dark), true);
        info.setBackground(UiKit.roundBg(UiKit.color(ctx, R.color.primary_light), UiKit.color(ctx, R.color.primary), 1f, 10, ctx));
        info.setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 10), UiKit.dp(ctx, 12), UiKit.dp(ctx, 10));
        form.addView(info);

        EditText etAmt = UiKit.inputField(ctx, "رقم درج کریں", String.valueOf((long) order.remainingAmount), InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        form.addView(UiKit.labeledInput(ctx, "وصول شدہ رقم (" + cur + ")", etAmt));

        form.addView(fieldTitle(ctx, "ادائیگی کا طریقہ"));
        Spinner spMethod = new Spinner(ctx);
        spMethod.setBackground(UiKit.roundBg(UiKit.color(ctx, R.color.surface), UiKit.color(ctx, R.color.border), 1.2f, 10, ctx));
        spMethod.setAdapter(makeUrduSpinnerAdapter(ctx, Arrays.asList(PAY_METHODS)));
        form.addView(spMethod, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(ctx, 46)));

        final String[] pDate = {FormatUtil.today()};
        Button btnDate = UiKit.outlineBtn(ctx, "تاریخ: " + pDate[0], UiKit.color(ctx, R.color.primary), UiKit.color(ctx, R.color.primary_dark));
        btnDate.setOnClickListener(v -> UiKit.pickDate(ctx, pDate[0], d -> {
            pDate[0] = d;
            btnDate.setText("تاریخ: " + d);
        }));
        UiKit.space(form, ctx, 8);
        form.addView(btnDate, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        EditText etNote = UiKit.inputField(ctx, "نوٹ (اختیاری)", "", InputType.TYPE_CLASS_TEXT);
        form.addView(UiKit.labeledInput(ctx, "نوٹ", etNote));

        AlertDialog dialog = new AlertDialog.Builder(ctx, R.style.TailorDialog)
                .setTitle("ادائیگی درج کریں")
                .setView(form)
                .setPositiveButton("محفوظ کریں", null)
                .setNegativeButton("منسوخ", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btn.setTextColor(UiKit.color(ctx, R.color.primary));
            btn.setOnClickListener(v -> {
                double amt = FormatUtil.parseDouble(etAmt.getText().toString());
                if (amt <= 0) {
                    etAmt.setError("صحیح رقم درج کریں");
                    return;
                }
                db.addPayment(order.id, amt, PAY_METHODS[spMethod.getSelectedItemPosition()],
                        FormatUtil.safe(etNote.getText().toString()), pDate[0]);
                Toast.makeText(ctx, "ادائیگی کامیابی سے درج ہو گئی", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                if (onSaved != null) onSaved.run();
            });
        });
        dialog.show();
    }

    public static String buildInvoiceText(Context ctx, Order o, Measurement m) {
        String cur = Prefs.getCurrency(ctx);
        StringBuilder sb = new StringBuilder();
        sb.append("✂️ *").append(Prefs.getShopNameUr(ctx)).append("*\n");
        sb.append("📍 ").append(Prefs.getLocationUr(ctx)).append(" (").append(Prefs.getLocationEn(ctx)).append(")\n");
        sb.append("━━━━━━━━━━━━━━\n");
        sb.append("انوائس نمبر: ").append(o.orderNo).append("\n");
        sb.append("کسٹمر: ").append(FormatUtil.safe(o.customerName)).append("\n");
        sb.append("کپڑے کی قسم: ").append(FormatUtil.safe(o.garmentType)).append(" (").append(o.quantity).append(" جوڑے)\n");
        sb.append("آرڈر تاریخ: ").append(o.orderDate).append("\n");
        sb.append("ڈیلیوری تاریخ: ").append(o.deliveryDate).append("\n");
        sb.append("کیفیت: ").append(Order.statusLabelUr(o.orderStatus)).append("\n");
        sb.append("━━━━━━━━━━━━━━\n");
        sb.append("کل بل: ").append(FormatUtil.money(o.totalBill, cur)).append("\n");
        sb.append("ایڈوانس / وصول: ").append(FormatUtil.money(o.advancePayment, cur)).append("\n");
        sb.append("بقایا رقم: ").append(FormatUtil.money(o.remainingAmount, cur)).append("\n");
        sb.append("ادائیگی حیثیت: ").append(Order.payStatusLabelUr(o.paymentStatus)).append("\n");
        if (m != null) {
            sb.append("━━━━━━━━━━━━━━\n");
            sb.append("پیمائش: لمبائی ").append(dash(m.length))
                    .append(" | کندھا ").append(dash(m.shoulder))
                    .append(" | سینہ ").append(dash(m.chest))
                    .append(" | آستین ").append(dash(m.sleeve))
                    .append(" | کالر ").append(dash(m.collar))
                    .append(" | شلوار ").append(dash(m.shalwarLength))
                    .append(" | پائنچہ ").append(dash(m.pancha)).append("\n");
        }
        sb.append("━━━━━━━━━━━━━━\n");
        sb.append("رابطہ: ").append(Prefs.getPhone1(ctx)).append(" | ").append(Prefs.getPhone2(ctx)).append("\n");
        sb.append("شکریہ!");
        return sb.toString();
    }

    private static String buildCustomerSummaryText(Context ctx, Customer c, List<Order> orders) {
        String cur = Prefs.getCurrency(ctx);
        return "✂️ " + Prefs.getShopNameUr(ctx) + "\n"
                + "محترم " + c.name + "!\n"
                + "آپ کے کل آرڈرز: " + orders.size() + "\n"
                + "کل بقایا رقم: " + FormatUtil.money(c.totalBalance, cur) + "\n"
                + "پتہ: " + Prefs.getLocationUr(ctx) + "\n"
                + "رابطہ: " + Prefs.getPhone1(ctx) + " | " + Prefs.getPhone2(ctx);
    }

    public static void shareOrderPdf(Context ctx, Order o) {
        try {
            Measurement m = o.measurementId > 0 ? DatabaseHelper.getInstance(ctx).getMeasurementById(o.measurementId) : null;
            File pdf = PdfInvoiceUtil.generateOrderInvoice(ctx, o, m);
            ShareUtil.sharePdfFile(ctx, pdf, "انوائس " + o.orderNo);
        } catch (Exception e) {
            Toast.makeText(ctx, "PDF بنانے میں خرابی: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public static void showSizeChartPopup(Context ctx) {
        ZoomImageView img = new ZoomImageView(ctx);
        String customPath = Prefs.getCustomSizeChartPath(ctx);
        Bitmap bmp = null;
        if (customPath != null) {
            File f = new File(customPath);
            if (f.exists()) bmp = BitmapFactory.decodeFile(f.getAbsolutePath());
        }
        if (bmp != null) img.setImageBitmap(bmp);
        else img.setImageResource(R.drawable.default_size_chart);
        img.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(ctx, 480)));
        new AlertDialog.Builder(ctx, R.style.TailorDialog)
                .setTitle("سائز چارٹ ریفرنس")
                .setView(img)
                .setPositiveButton("بند کریں", null)
                .show();
    }

    private static TextView fieldTitle(Context ctx, String t) {
        TextView tv = UiKit.text(ctx, t, 12.5f, UiKit.color(ctx, R.color.primary_dark), true);
        tv.setPadding(0, UiKit.dp(ctx, 8), 0, UiKit.dp(ctx, 3));
        return tv;
    }

    private static LinearLayout pairRow(Context ctx, String l1, EditText e1, String l2, EditText e2) {
        LinearLayout r = UiKit.row(ctx);
        LinearLayout w1 = UiKit.labeledInput(ctx, l1, e1);
        LinearLayout w2 = UiKit.labeledInput(ctx, l2, e2);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp1.setMarginEnd(UiKit.dp(ctx, 8));
        r.addView(w1, lp1);
        r.addView(w2, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return r;
    }

    public static ArrayAdapter<String> makeUrduSpinnerAdapter(Context ctx, List<String> items) {
        return new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, items) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTypeface(TailorApp.naskhRegular);
                tv.setTextSize(13.5f);
                tv.setTextColor(UiKit.color(ctx, R.color.text_primary));
                tv.setPadding(UiKit.dp(ctx, 10), UiKit.dp(ctx, 6), UiKit.dp(ctx, 10), UiKit.dp(ctx, 6));
                tv.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
                tv.setTextDirection(View.TEXT_DIRECTION_RTL);
                return tv;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                tv.setTypeface(TailorApp.naskhRegular);
                tv.setTextSize(14f);
                tv.setTextColor(UiKit.color(ctx, R.color.text_primary));
                tv.setPadding(UiKit.dp(ctx, 14), UiKit.dp(ctx, 12), UiKit.dp(ctx, 14), UiKit.dp(ctx, 12));
                tv.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
                tv.setTextDirection(View.TEXT_DIRECTION_RTL);
                return tv;
            }
        };
    }

    private static String dash(String s) {
        return s == null || s.trim().isEmpty() ? "-" : s.trim();
    }
}
