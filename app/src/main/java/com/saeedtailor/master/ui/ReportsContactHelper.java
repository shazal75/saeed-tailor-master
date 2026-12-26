package com.saeedtailor.master.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.saeedtailor.master.R;
import com.saeedtailor.master.data.DatabaseHelper;
import com.saeedtailor.master.model.Customer;
import com.saeedtailor.master.model.Order;
import com.saeedtailor.master.util.FormatUtil;
import com.saeedtailor.master.util.PdfInvoiceUtil;
import com.saeedtailor.master.util.Prefs;
import com.saeedtailor.master.util.ShareUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

public class ReportsContactHelper {

    public static View buildReportsView(Context ctx, String initialTab, Runnable onSwitchNeeded) {
        DatabaseHelper db = DatabaseHelper.getInstance(ctx);
        String cur = Prefs.getCurrency(ctx);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(UiKit.dp(ctx, 14), UiKit.dp(ctx, 12), UiKit.dp(ctx, 14), UiKit.dp(ctx, 20));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        final String[] tab = {initialTab != null ? initialTab : "daily"};
        final String[] selDate = {FormatUtil.today()};
        final String[] selMonth = {FormatUtil.currentMonth()};

        // Tabs row
        LinearLayout tabsRow = UiKit.row(ctx);
        String[] tabKeys = {"daily", "monthly", "customer", "payment"};
        String[] tabLabels = {"روزانہ", "ماہانہ", "کسٹمر", "ادائیگی"};

        LinearLayout contentBox = new LinearLayout(ctx);
        contentBox.setOrientation(LinearLayout.VERTICAL);

        final Button[] tabBtns = new Button[4];
        Runnable[] renderReport = new Runnable[1];

        renderReport[0] = () -> {
            for (int i = 0; i < 4; i++) {
                boolean active = tabKeys[i].equals(tab[0]);
                tabBtns[i].setBackground(UiKit.roundBg(
                        active ? UiKit.color(ctx, R.color.primary) : Color.WHITE,
                        UiKit.color(ctx, R.color.primary), 1f, 10, ctx));
                tabBtns[i].setTextColor(active ? Color.WHITE : UiKit.color(ctx, R.color.primary_dark));
            }
            contentBox.removeAllViews();

            String reportTitle;
            StringBuilder shareText = new StringBuilder();
            shareText.append("✂️ *").append(Prefs.getShopNameUr(ctx)).append("*\n");

            if ("daily".equals(tab[0])) {
                reportTitle = "روزانہ رپورٹ (" + selDate[0] + ")";
                Button dateBtn = UiKit.outlineBtn(ctx, "📅 تاریخ منتخب کریں: " + selDate[0], UiKit.color(ctx, R.color.primary), UiKit.color(ctx, R.color.primary_dark));
                dateBtn.setOnClickListener(v -> UiKit.pickDate(ctx, selDate[0], d -> {
                    selDate[0] = d;
                    renderReport[0].run();
                }));
                contentBox.addView(dateBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                UiKit.space(contentBox, ctx, 10);

                List<Order> list = db.getOrdersByDatePrefix(selDate[0]);
                double billed = 0, received = db.getPaymentsSumByDatePrefix(selDate[0]), rem = 0;
                int pending = 0, ready = 0, deliv = 0;
                for (Order o : list) {
                    billed += o.totalBill;
                    rem += o.remainingAmount;
                    if (Order.STATUS_PENDING.equals(o.orderStatus)) pending++;
                    else if (Order.STATUS_READY.equals(o.orderStatus)) ready++;
                    else if (Order.STATUS_DELIVERED.equals(o.orderStatus)) deliv++;
                }

                contentBox.addView(kpiPair(ctx, "آرڈرز کی تعداد", String.valueOf(list.size()), "کل بل", FormatUtil.money(billed, cur)));
                contentBox.addView(kpiPair(ctx, "آج کی وصولی", FormatUtil.money(received, cur), "بقایا رقم", FormatUtil.money(rem, cur)));

                shareText.append("📄 ").append(reportTitle).append("\n")
                        .append("کل آرڈرز: ").append(list.size()).append("\n")
                        .append("کل بل: ").append(FormatUtil.money(billed, cur)).append("\n")
                        .append("وصول شدہ رقم: ").append(FormatUtil.money(received, cur)).append("\n")
                        .append("بقایا رقم: ").append(FormatUtil.money(rem, cur)).append("\n")
                        .append("زیر التواء: ").append(pending).append(" | تیار: ").append(ready).append(" | حوالہ: ").append(deliv).append("\n");

                UiKit.space(contentBox, ctx, 6);
                for (Order o : list) {
                    LinearLayout c = UiKit.card(ctx);
                    c.addView(UiKit.text(ctx, o.orderNo + " • " + o.customerName + " (" + o.garmentType + ")", 13.5f, UiKit.color(ctx, R.color.text_primary), true));
                    c.addView(UiKit.text(ctx, "بل: " + FormatUtil.money(o.totalBill, cur) + "  |  وصول: " + FormatUtil.money(o.advancePayment, cur) + "  |  بقایا: " + FormatUtil.money(o.remainingAmount, cur),
                            12, UiKit.color(ctx, R.color.text_secondary), false));
                    contentBox.addView(c);
                    shareText.append("- ").append(o.orderNo).append(" ").append(o.customerName).append(": ").append(FormatUtil.money(o.totalBill, cur)).append("\n");
                }
                if (list.isEmpty()) contentBox.addView(UiKit.emptyState(ctx, "📅", "اس تاریخ کا کوئی آرڈر نہیں", "اوپر سے دوسری تاریخ منتخب کریں"));

            } else if ("monthly".equals(tab[0])) {
                reportTitle = "ماہانہ رپورٹ (" + selMonth[0] + ")";
                Button mBtn = UiKit.outlineBtn(ctx, "📅 مہینہ منتخب کریں: " + selMonth[0], UiKit.color(ctx, R.color.primary), UiKit.color(ctx, R.color.primary_dark));
                mBtn.setOnClickListener(v -> UiKit.pickDate(ctx, selMonth[0] + "-01", d -> {
                    selMonth[0] = d.substring(0, 7);
                    renderReport[0].run();
                }));
                contentBox.addView(mBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                UiKit.space(contentBox, ctx, 10);

                List<Order> list = db.getOrdersByDatePrefix(selMonth[0]);
                double billed = 0, received = db.getPaymentsSumByDatePrefix(selMonth[0]), rem = 0;
                int pending = 0, stitching = 0, ready = 0, deliv = 0;
                for (Order o : list) {
                    billed += o.totalBill;
                    rem += o.remainingAmount;
                    if (Order.STATUS_PENDING.equals(o.orderStatus)) pending++;
                    else if (Order.STATUS_STITCHING.equals(o.orderStatus)) stitching++;
                    else if (Order.STATUS_READY.equals(o.orderStatus)) ready++;
                    else if (Order.STATUS_DELIVERED.equals(o.orderStatus)) deliv++;
                }

                contentBox.addView(kpiPair(ctx, "ماہانہ آرڈرز", String.valueOf(list.size()), "کل بل", FormatUtil.money(billed, cur)));
                contentBox.addView(kpiPair(ctx, "ماہانہ آمدنی", FormatUtil.money(received, cur), "بقایا رقم", FormatUtil.money(rem, cur)));
                contentBox.addView(kpiPair(ctx, "زیر التواء / سلائی", pending + " / " + stitching, "تیار / حوالہ", ready + " / " + deliv));

                shareText.append("📄 ").append(reportTitle).append("\n")
                        .append("کل آرڈرز: ").append(list.size()).append("\n")
                        .append("کل بل: ").append(FormatUtil.money(billed, cur)).append("\n")
                        .append("وصول شدہ آمدنی: ").append(FormatUtil.money(received, cur)).append("\n")
                        .append("بقایا رقم: ").append(FormatUtil.money(rem, cur)).append("\n")
                        .append("زیر التواء: ").append(pending).append(" | سلائی جاری: ").append(stitching)
                        .append(" | تیار: ").append(ready).append(" | حوالہ: ").append(deliv).append("\n");

            } else if ("customer".equals(tab[0])) {
                reportTitle = "کسٹمر رپورٹ";
                List<Customer> customers = db.getCustomers("");
                double totalBal = 0;
                for (Customer c : customers) totalBal += c.totalBalance;

                contentBox.addView(kpiPair(ctx, "کل کسٹمرز", String.valueOf(customers.size()), "کل بقایا رقم", FormatUtil.money(totalBal, cur)));
                shareText.append("📄 ").append(reportTitle).append("\nکل کسٹمرز: ").append(customers.size()).append("\nکل بقایا: ").append(FormatUtil.money(totalBal, cur)).append("\n\n");

                for (Customer c : customers) {
                    LinearLayout card = UiKit.card(ctx);
                    LinearLayout r = UiKit.row(ctx);
                    r.addView(UiKit.text(ctx, c.name + (c.phone != null && !c.phone.isEmpty() ? "  (" + c.phone + ")" : ""), 13.5f, UiKit.color(ctx, R.color.text_primary), true),
                            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    r.addView(UiKit.pill(ctx, FormatUtil.money(c.totalBalance, cur),
                            c.totalBalance > 0 ? UiKit.color(ctx, R.color.unpaid) : UiKit.color(ctx, R.color.paid),
                            c.totalBalance > 0 ? UiKit.color(ctx, R.color.unpaid_bg) : UiKit.color(ctx, R.color.paid_bg)));
                    card.addView(r);
                    card.addView(UiKit.text(ctx, "آرڈرز: " + c.orderCount + "  |  پیمائش: " + c.measurementCount + "  |  پتہ: " + FormatUtil.safe(c.address),
                            12, UiKit.color(ctx, R.color.text_secondary), false));
                    contentBox.addView(card);
                    shareText.append("- ").append(c.name).append(" (آرڈرز: ").append(c.orderCount).append(") بقایا: ").append(FormatUtil.money(c.totalBalance, cur)).append("\n");
                }
            } else {
                reportTitle = "ادائیگی رپورٹ";
                DatabaseHelper.DashboardStats st = db.getDashboardStats();
                List<Order> unpaid = db.getOrders("", "All", Order.PAY_UNPAID, 0);

                contentBox.addView(kpiPair(ctx, "کل بل", FormatUtil.money(st.totalBilled, cur), "وصول شدہ", FormatUtil.money(st.totalIncome, cur)));
                contentBox.addView(kpiPair(ctx, "بقایا رقم", FormatUtil.money(st.totalRemaining, cur), "بقایا آرڈرز", String.valueOf(unpaid.size())));

                shareText.append("📄 ").append(reportTitle).append("\n")
                        .append("کل بل: ").append(FormatUtil.money(st.totalBilled, cur)).append("\n")
                        .append("وصول شدہ: ").append(FormatUtil.money(st.totalIncome, cur)).append("\n")
                        .append("بقایا رقم: ").append(FormatUtil.money(st.totalRemaining, cur)).append("\n\nبقایا آرڈرز:\n");

                UiKit.space(contentBox, ctx, 6);
                contentBox.addView(UiKit.text(ctx, "بقایا ادائیگیوں کی فہرست", 14, UiKit.color(ctx, R.color.danger), true));
                UiKit.space(contentBox, ctx, 6);
                for (Order o : unpaid) {
                    LinearLayout card = UiKit.card(ctx);
                    LinearLayout r = UiKit.row(ctx);
                    r.addView(UiKit.text(ctx, o.customerName + " (" + o.orderNo + ")", 13.5f, UiKit.color(ctx, R.color.text_primary), true),
                            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    r.addView(UiKit.pill(ctx, FormatUtil.money(o.remainingAmount, cur), UiKit.color(ctx, R.color.unpaid), UiKit.color(ctx, R.color.unpaid_bg)));
                    card.addView(r);
                    card.addView(UiKit.text(ctx, "کل بل: " + FormatUtil.money(o.totalBill, cur) + "  |  وصول: " + FormatUtil.money(o.advancePayment, cur) + "  |  فون: " + FormatUtil.safe(o.customerPhone),
                            12, UiKit.color(ctx, R.color.text_secondary), false));
                    contentBox.addView(card);
                    shareText.append("- ").append(o.customerName).append(" (").append(o.orderNo).append("): ").append(FormatUtil.money(o.remainingAmount, cur)).append("\n");
                }
            }

            shareText.append("\n📍 ").append(Prefs.getLocationUr(ctx)).append(" | ").append(Prefs.getPhone1(ctx)).append(" | ").append(Prefs.getPhone2(ctx));
            final String finalShare = shareText.toString();
            final String finalTitle = reportTitle;

            // Share bar
            UiKit.space(contentBox, ctx, 8);
            LinearLayout shareRow = UiKit.row(ctx);
            Button bWa = UiKit.actionBtn(ctx, "📲 واٹس ایپ", UiKit.color(ctx, R.color.whatsapp), Color.WHITE);
            Button bSms = UiKit.actionBtn(ctx, "💬 SMS", UiKit.color(ctx, R.color.sms), Color.WHITE);
            Button bPdf = UiKit.actionBtn(ctx, "📄 PDF", UiKit.color(ctx, R.color.primary), Color.WHITE);
            bWa.setOnClickListener(v -> ShareUtil.shareWhatsApp(ctx, "", finalShare));
            bSms.setOnClickListener(v -> ShareUtil.shareSms(ctx, "", finalShare));
            bPdf.setOnClickListener(v -> {
                try {
                    File pdf = PdfInvoiceUtil.generateTextReportPdf(ctx, finalTitle, finalShare);
                    ShareUtil.sharePdfFile(ctx, pdf, finalTitle);
                } catch (Exception e) {
                    Toast.makeText(ctx, "PDF خرابی: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
            LinearLayout.LayoutParams slp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            slp1.setMarginEnd(UiKit.dp(ctx, 6));
            shareRow.addView(bWa, slp1);
            LinearLayout.LayoutParams slp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            slp2.setMarginEnd(UiKit.dp(ctx, 6));
            shareRow.addView(bSms, slp2);
            shareRow.addView(bPdf, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            contentBox.addView(shareRow);
        };

        for (int i = 0; i < 4; i++) {
            final String key = tabKeys[i];
            Button b = UiKit.actionBtn(ctx, tabLabels[i], Color.WHITE, UiKit.color(ctx, R.color.primary_dark));
            b.setOnClickListener(v -> {
                tab[0] = key;
                renderReport[0].run();
            });
            tabBtns[i] = b;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 3) lp.setMarginEnd(UiKit.dp(ctx, 6));
            tabsRow.addView(b, lp);
        }

        root.addView(tabsRow);
        UiKit.space(root, ctx, 12);
        root.addView(contentBox);
        renderReport[0].run();
        return root;
    }

    public static View buildSizeChartView(Context ctx, Runnable onPickImage, Runnable onResetImage) {
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 10), UiKit.dp(ctx, 12), UiKit.dp(ctx, 16));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        String customPath = Prefs.getCustomSizeChartPath(ctx);
        boolean hasCustom = customPath != null && new File(customPath).exists();

        // Info bar
        LinearLayout info = UiKit.card(ctx);
        info.setBackground(UiKit.roundBg(UiKit.color(ctx, R.color.accent_light), UiKit.color(ctx, R.color.accent), 1f, 12, ctx));
        info.addView(UiKit.text(ctx,
                hasCustom ? "✅ آپ کا اپنا سائز چارٹ محفوظ ہے — زوم کرنے کے لیے دو انگلیوں سے پھیلائیں"
                        : "📷 معیاری اردو سائز چارٹ — زوم کرنے کے لیے ڈبل ٹیپ یا دو انگلیوں سے پھیلائیں",
                12.5f, UiKit.color(ctx, R.color.accent_dark), true));
        root.addView(info);

        // Action buttons
        LinearLayout btnRow = UiKit.row(ctx);
        Button uploadBtn = UiKit.actionBtn(ctx, "📤 اپنی تصویر لگائیں", UiKit.color(ctx, R.color.primary), Color.WHITE);
        uploadBtn.setOnClickListener(v -> onPickImage.run());
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f);
        lp1.setMarginEnd(UiKit.dp(ctx, 6));
        btnRow.addView(uploadBtn, lp1);

        if (hasCustom) {
            Button resetBtn = UiKit.outlineBtn(ctx, "🔄 ڈیفالٹ چارٹ", UiKit.color(ctx, R.color.danger), UiKit.color(ctx, R.color.danger));
            resetBtn.setOnClickListener(v -> onResetImage.run());
            btnRow.addView(resetBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        root.addView(btnRow);
        UiKit.space(root, ctx, 8);

        // Zoom ImageView inside card
        LinearLayout frame = UiKit.card(ctx);
        frame.setPadding(UiKit.dp(ctx, 4), UiKit.dp(ctx, 4), UiKit.dp(ctx, 4), UiKit.dp(ctx, 4));
        ZoomImageView img = new ZoomImageView(ctx);
        if (hasCustom) {
            Bitmap bmp = BitmapFactory.decodeFile(customPath);
            if (bmp != null) img.setImageBitmap(bmp);
            else img.setImageResource(R.drawable.default_size_chart);
        } else {
            img.setImageResource(R.drawable.default_size_chart);
        }
        frame.addView(img, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(ctx, 500)));

        // Zoom controls
        LinearLayout zRow = UiKit.row(ctx);
        zRow.setPadding(UiKit.dp(ctx, 6), UiKit.dp(ctx, 6), UiKit.dp(ctx, 6), UiKit.dp(ctx, 4));
        Button zIn = UiKit.outlineBtn(ctx, "➕ بڑا کریں", UiKit.color(ctx, R.color.primary), UiKit.color(ctx, R.color.primary));
        Button zOut = UiKit.outlineBtn(ctx, "➖ چھوٹا کریں", UiKit.color(ctx, R.color.primary), UiKit.color(ctx, R.color.primary));
        Button zReset = UiKit.outlineBtn(ctx, "↺ فٹ", UiKit.color(ctx, R.color.text_secondary), UiKit.color(ctx, R.color.text_primary));
        zIn.setOnClickListener(v -> img.zoomBy(1.4f));
        zOut.setOnClickListener(v -> img.zoomBy(0.7f));
        zReset.setOnClickListener(v -> img.resetZoom());
        LinearLayout.LayoutParams zl1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        zl1.setMarginEnd(UiKit.dp(ctx, 6));
        zRow.addView(zIn, zl1);
        LinearLayout.LayoutParams zl2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        zl2.setMarginEnd(UiKit.dp(ctx, 6));
        zRow.addView(zOut, zl2);
        zRow.addView(zReset, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.8f));
        frame.addView(zRow);

        root.addView(frame);
        return root;
    }

    public static View buildSettingsView(Context ctx, Runnable onChanged) {
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(UiKit.dp(ctx, 14), UiKit.dp(ctx, 12), UiKit.dp(ctx, 14), UiKit.dp(ctx, 24));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        // Delete button visibility toggle (honors "add Or removed delete button")
        LinearLayout delCard = UiKit.card(ctx);
        delCard.setBackground(UiKit.roundBg(UiKit.color(ctx, R.color.accent_light), UiKit.color(ctx, R.color.accent), 1.2f, 14, ctx));
        LinearLayout swRow = UiKit.row(ctx);
        LinearLayout txtCol = new LinearLayout(ctx);
        txtCol.setOrientation(LinearLayout.VERTICAL);
        txtCol.addView(UiKit.text(ctx, "🗑 ڈیلیٹ بٹن دکھائیں / چھپائیں", 14.5f, UiKit.color(ctx, R.color.primary_dark), true));
        txtCol.addView(UiKit.text(ctx, "آن رکھنے پر کسٹمرز، پیمائش، آرڈرز اور ادائیگیوں میں ڈیلیٹ بٹن نظر آئے گا", 11.5f, UiKit.color(ctx, R.color.text_secondary), false));
        swRow.addView(txtCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Switch swDelete = new Switch(ctx);
        swDelete.setChecked(Prefs.showDeleteButtons(ctx));
        swDelete.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Prefs.setShowDeleteButtons(ctx, isChecked);
            Toast.makeText(ctx, isChecked ? "ڈیلیٹ بٹن شامل کر دیے گئے" : "ڈیلیٹ بٹن چھپا دیے گئے", Toast.LENGTH_SHORT).show();
            if (onChanged != null) onChanged.run();
        });
        swRow.addView(swDelete);
        delCard.addView(swRow);
        root.addView(delCard);

        // Shop Info editor
        LinearLayout shopCard = UiKit.card(ctx);
        shopCard.addView(UiKit.text(ctx, "دکان کی معلومات", 15, UiKit.color(ctx, R.color.primary_dark), true));
        EditText etShopUr = UiKit.inputField(ctx, "دکان کا نام (اردو)", Prefs.getShopNameUr(ctx), InputType.TYPE_CLASS_TEXT);
        EditText etShopEn = UiKit.inputField(ctx, "Shop Name (English)", Prefs.getShopNameEn(ctx), InputType.TYPE_CLASS_TEXT);
        EditText etLocUr = UiKit.inputField(ctx, "پتہ (اردو)", Prefs.getLocationUr(ctx), InputType.TYPE_CLASS_TEXT);
        EditText etLocEn = UiKit.inputField(ctx, "Location (English)", Prefs.getLocationEn(ctx), InputType.TYPE_CLASS_TEXT);
        EditText etP1 = UiKit.inputField(ctx, "نمبر 1", Prefs.getPhone1(ctx), InputType.TYPE_CLASS_PHONE);
        EditText etP2 = UiKit.inputField(ctx, "نمبر 2", Prefs.getPhone2(ctx), InputType.TYPE_CLASS_PHONE);
        EditText etCur = UiKit.inputField(ctx, "روپے", Prefs.getCurrency(ctx), InputType.TYPE_CLASS_TEXT);

        shopCard.addView(UiKit.labeledInput(ctx, "دکان کا نام (اردو)", etShopUr));
        shopCard.addView(UiKit.labeledInput(ctx, "Shop Name (English)", etShopEn));
        shopCard.addView(UiKit.labeledInput(ctx, "پتہ (اردو)", etLocUr));
        shopCard.addView(UiKit.labeledInput(ctx, "Location (English)", etLocEn));
        shopCard.addView(UiKit.labeledInput(ctx, "فون نمبر 1", etP1));
        shopCard.addView(UiKit.labeledInput(ctx, "فون نمبر 2", etP2));
        shopCard.addView(UiKit.labeledInput(ctx, "کرنسی", etCur));
        UiKit.space(shopCard, ctx, 10);

        Button saveShop = UiKit.actionBtn(ctx, "💾 معلومات محفوظ کریں", UiKit.color(ctx, R.color.primary), Color.WHITE);
        saveShop.setOnClickListener(v -> {
            Prefs.saveShopInfo(ctx,
                    FormatUtil.safe(etShopUr.getText().toString()),
                    FormatUtil.safe(etShopEn.getText().toString()),
                    FormatUtil.safe(etLocUr.getText().toString()),
                    FormatUtil.safe(etLocEn.getText().toString()),
                    FormatUtil.safe(etP1.getText().toString()),
                    FormatUtil.safe(etP2.getText().toString()),
                    FormatUtil.safe(etCur.getText().toString()).isEmpty() ? "روپے" : FormatUtil.safe(etCur.getText().toString()));
            Toast.makeText(ctx, "دکان کی معلومات محفوظ ہو گئیں", Toast.LENGTH_SHORT).show();
            if (onChanged != null) onChanged.run();
        });
        shopCard.addView(saveShop, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(shopCard);

        // Backup & Data Card
        LinearLayout dataCard = UiKit.card(ctx);
        dataCard.addView(UiKit.text(ctx, "ڈیٹا اور بیک اپ (آف لائن SQLite)", 15, UiKit.color(ctx, R.color.primary_dark), true));
        UiKit.space(dataCard, ctx, 8);
        Button backupBtn = UiKit.outlineBtn(ctx, "📤 بیک اپ فائل بنائیں / شیئر کریں (JSON)", UiKit.color(ctx, R.color.primary), UiKit.color(ctx, R.color.primary));
        backupBtn.setOnClickListener(v -> {
            try {
                String json = DatabaseHelper.getInstance(ctx).exportBackupJson();
                File dir = new File(ctx.getCacheDir(), "exports");
                if (!dir.exists()) dir.mkdirs();
                File f = new File(dir, "SaeedTailor_Backup_" + FormatUtil.today() + ".json");
                FileOutputStream fos = new FileOutputStream(f);
                fos.write(json.getBytes("UTF-8"));
                fos.close();
                ShareUtil.shareTextFile(ctx, f, "application/json", "ڈیٹا بیک اپ شیئر کریں");
            } catch (Exception e) {
                Toast.makeText(ctx, "بیک اپ خرابی: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
        dataCard.addView(backupBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        UiKit.space(dataCard, ctx, 8);

        Button clearBtn = UiKit.actionBtn(ctx, "⚠️ تمام ریکارڈ صاف کریں", UiKit.color(ctx, R.color.danger_bg), UiKit.color(ctx, R.color.danger));
        clearBtn.setOnClickListener(v -> new AlertDialog.Builder(ctx, R.style.TailorDialog)
                .setTitle("تمام ڈیٹا حذف کریں؟")
                .setMessage("کیا آپ واقعی تمام کسٹمرز، پیمائش، آرڈرز اور ادائیگیوں کا ڈیٹا صاف کرنا چاہتے ہیں؟")
                .setPositiveButton("جی ہاں، صاف کریں", (d, w) -> {
                    DatabaseHelper.getInstance(ctx).clearAllData();
                    Toast.makeText(ctx, "تمام ڈیٹا صاف کر دیا گیا", Toast.LENGTH_SHORT).show();
                    if (onChanged != null) onChanged.run();
                })
                .setNegativeButton("منسوخ", null)
                .show());
        dataCard.addView(clearBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(dataCard);

        return root;
    }

    public static View buildContactView(Context ctx) {
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(UiKit.dp(ctx, 14), UiKit.dp(ctx, 14), UiKit.dp(ctx, 14), UiKit.dp(ctx, 24));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        // Hero card
        LinearLayout hero = new LinearLayout(ctx);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setBackground(UiKit.gradientBg(UiKit.color(ctx, R.color.primary), UiKit.color(ctx, R.color.primary_dark), 20, ctx));
        hero.setPadding(UiKit.dp(ctx, 20), UiKit.dp(ctx, 24), UiKit.dp(ctx, 20), UiKit.dp(ctx, 24));

        ImageView logo = new ImageView(ctx);
        logo.setImageResource(R.drawable.shop_logo);
        hero.addView(logo, new LinearLayout.LayoutParams(UiKit.dp(ctx, 96), UiKit.dp(ctx, 96)));
        UiKit.space(hero, ctx, 10);

        TextView tUr = UiKit.nastaliq(ctx, Prefs.getShopNameUr(ctx), 24, Color.parseColor("#FDE68A"), true);
        tUr.setGravity(Gravity.CENTER);
        hero.addView(tUr);
        TextView tEn = UiKit.text(ctx, Prefs.getShopNameEn(ctx), 15, Color.WHITE, true);
        tEn.setGravity(Gravity.CENTER);
        hero.addView(tEn);
        UiKit.space(hero, ctx, 6);
        TextView loc = UiKit.text(ctx, "📍 " + Prefs.getLocationUr(ctx) + "\n" + Prefs.getLocationEn(ctx), 13.5f, Color.parseColor("#E2F1ED"), false);
        loc.setGravity(Gravity.CENTER);
        hero.addView(loc);

        root.addView(hero);
        UiKit.space(root, ctx, 14);

        root.addView(buildPhoneCard(ctx, "رابطہ نمبر 1", Prefs.getPhone1(ctx)));
        root.addView(buildPhoneCard(ctx, "رابطہ نمبر 2", Prefs.getPhone2(ctx)));

        // Address Card
        LinearLayout addrCard = UiKit.card(ctx);
        addrCard.addView(UiKit.text(ctx, "📍 دکان کا پتہ", 14.5f, UiKit.color(ctx, R.color.primary_dark), true));
        addrCard.addView(UiKit.text(ctx, Prefs.getLocationUr(ctx) + " (" + Prefs.getLocationEn(ctx) + ")", 14, UiKit.color(ctx, R.color.text_primary), false));
        UiKit.space(addrCard, ctx, 8);
        Button copyAddr = UiKit.outlineBtn(ctx, "📋 پتہ کاپی کریں", UiKit.color(ctx, R.color.primary), UiKit.color(ctx, R.color.primary));
        copyAddr.setOnClickListener(v -> ShareUtil.copyToClipboard(ctx, "پتہ", Prefs.getShopNameEn(ctx) + ", " + Prefs.getLocationEn(ctx)));
        addrCard.addView(copyAddr, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(addrCard);

        return root;
    }

    private static View buildPhoneCard(Context ctx, String label, String phone) {
        LinearLayout card = UiKit.card(ctx);
        LinearLayout top = UiKit.row(ctx);
        top.addView(UiKit.text(ctx, "📞 " + label, 13.5f, UiKit.color(ctx, R.color.text_secondary), true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView num = UiKit.text(ctx, phone, 16, UiKit.color(ctx, R.color.primary_dark), true);
        num.setTextDirection(View.TEXT_DIRECTION_LTR);
        top.addView(num);
        card.addView(top);
        UiKit.space(card, ctx, 8);

        LinearLayout btns = UiKit.row(ctx);
        Button bCall = UiKit.actionBtn(ctx, "کال", UiKit.color(ctx, R.color.primary), Color.WHITE);
        Button bWa = UiKit.actionBtn(ctx, "واٹس ایپ", UiKit.color(ctx, R.color.whatsapp), Color.WHITE);
        Button bSms = UiKit.actionBtn(ctx, "SMS", UiKit.color(ctx, R.color.sms), Color.WHITE);
        Button bCopy = UiKit.outlineBtn(ctx, "کاپی", UiKit.color(ctx, R.color.text_secondary), UiKit.color(ctx, R.color.text_primary));
        bCall.setOnClickListener(v -> ShareUtil.dialPhone(ctx, phone));
        bWa.setOnClickListener(v -> ShareUtil.shareWhatsApp(ctx, phone, "السلام علیکم! " + Prefs.getShopNameUr(ctx)));
        bSms.setOnClickListener(v -> ShareUtil.shareSms(ctx, phone, "السلام علیکم! " + Prefs.getShopNameUr(ctx)));
        bCopy.setOnClickListener(v -> ShareUtil.copyToClipboard(ctx, label, phone));

        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        p.setMarginEnd(UiKit.dp(ctx, 5));
        btns.addView(bCall, p);
        LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        p2.setMarginEnd(UiKit.dp(ctx, 5));
        btns.addView(bWa, p2);
        LinearLayout.LayoutParams p3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        p3.setMarginEnd(UiKit.dp(ctx, 5));
        btns.addView(bSms, p3);
        btns.addView(bCopy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.85f));
        card.addView(btns);
        return card;
    }

    private static LinearLayout kpiPair(Context ctx, String l1, String v1, String l2, String v2) {
        LinearLayout r = UiKit.row(ctx);
        LinearLayout c1 = UiKit.card(ctx);
        c1.setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 10), UiKit.dp(ctx, 12), UiKit.dp(ctx, 10));
        c1.addView(UiKit.text(ctx, l1, 11.5f, UiKit.color(ctx, R.color.text_secondary), true));
        c1.addView(UiKit.text(ctx, v1, 16, UiKit.color(ctx, R.color.primary_dark), true));

        LinearLayout c2 = UiKit.card(ctx);
        c2.setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 10), UiKit.dp(ctx, 12), UiKit.dp(ctx, 10));
        c2.addView(UiKit.text(ctx, l2, 11.5f, UiKit.color(ctx, R.color.text_secondary), true));
        c2.addView(UiKit.text(ctx, v2, 16, UiKit.color(ctx, R.color.accent_dark), true));

        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp1.setMarginEnd(UiKit.dp(ctx, 8));
        lp1.bottomMargin = UiKit.dp(ctx, 8);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp2.bottomMargin = UiKit.dp(ctx, 8);
        r.addView(c1, lp1);
        r.addView(c2, lp2);
        return r;
    }
}
