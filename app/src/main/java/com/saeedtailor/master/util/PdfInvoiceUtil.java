package com.saeedtailor.master.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.pdf.PdfDocument;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextDirectionHeuristics;
import android.text.TextPaint;

import com.saeedtailor.master.R;
import com.saeedtailor.master.TailorApp;
import com.saeedtailor.master.model.Measurement;
import com.saeedtailor.master.model.Order;

import java.io.File;
import java.io.FileOutputStream;

public class PdfInvoiceUtil {

    private static final int PAGE_W = 595; // A4 points
    private static final int PAGE_H = 842;

    public static File generateOrderInvoice(Context ctx, Order o, Measurement m) throws Exception {
        PdfDocument doc = new PdfDocument();
        PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 1).create();
        PdfDocument.Page page = doc.startPage(info);
        Canvas canvas = page.getCanvas();

        String shopUr = Prefs.getShopNameUr(ctx);
        String shopEn = Prefs.getShopNameEn(ctx);
        String locUr = Prefs.getLocationUr(ctx);
        String locEn = Prefs.getLocationEn(ctx);
        String p1 = Prefs.getPhone1(ctx);
        String p2 = Prefs.getPhone2(ctx);
        String cur = Prefs.getCurrency(ctx);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Header banner
        p.setColor(Color.parseColor("#0D5C4B"));
        canvas.drawRect(0, 0, PAGE_W, 132, p);
        p.setColor(Color.parseColor("#C89B3C"));
        canvas.drawRect(0, 132, PAGE_W, 138, p);

        // Logo
        Bitmap logo = BitmapFactory.decodeResource(ctx.getResources(), R.drawable.shop_logo);
        if (logo != null) {
            RectF dst = new RectF(28, 22, 114, 108);
            canvas.drawBitmap(logo, null, dst, p);
        }

        drawRtlText(canvas, shopUr, 128, 20, PAGE_W - 154, 28, Color.parseColor("#FDE68A"), TailorApp.nastaliqBold, Layout.Alignment.ALIGN_NORMAL);
        drawRtlText(canvas, shopEn, 128, 66, PAGE_W - 154, 14, Color.WHITE, TailorApp.naskhBold, Layout.Alignment.ALIGN_NORMAL);
        drawRtlText(canvas, "پتہ: " + locUr + " (" + locEn + ")", 128, 86, PAGE_W - 154, 12, Color.parseColor("#E2F1ED"), TailorApp.naskhRegular, Layout.Alignment.ALIGN_NORMAL);
        drawRtlText(canvas, "رابطہ: " + p1 + "  |  " + p2, 128, 106, PAGE_W - 154, 12, Color.parseColor("#FDE68A"), TailorApp.naskhBold, Layout.Alignment.ALIGN_NORMAL);

        int y = 156;
        // Invoice badge
        p.setColor(Color.parseColor("#E6F4F1"));
        canvas.drawRoundRect(new RectF(28, y, PAGE_W - 28, y + 40), 8, 8, p);
        drawRtlText(canvas, "انوائس / رسید نمبر: " + o.orderNo + "      |      آرڈر کی کیفیت: " + Order.statusLabelUr(o.orderStatus),
                38, y + 10, PAGE_W - 76, 13, Color.parseColor("#0D5C4B"), TailorApp.naskhBold, Layout.Alignment.ALIGN_CENTER);

        y += 58;
        // Customer & Dates box
        p.setStyle(Paint.Style.STROKE);
        p.setColor(Color.parseColor("#CBD5E1"));
        p.setStrokeWidth(1.2f);
        canvas.drawRoundRect(new RectF(28, y, PAGE_W - 28, y + 106), 8, 8, p);
        p.setStyle(Paint.Style.FILL);

        drawRtlText(canvas, "کسٹمر کی تفصیل", 42, y + 10, PAGE_W - 84, 13, Color.parseColor("#0D5C4B"), TailorApp.naskhBold, Layout.Alignment.ALIGN_NORMAL);
        p.setColor(Color.parseColor("#E2E8F0"));
        canvas.drawLine(42, y + 32, PAGE_W - 42, y + 32, p);

        drawRtlText(canvas, "نام: " + FormatUtil.safe(o.customerName) + "\nموبائل: " + FormatUtil.safe(o.customerPhone) + "\nپتہ: " + FormatUtil.safe(o.customerAddress),
                310, y + 40, PAGE_W - 350, 12, Color.parseColor("#1E293B"), TailorApp.naskhRegular, Layout.Alignment.ALIGN_NORMAL);
        drawRtlText(canvas, "آرڈر تاریخ: " + FormatUtil.safe(o.orderDate) + "\nڈیلیوری تاریخ: " + FormatUtil.safe(o.deliveryDate) + "\nکپڑے کی قسم: " + FormatUtil.safe(o.garmentType),
                42, y + 40, 250, 12, Color.parseColor("#1E293B"), TailorApp.naskhRegular, Layout.Alignment.ALIGN_NORMAL);

        y += 126;
        // Payment Summary Table
        drawRtlText(canvas, "ادائیگی کی تفصیل", 32, y, PAGE_W - 64, 14, Color.parseColor("#0D5C4B"), TailorApp.naskhBold, Layout.Alignment.ALIGN_NORMAL);
        y += 24;

        p.setColor(Color.parseColor("#0D5C4B"));
        canvas.drawRect(28, y, PAGE_W - 28, y + 30, p);
        drawRtlText(canvas, "تفصیل", 320, y + 6, 235, 12, Color.WHITE, TailorApp.naskhBold, Layout.Alignment.ALIGN_NORMAL);
        drawRtlText(canvas, "تعداد", 230, y + 6, 80, 12, Color.WHITE, TailorApp.naskhBold, Layout.Alignment.ALIGN_CENTER);
        drawRtlText(canvas, "ریٹ", 130, y + 6, 90, 12, Color.WHITE, TailorApp.naskhBold, Layout.Alignment.ALIGN_CENTER);
        drawRtlText(canvas, "رقم", 36, y + 6, 86, 12, Color.WHITE, TailorApp.naskhBold, Layout.Alignment.ALIGN_CENTER);
        y += 30;

        p.setColor(Color.parseColor("#F8FAFC"));
        canvas.drawRect(28, y, PAGE_W - 28, y + 34, p);
        p.setStyle(Paint.Style.STROKE);
        p.setColor(Color.parseColor("#CBD5E1"));
        canvas.drawRect(28, y, PAGE_W - 28, y + 34, p);
        p.setStyle(Paint.Style.FILL);

        drawRtlText(canvas, FormatUtil.safe(o.garmentType) + " سلائی", 320, y + 8, 235, 12, Color.parseColor("#1E293B"), TailorApp.naskhRegular, Layout.Alignment.ALIGN_NORMAL);
        drawRtlText(canvas, String.valueOf(o.quantity), 230, y + 8, 80, 12, Color.parseColor("#1E293B"), TailorApp.naskhRegular, Layout.Alignment.ALIGN_CENTER);
        drawRtlText(canvas, FormatUtil.moneyPlain(o.rate), 130, y + 8, 90, 12, Color.parseColor("#1E293B"), TailorApp.naskhRegular, Layout.Alignment.ALIGN_CENTER);
        drawRtlText(canvas, FormatUtil.moneyPlain(o.totalBill), 36, y + 8, 86, 12, Color.parseColor("#1E293B"), TailorApp.naskhBold, Layout.Alignment.ALIGN_CENTER);
        y += 46;

        // Totals card
        p.setColor(Color.parseColor("#FFFBEB"));
        canvas.drawRoundRect(new RectF(28, y, 290, y + 108), 8, 8, p);
        p.setStyle(Paint.Style.STROKE);
        p.setColor(Color.parseColor("#F59E0B"));
        canvas.drawRoundRect(new RectF(28, y, 290, y + 108), 8, 8, p);
        p.setStyle(Paint.Style.FILL);

        drawRtlText(canvas,
                "کل بل: " + FormatUtil.money(o.totalBill, cur) + "\n" +
                "ایڈوانس / وصول شدہ: " + FormatUtil.money(o.advancePayment, cur) + "\n" +
                "بقایا رقم: " + FormatUtil.money(o.remainingAmount, cur) + "\n" +
                "حیثیت: " + Order.payStatusLabelUr(o.paymentStatus),
                42, y + 12, 236, 13, Color.parseColor("#78350F"), TailorApp.naskhBold, Layout.Alignment.ALIGN_NORMAL);

        if (o.notes != null && !o.notes.trim().isEmpty()) {
            drawRtlText(canvas, "خصوصی نوٹ:\n" + o.notes, 310, y + 10, PAGE_W - 344, 12, Color.parseColor("#475569"), TailorApp.naskhRegular, Layout.Alignment.ALIGN_NORMAL);
        }

        y += 130;
        // Measurements block if available
        if (m != null) {
            drawRtlText(canvas, "پیمائش کی تفصیل (" + FormatUtil.safe(m.garmentType) + ")", 32, y, PAGE_W - 64, 14, Color.parseColor("#0D5C4B"), TailorApp.naskhBold, Layout.Alignment.ALIGN_NORMAL);
            y += 26;
            p.setColor(Color.parseColor("#F0FDF9"));
            canvas.drawRoundRect(new RectF(28, y, PAGE_W - 28, y + 115), 8, 8, p);
            p.setStyle(Paint.Style.STROKE);
            p.setColor(Color.parseColor("#0D5C4B"));
            canvas.drawRoundRect(new RectF(28, y, PAGE_W - 28, y + 115), 8, 8, p);
            p.setStyle(Paint.Style.FILL);

            String col1 = "لمبائی: " + val(m.length) + "\nکندھا: " + val(m.shoulder) + "\nسینہ: " + val(m.chest) + "\nآستین: " + val(m.sleeve);
            String col2 = "کالر: " + val(m.collar) + "\nشلوار لمبائی: " + val(m.shalwarLength) + "\nپائنچہ: " + val(m.pancha) + "\nدیگر: " + val(m.otherNotes);
            drawRtlText(canvas, col1, 310, y + 12, 240, 12, Color.parseColor("#1E293B"), TailorApp.naskhRegular, Layout.Alignment.ALIGN_NORMAL);
            drawRtlText(canvas, col2, 42, y + 12, 240, 12, Color.parseColor("#1E293B"), TailorApp.naskhRegular, Layout.Alignment.ALIGN_NORMAL);
            y += 132;
        }

        // Footer note
        p.setColor(Color.parseColor("#094336"));
        canvas.drawRect(0, PAGE_H - 68, PAGE_W, PAGE_H, p);
        p.setColor(Color.parseColor("#C89B3C"));
        canvas.drawRect(0, PAGE_H - 72, PAGE_W, PAGE_H - 68, p);
        drawRtlText(canvas, "سعید ٹیلر ماسٹر تشریف آوری کا شکریہ! کپڑے وقت پر لینے کی کوشش کریں۔",
                28, PAGE_H - 56, PAGE_W - 56, 12, Color.parseColor("#FDE68A"), TailorApp.naskhBold, Layout.Alignment.ALIGN_CENTER);
        drawRtlText(canvas, locEn + "  |  " + p1 + "  |  " + p2,
                28, PAGE_H - 32, PAGE_W - 56, 11, Color.WHITE, TailorApp.naskhRegular, Layout.Alignment.ALIGN_CENTER);

        doc.finishPage(page);

        File dir = new File(ctx.getCacheDir(), "invoices");
        if (!dir.exists()) dir.mkdirs();
        File outFile = new File(dir, "Invoice_" + o.orderNo + ".pdf");
        FileOutputStream fos = new FileOutputStream(outFile);
        doc.writeTo(fos);
        fos.flush();
        fos.close();
        doc.close();
        return outFile;
    }

    public static File generateTextReportPdf(Context ctx, String title, String reportBody) throws Exception {
        PdfDocument doc = new PdfDocument();
        PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 1).create();
        PdfDocument.Page page = doc.startPage(info);
        Canvas canvas = page.getCanvas();

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.parseColor("#0D5C4B"));
        canvas.drawRect(0, 0, PAGE_W, 96, p);
        p.setColor(Color.parseColor("#C89B3C"));
        canvas.drawRect(0, 96, PAGE_W, 102, p);

        drawRtlText(canvas, Prefs.getShopNameUr(ctx) + " — " + title, 28, 22, PAGE_W - 56, 20, Color.parseColor("#FDE68A"), TailorApp.nastaliqBold, Layout.Alignment.ALIGN_CENTER);
        drawRtlText(canvas, Prefs.getLocationUr(ctx) + "  |  " + Prefs.getPhone1(ctx) + "  |  " + Prefs.getPhone2(ctx),
                28, 66, PAGE_W - 56, 11, Color.WHITE, TailorApp.naskhRegular, Layout.Alignment.ALIGN_CENTER);

        drawRtlText(canvas, reportBody, 32, 120, PAGE_W - 64, 12, Color.parseColor("#1E293B"), TailorApp.naskhRegular, Layout.Alignment.ALIGN_NORMAL);

        doc.finishPage(page);
        File dir = new File(ctx.getCacheDir(), "invoices");
        if (!dir.exists()) dir.mkdirs();
        File outFile = new File(dir, "Report_" + System.currentTimeMillis() + ".pdf");
        FileOutputStream fos = new FileOutputStream(outFile);
        doc.writeTo(fos);
        fos.flush();
        fos.close();
        doc.close();
        return outFile;
    }

    private static String val(String s) {
        return s == null || s.trim().isEmpty() ? "-" : s.trim();
    }

    private static void drawRtlText(Canvas canvas, String text, int x, int y, int width, float sp, int color,
                                    android.graphics.Typeface tf, Layout.Alignment align) {
        if (text == null || text.isEmpty()) return;
        TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(color);
        tp.setTextSize(sp);
        if (tf != null) tp.setTypeface(tf);
        StaticLayout layout = StaticLayout.Builder.obtain(text, 0, text.length(), tp, Math.max(20, width))
                .setAlignment(align)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setLineSpacing(2f, 1.15f)
                .setIncludePad(true)
                .build();
        canvas.save();
        canvas.translate(x, y);
        layout.draw(canvas);
        canvas.restore();
    }
}
