package com.saeedtailor.master.util;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.net.URLEncoder;

public class ShareUtil {

    public static void shareWhatsApp(Context ctx, String phone, String message) {
        try {
            String normalized = FormatUtil.normalizePkPhone(phone);
            Intent intent;
            if (!normalized.isEmpty()) {
                String url = "https://api.whatsapp.com/send?phone=" + normalized + "&text=" + URLEncoder.encode(message, "UTF-8");
                intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            } else {
                intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_TEXT, message);
                intent.setPackage("com.whatsapp");
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Exception e) {
            try {
                Intent fallback = new Intent(Intent.ACTION_SEND);
                fallback.setType("text/plain");
                fallback.putExtra(Intent.EXTRA_TEXT, message);
                ctx.startActivity(Intent.createChooser(fallback, "شیئر کریں"));
            } catch (Exception ex) {
                Toast.makeText(ctx, "واٹس ایپ دستیاب نہیں ہے", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public static void shareSms(Context ctx, String phone, String message) {
        try {
            Uri uri = Uri.parse("smsto:" + FormatUtil.safe(phone));
            Intent intent = new Intent(Intent.ACTION_SENDTO, uri);
            intent.putExtra("sms_body", message);
            ctx.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(ctx, "SMS ایپ دستیاب نہیں ہے", Toast.LENGTH_SHORT).show();
        }
    }

    public static void dialPhone(Context ctx, String phone) {
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + FormatUtil.safe(phone)));
            ctx.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(ctx, "کال کرنا ممکن نہیں", Toast.LENGTH_SHORT).show();
        }
    }

    public static void sharePdfFile(Context ctx, File pdfFile, String title) {
        try {
            Uri uri = FileProvider.getUriForFile(ctx, ctx.getPackageName() + ".fileprovider", pdfFile);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("application/pdf");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.putExtra(Intent.EXTRA_SUBJECT, title);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            ctx.startActivity(Intent.createChooser(intent, title));
        } catch (Exception e) {
            Toast.makeText(ctx, "PDF شیئر کرنے میں مسئلہ: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public static void shareTextFile(Context ctx, File file, String mime, String title) {
        try {
            Uri uri = FileProvider.getUriForFile(ctx, ctx.getPackageName() + ".fileprovider", file);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType(mime);
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            ctx.startActivity(Intent.createChooser(intent, title));
        } catch (Exception e) {
            Toast.makeText(ctx, "فائل شیئر کرنے میں مسئلہ", Toast.LENGTH_SHORT).show();
        }
    }

    public static void copyToClipboard(Context ctx, String label, String text) {
        ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(label, text));
            Toast.makeText(ctx, "کاپی ہو گیا: " + text, Toast.LENGTH_SHORT).show();
        }
    }
}
