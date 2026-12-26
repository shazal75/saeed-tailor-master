package com.saeedtailor.master.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.saeedtailor.master.R;
import com.saeedtailor.master.TailorApp;
import com.saeedtailor.master.data.DatabaseHelper;
import com.saeedtailor.master.model.Customer;
import com.saeedtailor.master.model.Measurement;
import com.saeedtailor.master.model.Order;
import com.saeedtailor.master.model.Payment;
import com.saeedtailor.master.util.FormatUtil;
import com.saeedtailor.master.util.Prefs;
import com.saeedtailor.master.util.ShareUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    public static final String SCREEN_DASHBOARD = "dashboard";
    public static final String SCREEN_CUSTOMERS = "customers";
    public static final String SCREEN_MEASUREMENTS = "measurements";
    public static final String SCREEN_ORDERS = "orders";
    public static final String SCREEN_PAYMENTS = "payments";
    public static final String SCREEN_REPORTS = "reports";
    public static final String SCREEN_SIZE_CHART = "size_chart";
    public static final String SCREEN_SETTINGS = "settings";
    public static final String SCREEN_CONTACT = "contact";

    private DatabaseHelper db;
    private String currentScreen = SCREEN_DASHBOARD;
    private String orderStatusFilter = "All";
    private String paymentFilter = "All";
    private String customerQuery = "";
    private String measureQuery = "";
    private String orderQuery = "";

    private TextView headerTitle;
    private TextView headerSub;
    private Button headerBackBtn;
    private ScrollView contentScroll;
    private FrameLayout contentHolder;
    private LinearLayout[] navItems = new LinearLayout[5];
    private TextView[] navIcons = new TextView[5];
    private TextView[] navLabels = new TextView[5];

    private ActivityResultLauncher<String> pickSizeChartLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = DatabaseHelper.getInstance(this);

        pickSizeChartLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) saveCustomSizeChart(uri);
        });

        buildShell();
        navigateTo(SCREEN_DASHBOARD);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!SCREEN_DASHBOARD.equals(currentScreen)) {
                    navigateTo(SCREEN_DASHBOARD);
                } else {
                    finish();
                }
            }
        });
    }

    private void buildShell() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(UiKit.color(this, R.color.bg));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        // Top App Bar
        LinearLayout appBar = UiKit.row(this);
        appBar.setBackground(UiKit.gradientBg(UiKit.color(this, R.color.primary_dark), UiKit.color(this, R.color.primary), 0, this));
        appBar.setPadding(UiKit.dp(this, 12), UiKit.dp(this, 10), UiKit.dp(this, 12), UiKit.dp(this, 10));
        appBar.setElevation(UiKit.dp(this, 4));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.shop_logo);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(UiKit.dp(this, 42), UiKit.dp(this, 42));
        logoLp.setMarginEnd(UiKit.dp(this, 10));
        appBar.addView(logo, logoLp);

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        headerTitle = UiKit.nastaliq(this, Prefs.getShopNameUr(this), 20, Color.parseColor("#FDE68A"), true);
        headerSub = UiKit.text(this, "ڈیش بورڈ", 12, Color.parseColor("#E2F1ED"), false);
        titleCol.addView(headerTitle);
        titleCol.addView(headerSub);
        appBar.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        headerBackBtn = UiKit.actionBtn(this, "← واپس", UiKit.color(this, R.color.accent), UiKit.color(this, R.color.primary_dark));
        headerBackBtn.setOnClickListener(v -> navigateTo(SCREEN_DASHBOARD));
        headerBackBtn.setVisibility(View.GONE);
        appBar.addView(headerBackBtn);

        root.addView(appBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Gold accent divider line
        View goldLine = new View(this);
        goldLine.setBackgroundColor(UiKit.color(this, R.color.accent));
        root.addView(goldLine, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(this, 3)));

        // Content Scroll Area
        contentScroll = new ScrollView(this);
        contentScroll.setFillViewport(true);
        contentHolder = new FrameLayout(this);
        contentScroll.addView(contentHolder, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(contentScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Bottom Navigation Bar
        View navDivider = new View(this);
        navDivider.setBackgroundColor(UiKit.color(this, R.color.border));
        root.addView(navDivider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(this, 1)));

        LinearLayout bottomNav = UiKit.row(this);
        bottomNav.setBackgroundColor(Color.WHITE);
        bottomNav.setElevation(UiKit.dp(this, 8));
        bottomNav.setPadding(UiKit.dp(this, 4), UiKit.dp(this, 6), UiKit.dp(this, 4), UiKit.dp(this, 8));

        String[] icons = {"🏠", "👤", "📏", "📅", "⋯"};
        String[] labels = {"ڈیش بورڈ", "کسٹمرز", "پیمائش", "آرڈرز", "مزید"};
        String[] targets = {SCREEN_DASHBOARD, SCREEN_CUSTOMERS, SCREEN_MEASUREMENTS, SCREEN_ORDERS, "more"};

        for (int i = 0; i < 5; i++) {
            final String target = targets[i];
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setPadding(UiKit.dp(this, 4), UiKit.dp(this, 4), UiKit.dp(this, 4), UiKit.dp(this, 4));
            TextView ic = UiKit.text(this, icons[i], 18, UiKit.color(this, R.color.text_secondary), false);
            ic.setGravity(Gravity.CENTER);
            TextView lb = UiKit.text(this, labels[i], 11f, UiKit.color(this, R.color.text_secondary), true);
            lb.setGravity(Gravity.CENTER);
            item.addView(ic);
            item.addView(lb);
            item.setOnClickListener(v -> {
                if ("more".equals(target)) showMoreMenu();
                else navigateTo(target);
            });
            navItems[i] = item;
            navIcons[i] = ic;
            navLabels[i] = lb;
            bottomNav.addView(item, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }

        root.addView(bottomNav, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(root);
    }

    private void showMoreMenu() {
        String[] opts = {
                "💰 ادائیگیاں (Payments)",
                "📄 رپورٹس (Reports)",
                "📷 سائز چارٹ (Size Chart)",
                "⚙ سیٹنگز (Settings)",
                "📞 رابطہ (Contact)"
        };
        String[] screens = {SCREEN_PAYMENTS, SCREEN_REPORTS, SCREEN_SIZE_CHART, SCREEN_SETTINGS, SCREEN_CONTACT};
        new AlertDialog.Builder(this, R.style.TailorDialog)
                .setTitle("مزید مینو")
                .setItems(opts, (d, which) -> navigateTo(screens[which]))
                .show();
    }

    private void navigateTo(String screen) {
        currentScreen = screen;
        headerTitle.setText(Prefs.getShopNameUr(this));
        headerBackBtn.setVisibility(SCREEN_DASHBOARD.equals(screen) ? View.GONE : View.VISIBLE);

        String sub = "ڈیش بورڈ";
        int activeNav = 0;
        switch (screen) {
            case SCREEN_DASHBOARD: sub = "ڈیش بورڈ — ہوم مینو"; activeNav = 0; break;
            case SCREEN_CUSTOMERS: sub = "کسٹمر مینجمنٹ"; activeNav = 1; break;
            case SCREEN_MEASUREMENTS: sub = "پیمائش فارم اور ریکارڈ"; activeNav = 2; break;
            case SCREEN_ORDERS: sub = "آرڈرز کی تفصیل"; activeNav = 3; break;
            case SCREEN_PAYMENTS: sub = "ادائیگی کا خلاصہ"; activeNav = 4; break;
            case SCREEN_REPORTS: sub = "رپورٹس اور شیئرنگ"; activeNav = 4; break;
            case SCREEN_SIZE_CHART: sub = "سائز چارٹ"; activeNav = 4; break;
            case SCREEN_SETTINGS: sub = "سیٹنگز"; activeNav = 4; break;
            case SCREEN_CONTACT: sub = "دکان سے رابطہ"; activeNav = 4; break;
        }
        headerSub.setText(sub);
        for (int i = 0; i < 5; i++) {
            boolean act = (i == activeNav);
            navItems[i].setBackground(act ? UiKit.roundBg(UiKit.color(this, R.color.primary_light), 0, 0, 12, this) : null);
            navLabels[i].setTextColor(UiKit.color(this, act ? R.color.primary_dark : R.color.text_secondary));
        }

        contentHolder.removeAllViews();
        View view;
        switch (screen) {
            case SCREEN_CUSTOMERS: view = buildCustomersView(); break;
            case SCREEN_MEASUREMENTS: view = buildMeasurementsView(); break;
            case SCREEN_ORDERS: view = buildOrdersView(); break;
            case SCREEN_PAYMENTS: view = buildPaymentsView(); break;
            case SCREEN_REPORTS: view = ReportsContactHelper.buildReportsView(this, "daily", null); break;
            case SCREEN_SIZE_CHART:
                view = ReportsContactHelper.buildSizeChartView(this,
                        () -> pickSizeChartLauncher.launch("image/*"),
                        () -> {
                            String p = Prefs.getCustomSizeChartPath(this);
                            if (p != null) new File(p).delete();
                            Prefs.setCustomSizeChartPath(this, null);
                            Toast.makeText(this, "ڈیفالٹ سائز چارٹ واپس آ گیا", Toast.LENGTH_SHORT).show();
                            navigateTo(SCREEN_SIZE_CHART);
                        });
                break;
            case SCREEN_SETTINGS: view = ReportsContactHelper.buildSettingsView(this, () -> navigateTo(SCREEN_SETTINGS)); break;
            case SCREEN_CONTACT: view = ReportsContactHelper.buildContactView(this); break;
            default: view = buildDashboardView(); break;
        }
        contentHolder.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        contentScroll.scrollTo(0, 0);
    }

    // ==================== 1. DASHBOARD ====================
    private View buildDashboardView() {
        DatabaseHelper.DashboardStats st = db.getDashboardStats();
        String cur = Prefs.getCurrency(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 12), UiKit.dp(this, 14), UiKit.dp(this, 24));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        // Welcome shop card
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setBackground(UiKit.gradientBg(UiKit.color(this, R.color.primary), UiKit.color(this, R.color.primary_mid), 18, this));
        hero.setPadding(UiKit.dp(this, 16), UiKit.dp(this, 14), UiKit.dp(this, 16), UiKit.dp(this, 14));
        hero.addView(UiKit.text(this, "خوش آمدید — " + Prefs.getShopNameEn(this), 14, Color.parseColor("#FDE68A"), true));
        hero.addView(UiKit.text(this, "📍 " + Prefs.getLocationUr(this) + "  |  📞 " + Prefs.getPhone1(this), 12, Color.parseColor("#E2F1ED"), false));
        UiKit.space(hero, this, 10);

        LinearLayout quickBtns = UiKit.row(this);
        Button btnNewOrder = UiKit.actionBtn(this, "+ نیا آرڈر", UiKit.color(this, R.color.accent), UiKit.color(this, R.color.primary_dark));
        Button btnNewMeasure = UiKit.actionBtn(this, "+ نئی پیمائش", Color.WHITE, UiKit.color(this, R.color.primary_dark));
        Button btnNewCust = UiKit.actionBtn(this, "+ کسٹمر", Color.parseColor("#D1FAE5"), UiKit.color(this, R.color.primary_dark));
        btnNewOrder.setOnClickListener(v -> FormsHelper.showOrderDialog(this, null, null, () -> navigateTo(SCREEN_DASHBOARD)));
        btnNewMeasure.setOnClickListener(v -> FormsHelper.showMeasurementDialog(this, null, null, () -> navigateTo(SCREEN_DASHBOARD)));
        btnNewCust.setOnClickListener(v -> FormsHelper.showCustomerDialog(this, null, () -> navigateTo(SCREEN_DASHBOARD)));
        LinearLayout.LayoutParams ql1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ql1.setMarginEnd(UiKit.dp(this, 6));
        quickBtns.addView(btnNewOrder, ql1);
        LinearLayout.LayoutParams ql2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ql2.setMarginEnd(UiKit.dp(this, 6));
        quickBtns.addView(btnNewMeasure, ql2);
        quickBtns.addView(btnNewCust, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f));
        hero.addView(quickBtns);
        root.addView(hero);
        UiKit.space(root, this, 12);

        // Main 4 Dashboard KPIs
        root.addView(kpiGridRow(
                statTile("👤", "کل کسٹمرز", String.valueOf(st.totalCustomers), R.color.primary, R.color.primary_light, () -> navigateTo(SCREEN_CUSTOMERS)),
                statTile("⏳", "زیر التواء آرڈرز", String.valueOf(st.pendingOrders + st.stitchingOrders + st.readyOrders), R.color.status_pending, R.color.status_pending_bg, () -> {
                    orderStatusFilter = "Pending";
                    navigateTo(SCREEN_ORDERS);
                })
        ));
        root.addView(kpiGridRow(
                statTile("✅", "مکمل آرڈرز", String.valueOf(st.completedOrders), R.color.paid, R.color.paid_bg, () -> {
                    orderStatusFilter = "Delivered";
                    navigateTo(SCREEN_ORDERS);
                }),
                statTile("💰", "کل آمدنی", FormatUtil.money(st.totalIncome, cur), R.color.accent_dark, R.color.accent_light, () -> navigateTo(SCREEN_PAYMENTS))
        ));

        // Extra balance strip
        LinearLayout balStrip = UiKit.card(this);
        LinearLayout br = UiKit.row(this);
        br.addView(UiKit.text(this, "بقایا واجب الوصول: " + FormatUtil.money(st.totalRemaining, cur), 13, UiKit.color(this, st.totalRemaining > 0 ? R.color.unpaid : R.color.paid), true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        br.addView(UiKit.pill(this, "آج ڈیلیوری: " + st.dueToday, UiKit.color(this, R.color.primary_dark), UiKit.color(this, R.color.primary_light)));
        balStrip.addView(br);
        balStrip.setOnClickListener(v -> navigateTo(SCREEN_PAYMENTS));
        root.addView(balStrip);

        // Home Screen 9-Item Menu Grid
        UiKit.space(root, this, 4);
        root.addView(UiKit.text(this, "مین مینو", 15, UiKit.color(this, R.color.primary_dark), true));
        UiKit.space(root, this, 8);

        String[][] menu = {
                {"🏠", "ڈیش بورڈ", SCREEN_DASHBOARD},
                {"👤", "کسٹمرز", SCREEN_CUSTOMERS},
                {"📏", "پیمائش", SCREEN_MEASUREMENTS},
                {"📅", "آرڈرز", SCREEN_ORDERS},
                {"💰", "ادائیگیاں", SCREEN_PAYMENTS},
                {"📄", "رپورٹس", SCREEN_REPORTS},
                {"📷", "سائز چارٹ", SCREEN_SIZE_CHART},
                {"⚙", "سیٹنگز", SCREEN_SETTINGS},
                {"📞", "رابطہ", SCREEN_CONTACT}
        };

        for (int row = 0; row < 3; row++) {
            LinearLayout mr = UiKit.row(this);
            for (int col = 0; col < 3; col++) {
                String[] item = menu[row * 3 + col];
                LinearLayout tile = new LinearLayout(this);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER);
                tile.setBackground(UiKit.roundBg(Color.WHITE, UiKit.color(this, R.color.border), 1f, 14, this));
                tile.setPadding(UiKit.dp(this, 6), UiKit.dp(this, 12), UiKit.dp(this, 6), UiKit.dp(this, 12));
                tile.setElevation(UiKit.dp(this, 1.5f));
                TextView ic = UiKit.text(this, item[0], 22, UiKit.color(this, R.color.primary), false);
                ic.setGravity(Gravity.CENTER);
                TextView lb = UiKit.text(this, item[1], 12.5f, UiKit.color(this, R.color.text_primary), true);
                lb.setGravity(Gravity.CENTER);
                tile.addView(ic);
                tile.addView(lb);
                final String target = item[2];
                tile.setOnClickListener(v -> navigateTo(target));
                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (col < 2) tlp.setMarginEnd(UiKit.dp(this, 8));
                tlp.bottomMargin = UiKit.dp(this, 8);
                mr.addView(tile, tlp);
            }
            root.addView(mr);
        }

        // Recent orders preview
        UiKit.space(root, this, 6);
        LinearLayout recHeader = UiKit.row(this);
        recHeader.addView(UiKit.text(this, "حالیہ آرڈرز", 15, UiKit.color(this, R.color.primary_dark), true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView seeAll = UiKit.text(this, "سب دیکھیں ←", 12.5f, UiKit.color(this, R.color.primary), true);
        seeAll.setOnClickListener(v -> {
            orderStatusFilter = "All";
            navigateTo(SCREEN_ORDERS);
        });
        recHeader.addView(seeAll);
        root.addView(recHeader);
        UiKit.space(root, this, 6);

        List<Order> recent = db.getOrders("", "All", "All", 0);
        int limit = Math.min(3, recent.size());
        if (limit == 0) {
            root.addView(UiKit.emptyState(this, "📅", "کوئی آرڈر موجود نہیں", "+ نیا آرڈر دبائیں"));
        } else {
            for (int i = 0; i < limit; i++) {
                root.addView(buildOrderCard(recent.get(i), () -> navigateTo(SCREEN_DASHBOARD)));
            }
        }
        return root;
    }

    private LinearLayout kpiGridRow(View left, View right) {
        LinearLayout r = UiKit.row(this);
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        l1.setMarginEnd(UiKit.dp(this, 8));
        l1.bottomMargin = UiKit.dp(this, 8);
        LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        l2.bottomMargin = UiKit.dp(this, 8);
        r.addView(left, l1);
        r.addView(right, l2);
        return r;
    }

    private View statTile(String emoji, String label, String value, int colorRes, int bgRes, Runnable onClick) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(UiKit.roundBg(Color.WHITE, UiKit.color(this, bgRes), 1.5f, 14, this));
        card.setPadding(UiKit.dp(this, 12), UiKit.dp(this, 12), UiKit.dp(this, 12), UiKit.dp(this, 12));
        card.setElevation(UiKit.dp(this, 2));
        LinearLayout top = UiKit.row(this);
        TextView badge = UiKit.text(this, emoji, 18, UiKit.color(this, colorRes), false);
        badge.setGravity(Gravity.CENTER);
        badge.setPadding(UiKit.dp(this, 6), UiKit.dp(this, 3), UiKit.dp(this, 6), UiKit.dp(this, 3));
        badge.setBackground(UiKit.roundBg(UiKit.color(this, bgRes), 0, 0, 10, this));
        top.addView(badge);
        UiKit.hSpace(top, this, 8);
        top.addView(UiKit.text(this, label, 12, UiKit.color(this, R.color.text_secondary), true));
        card.addView(top);
        UiKit.space(card, this, 6);
        card.addView(UiKit.text(this, value, 17, UiKit.color(this, colorRes), true));
        card.setOnClickListener(v -> onClick.run());
        return card;
    }

    // ==================== 2. CUSTOMERS ====================
    private View buildCustomersView() {
        boolean showDel = Prefs.showDeleteButtons(this);
        String cur = Prefs.getCurrency(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 12), UiKit.dp(this, 14), UiKit.dp(this, 24));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout topBar = UiKit.row(this);
        EditText search = UiKit.inputField(this, "🔍 نام یا فون نمبر تلاش کریں...", customerQuery, InputType.TYPE_CLASS_TEXT);
        Button addBtn = UiKit.actionBtn(this, "+ نیا کسٹمر", UiKit.color(this, R.color.primary), Color.WHITE);
        addBtn.setOnClickListener(v -> FormsHelper.showCustomerDialog(this, null, () -> navigateTo(SCREEN_CUSTOMERS)));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        slp.setMarginEnd(UiKit.dp(this, 8));
        topBar.addView(search, slp);
        topBar.addView(addBtn);
        root.addView(topBar);
        UiKit.space(root, this, 10);

        LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(listBox);

        Runnable render = () -> {
            listBox.removeAllViews();
            List<Customer> items = db.getCustomers(customerQuery);
            if (items.isEmpty()) {
                listBox.addView(UiKit.emptyState(this, "👤", "کوئی کسٹمر نہیں ملا", "نیا کسٹمر شامل کرنے کے لیے اوپر + دبائیں"));
                return;
            }
            for (Customer c : items) {
                LinearLayout card = UiKit.card(this);
                LinearLayout h = UiKit.row(this);
                h.addView(UiKit.text(this, c.name, 15.5f, UiKit.color(this, R.color.primary_dark), true),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                h.addView(UiKit.pill(this,
                        c.totalBalance > 0 ? "بقایا: " + FormatUtil.money(c.totalBalance, cur) : "ادا شدہ",
                        c.totalBalance > 0 ? UiKit.color(this, R.color.unpaid) : UiKit.color(this, R.color.paid),
                        c.totalBalance > 0 ? UiKit.color(this, R.color.unpaid_bg) : UiKit.color(this, R.color.paid_bg)));
                card.addView(h);

                if (c.phone != null && !c.phone.isEmpty())
                    card.addView(UiKit.text(this, "📞 " + c.phone + (c.address != null && !c.address.isEmpty() ? "  |  📍 " + c.address : ""),
                            12.5f, UiKit.color(this, R.color.text_secondary), false));
                card.addView(UiKit.text(this, "آرڈرز: " + c.orderCount + "   |   پیمائش: " + c.measurementCount,
                        12, UiKit.color(this, R.color.text_primary), false));
                UiKit.space(card, this, 8);

                LinearLayout actions = UiKit.row(this);
                Button bHist = UiKit.outlineBtn(this, "ہسٹری", UiKit.color(this, R.color.primary), UiKit.color(this, R.color.primary));
                Button bEdit = UiKit.outlineBtn(this, "ترمیم", UiKit.color(this, R.color.accent_dark), UiKit.color(this, R.color.accent_dark));
                Button bOrder = UiKit.actionBtn(this, "+ آرڈر", UiKit.color(this, R.color.primary_light), UiKit.color(this, R.color.primary_dark));
                bHist.setOnClickListener(v -> FormsHelper.showCustomerHistoryDialog(this, c, () -> navigateTo(SCREEN_CUSTOMERS)));
                bEdit.setOnClickListener(v -> FormsHelper.showCustomerDialog(this, c, () -> navigateTo(SCREEN_CUSTOMERS)));
                bOrder.setOnClickListener(v -> FormsHelper.showOrderDialog(this, null, c, () -> navigateTo(SCREEN_ORDERS)));

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMarginEnd(UiKit.dp(this, 5));
                actions.addView(bHist, lp);
                LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f);
                lp2.setMarginEnd(UiKit.dp(this, 5));
                actions.addView(bEdit, lp2);
                LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (showDel) lp3.setMarginEnd(UiKit.dp(this, 5));
                actions.addView(bOrder, lp3);

                if (showDel) {
                    Button bDel = UiKit.actionBtn(this, "🗑 حذف", UiKit.color(this, R.color.danger_bg), UiKit.color(this, R.color.danger));
                    bDel.setOnClickListener(v -> UiKit.confirmDelete(this, c.name, () -> {
                        db.deleteCustomer(c.id);
                        Toast.makeText(this, "کسٹمر حذف کر دیا گیا", Toast.LENGTH_SHORT).show();
                        navigateTo(SCREEN_CUSTOMERS);
                    }));
                    actions.addView(bDel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.95f));
                }
                card.addView(actions);
                listBox.addView(card);
            }
        };

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                customerQuery = s.toString();
                render.run();
            }
        });
        render.run();
        return root;
    }

    // ==================== 3. MEASUREMENTS ====================
    private View buildMeasurementsView() {
        boolean showDel = Prefs.showDeleteButtons(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 12), UiKit.dp(this, 14), UiKit.dp(this, 24));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout topBar = UiKit.row(this);
        EditText search = UiKit.inputField(this, "🔍 نام، فون یا کپڑے کی قسم...", measureQuery, InputType.TYPE_CLASS_TEXT);
        Button addBtn = UiKit.actionBtn(this, "+ نئی پیمائش", UiKit.color(this, R.color.primary), Color.WHITE);
        addBtn.setOnClickListener(v -> FormsHelper.showMeasurementDialog(this, null, null, () -> navigateTo(SCREEN_MEASUREMENTS)));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        slp.setMarginEnd(UiKit.dp(this, 8));
        topBar.addView(search, slp);
        topBar.addView(addBtn);
        root.addView(topBar);
        UiKit.space(root, this, 6);

        Button chartBtn = UiKit.outlineBtn(this, "📷 سائز چارٹ دیکھیں (Reference Size Chart)", UiKit.color(this, R.color.accent_dark), UiKit.color(this, R.color.accent_dark));
        chartBtn.setOnClickListener(v -> navigateTo(SCREEN_SIZE_CHART));
        root.addView(chartBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        UiKit.space(root, this, 10);

        LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(listBox);

        Runnable render = () -> {
            listBox.removeAllViews();
            List<Measurement> items = db.getMeasurements(measureQuery, 0);
            if (items.isEmpty()) {
                listBox.addView(UiKit.emptyState(this, "📏", "کوئی پیمائش نہیں ملی", "+ نئی پیمائش شامل کریں"));
                return;
            }
            for (Measurement m : items) {
                LinearLayout card = UiKit.card(this);
                LinearLayout h = UiKit.row(this);
                h.addView(UiKit.text(this, m.name, 15.5f, UiKit.color(this, R.color.primary_dark), true),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                h.addView(UiKit.pill(this, m.garmentType, UiKit.color(this, R.color.accent_dark), UiKit.color(this, R.color.accent_light)));
                card.addView(h);
                if (m.phone != null && !m.phone.isEmpty()) {
                    card.addView(UiKit.text(this, "📞 " + m.phone + (m.address != null && !m.address.isEmpty() ? "  |  📍 " + m.address : ""),
                            12, UiKit.color(this, R.color.text_secondary), false));
                }
                UiKit.space(card, this, 6);

                // Clean measurement grid
                LinearLayout grid = new LinearLayout(this);
                grid.setOrientation(LinearLayout.VERTICAL);
                grid.setBackground(UiKit.roundBg(UiKit.color(this, R.color.bg), UiKit.color(this, R.color.border), 1f, 10, this));
                grid.setPadding(UiKit.dp(this, 10), UiKit.dp(this, 8), UiKit.dp(this, 10), UiKit.dp(this, 8));
                grid.addView(UiKit.text(this,
                        "لمبائی: " + dash(m.length) + "   •   کندھا: " + dash(m.shoulder) + "   •   سینہ: " + dash(m.chest) + "   •   آستین: " + dash(m.sleeve),
                        12.5f, UiKit.color(this, R.color.text_primary), true));
                grid.addView(UiKit.text(this,
                        "کالر: " + dash(m.collar) + "   •   شلوار لمبائی: " + dash(m.shalwarLength) + "   •   پائنچہ: " + dash(m.pancha),
                        12.5f, UiKit.color(this, R.color.text_primary), true));
                if (m.otherNotes != null && !m.otherNotes.isEmpty()) {
                    grid.addView(UiKit.text(this, "دیگر پیمائش: " + m.otherNotes, 12, UiKit.color(this, R.color.text_secondary), false));
                }
                card.addView(grid);
                UiKit.space(card, this, 8);

                LinearLayout actions = UiKit.row(this);
                Button bEdit = UiKit.outlineBtn(this, "ترمیم", UiKit.color(this, R.color.primary), UiKit.color(this, R.color.primary));
                Button bWa = UiKit.actionBtn(this, "واٹس ایپ", UiKit.color(this, R.color.whatsapp), Color.WHITE);
                bEdit.setOnClickListener(v -> FormsHelper.showMeasurementDialog(this, m, null, () -> navigateTo(SCREEN_MEASUREMENTS)));
                bWa.setOnClickListener(v -> ShareUtil.shareWhatsApp(this, m.phone,
                        "✂️ " + Prefs.getShopNameUr(this) + "\nپیمائش: " + m.name + " (" + m.garmentType + ")\n" +
                        "لمبائی: " + dash(m.length) + " | کندھا: " + dash(m.shoulder) + " | سینہ: " + dash(m.chest) +
                        " | آستین: " + dash(m.sleeve) + " | کالر: " + dash(m.collar) +
                        " | شلوار: " + dash(m.shalwarLength) + " | پائنچہ: " + dash(m.pancha) +
                        "\nدیگر: " + dash(m.otherNotes)));

                LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                l1.setMarginEnd(UiKit.dp(this, 6));
                actions.addView(bEdit, l1);
                LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (showDel) l2.setMarginEnd(UiKit.dp(this, 6));
                actions.addView(bWa, l2);

                if (showDel) {
                    Button bDel = UiKit.actionBtn(this, "🗑 حذف", UiKit.color(this, R.color.danger_bg), UiKit.color(this, R.color.danger));
                    bDel.setOnClickListener(v -> UiKit.confirmDelete(this, m.name + " - " + m.garmentType, () -> {
                        db.deleteMeasurement(m.id);
                        Toast.makeText(this, "پیمائش حذف ہو گئی", Toast.LENGTH_SHORT).show();
                        navigateTo(SCREEN_MEASUREMENTS);
                    }));
                    actions.addView(bDel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                }
                card.addView(actions);
                listBox.addView(card);
            }
        };

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                measureQuery = s.toString();
                render.run();
            }
        });
        render.run();
        return root;
    }

    // ==================== 4. ORDERS ====================
    private View buildOrdersView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 12), UiKit.dp(this, 14), UiKit.dp(this, 24));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout topBar = UiKit.row(this);
        EditText search = UiKit.inputField(this, "🔍 نام، آرڈر نمبر یا فون...", orderQuery, InputType.TYPE_CLASS_TEXT);
        Button addBtn = UiKit.actionBtn(this, "+ نیا آرڈر", UiKit.color(this, R.color.primary), Color.WHITE);
        addBtn.setOnClickListener(v -> FormsHelper.showOrderDialog(this, null, null, () -> navigateTo(SCREEN_ORDERS)));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        slp.setMarginEnd(UiKit.dp(this, 8));
        topBar.addView(search, slp);
        topBar.addView(addBtn);
        root.addView(topBar);
        UiKit.space(root, this, 8);

        // Status filter chips
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = UiKit.row(this);
        String[] keys = {"All", Order.STATUS_PENDING, Order.STATUS_STITCHING, Order.STATUS_READY, Order.STATUS_DELIVERED};
        String[] labels = {"سب", "زیر التواء", "سلائی جاری", "تیار", "حوالہ کیا گیا"};
        for (int i = 0; i < keys.length; i++) {
            final String k = keys[i];
            boolean act = k.equals(orderStatusFilter);
            Button chip = UiKit.actionBtn(this, labels[i],
                    act ? UiKit.color(this, R.color.primary) : Color.WHITE,
                    act ? Color.WHITE : UiKit.color(this, R.color.primary_dark));
            if (!act) chip.setBackground(UiKit.roundBg(Color.WHITE, UiKit.color(this, R.color.border), 1f, 99, this));
            else chip.setBackground(UiKit.roundBg(UiKit.color(this, R.color.primary), 0, 0, 99, this));
            chip.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 6), UiKit.dp(this, 14), UiKit.dp(this, 6));
            chip.setOnClickListener(v -> {
                orderStatusFilter = k;
                navigateTo(SCREEN_ORDERS);
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.setMarginEnd(UiKit.dp(this, 6));
            chips.addView(chip, clp);
        }
        hsv.addView(chips);
        root.addView(hsv);
        UiKit.space(root, this, 10);

        LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(listBox);

        Runnable render = () -> {
            listBox.removeAllViews();
            List<Order> items = db.getOrders(orderQuery, orderStatusFilter, "All", 0);
            if (items.isEmpty()) {
                listBox.addView(UiKit.emptyState(this, "📅", "کوئی آرڈر نہیں ملا", "+ نیا آرڈر شامل کرنے کے لیے اوپر بٹن دبائیں"));
                return;
            }
            for (Order o : items) {
                listBox.addView(buildOrderCard(o, () -> navigateTo(SCREEN_ORDERS)));
            }
        };

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                orderQuery = s.toString();
                render.run();
            }
        });
        render.run();
        return root;
    }

    private View buildOrderCard(Order o, Runnable onRefresh) {
        boolean showDel = Prefs.showDeleteButtons(this);
        String cur = Prefs.getCurrency(this);

        LinearLayout card = UiKit.card(this);
        LinearLayout top = UiKit.row(this);
        top.addView(UiKit.text(this, o.orderNo + "  •  " + o.customerName, 14.5f, UiKit.color(this, R.color.primary_dark), true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(UiKit.pill(this, Order.statusLabelUr(o.orderStatus), UiKit.statusTextColor(this, o.orderStatus), UiKit.statusBgColor(this, o.orderStatus)));
        card.addView(top);

        card.addView(UiKit.text(this, "کپڑا: " + o.garmentType + " (" + o.quantity + " جوڑے)   |   آرڈر: " + o.orderDate + "   |   ڈیلیوری: " + o.deliveryDate,
                12, UiKit.color(this, R.color.text_secondary), false));

        LinearLayout payRow = UiKit.row(this);
        payRow.setPadding(0, UiKit.dp(this, 4), 0, UiKit.dp(this, 6));
        payRow.addView(UiKit.text(this, "بل: " + FormatUtil.money(o.totalBill, cur) + "  |  ایڈوانس: " + FormatUtil.money(o.advancePayment, cur) + "  |  بقایا: " + FormatUtil.money(o.remainingAmount, cur),
                12, UiKit.color(this, R.color.text_primary), true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        payRow.addView(UiKit.pill(this, Order.payStatusLabelUr(o.paymentStatus),
                Order.PAY_PAID.equals(o.paymentStatus) ? UiKit.color(this, R.color.paid) : UiKit.color(this, R.color.unpaid),
                Order.PAY_PAID.equals(o.paymentStatus) ? UiKit.color(this, R.color.paid_bg) : UiKit.color(this, R.color.unpaid_bg)));
        card.addView(payRow);

        // Action row 1: Status, Payment, PDF
        LinearLayout r1 = UiKit.row(this);
        if (!Order.STATUS_DELIVERED.equals(o.orderStatus)) {
            String next = Order.nextStatus(o.orderStatus);
            Button bNext = UiKit.actionBtn(this, "← " + Order.statusLabelUr(next), UiKit.color(this, R.color.primary_light), UiKit.color(this, R.color.primary_dark));
            bNext.setOnClickListener(v -> {
                db.updateOrderStatus(o.id, next);
                Toast.makeText(this, "کیفیت اپڈیٹ: " + Order.statusLabelUr(next), Toast.LENGTH_SHORT).show();
                onRefresh.run();
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f);
            p.setMarginEnd(UiKit.dp(this, 5));
            r1.addView(bNext, p);
        }
        if (o.remainingAmount > 0) {
            Button bPay = UiKit.actionBtn(this, "💰 ادائیگی", UiKit.color(this, R.color.accent_light), UiKit.color(this, R.color.accent_dark));
            bPay.setOnClickListener(v -> FormsHelper.showAddPaymentDialog(this, o, onRefresh));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            p.setMarginEnd(UiKit.dp(this, 5));
            r1.addView(bPay, p);
        }
        Button bPdf = UiKit.outlineBtn(this, "📄 PDF", UiKit.color(this, R.color.primary), UiKit.color(this, R.color.primary));
        bPdf.setOnClickListener(v -> FormsHelper.shareOrderPdf(this, o));
        r1.addView(bPdf, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.85f));
        card.addView(r1);
        UiKit.space(card, this, 5);

        // Action row 2: WhatsApp, SMS, Edit, Delete
        LinearLayout r2 = UiKit.row(this);
        Button bWa = UiKit.actionBtn(this, "واٹس ایپ", UiKit.color(this, R.color.whatsapp), Color.WHITE);
        Button bSms = UiKit.actionBtn(this, "SMS", UiKit.color(this, R.color.sms), Color.WHITE);
        Button bEdit = UiKit.outlineBtn(this, "ترمیم", UiKit.color(this, R.color.text_secondary), UiKit.color(this, R.color.text_primary));
        Measurement mm = o.measurementId > 0 ? db.getMeasurementById(o.measurementId) : null;
        String invText = FormsHelper.buildInvoiceText(this, o, mm);
        bWa.setOnClickListener(v -> ShareUtil.shareWhatsApp(this, o.customerPhone, invText));
        bSms.setOnClickListener(v -> ShareUtil.shareSms(this, o.customerPhone, invText));
        bEdit.setOnClickListener(v -> FormsHelper.showOrderDialog(this, o, null, onRefresh));

        LinearLayout.LayoutParams w1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        w1.setMarginEnd(UiKit.dp(this, 5));
        r2.addView(bWa, w1);
        LinearLayout.LayoutParams w2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.8f);
        w2.setMarginEnd(UiKit.dp(this, 5));
        r2.addView(bSms, w2);
        LinearLayout.LayoutParams w3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.8f);
        if (showDel) w3.setMarginEnd(UiKit.dp(this, 5));
        r2.addView(bEdit, w3);

        if (showDel) {
            Button bDel = UiKit.actionBtn(this, "🗑 حذف", UiKit.color(this, R.color.danger_bg), UiKit.color(this, R.color.danger));
            bDel.setOnClickListener(v -> UiKit.confirmDelete(this, o.orderNo + " (" + o.customerName + ")", () -> {
                db.deleteOrder(o.id);
                Toast.makeText(this, "آرڈر حذف کر دیا گیا", Toast.LENGTH_SHORT).show();
                onRefresh.run();
            }));
            r2.addView(bDel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f));
        }
        card.addView(r2);
        return card;
    }

    // ==================== 5. PAYMENTS ====================
    private View buildPaymentsView() {
        boolean showDel = Prefs.showDeleteButtons(this);
        String cur = Prefs.getCurrency(this);
        DatabaseHelper.DashboardStats st = db.getDashboardStats();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 12), UiKit.dp(this, 14), UiKit.dp(this, 24));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        // Summary KPIs
        root.addView(kpiGridRow(
                statTile("🧾", "کل بل", FormatUtil.money(st.totalBilled, cur), R.color.primary_dark, R.color.primary_light, () -> {}),
                statTile("✅", "وصول شدہ", FormatUtil.money(st.totalIncome, cur), R.color.paid, R.color.paid_bg, () -> {})
        ));
        LinearLayout remCard = UiKit.card(this);
        remCard.setBackground(UiKit.roundBg(UiKit.color(this, R.color.unpaid_bg), UiKit.color(this, R.color.unpaid), 1f, 12, this));
        remCard.addView(UiKit.text(this, "کل بقایا رقم: " + FormatUtil.money(st.totalRemaining, cur), 15.5f, UiKit.color(this, R.color.unpaid), true));
        root.addView(remCard);

        // Filter chips
        LinearLayout chips = UiKit.row(this);
        String[] keys = {"All", Order.PAY_UNPAID, Order.PAY_PAID};
        String[] labels = {"سب آرڈرز", "بقایا (Unpaid)", "ادا شدہ (Paid)"};
        for (int i = 0; i < 3; i++) {
            final String k = keys[i];
            boolean act = k.equals(paymentFilter);
            Button ch = UiKit.actionBtn(this, labels[i],
                    act ? UiKit.color(this, R.color.primary) : Color.WHITE,
                    act ? Color.WHITE : UiKit.color(this, R.color.primary_dark));
            ch.setBackground(UiKit.roundBg(act ? UiKit.color(this, R.color.primary) : Color.WHITE,
                    act ? 0 : UiKit.color(this, R.color.border), act ? 0 : 1f, 99, this));
            ch.setOnClickListener(v -> {
                paymentFilter = k;
                navigateTo(SCREEN_PAYMENTS);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 2) lp.setMarginEnd(UiKit.dp(this, 6));
            chips.addView(ch, lp);
        }
        root.addView(chips);
        UiKit.space(root, this, 10);

        List<Order> orders = db.getOrders("", "All", paymentFilter, 0);
        for (Order o : orders) {
            LinearLayout c = UiKit.card(this);
            LinearLayout top = UiKit.row(this);
            top.addView(UiKit.text(this, o.customerName + " (" + o.orderNo + ")", 14, UiKit.color(this, R.color.text_primary), true),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            top.addView(UiKit.pill(this, Order.payStatusLabelUr(o.paymentStatus),
                    Order.PAY_PAID.equals(o.paymentStatus) ? UiKit.color(this, R.color.paid) : UiKit.color(this, R.color.unpaid),
                    Order.PAY_PAID.equals(o.paymentStatus) ? UiKit.color(this, R.color.paid_bg) : UiKit.color(this, R.color.unpaid_bg)));
            c.addView(top);
            c.addView(UiKit.text(this, "کل بل: " + FormatUtil.money(o.totalBill, cur) + "  |  وصول: " + FormatUtil.money(o.advancePayment, cur) + "  |  بقایا: " + FormatUtil.money(o.remainingAmount, cur),
                    12.5f, UiKit.color(this, R.color.text_secondary), false));
            if (o.remainingAmount > 0) {
                UiKit.space(c, this, 6);
                Button addPay = UiKit.actionBtn(this, "💰 ادائیگی وصول کریں", UiKit.color(this, R.color.primary), Color.WHITE);
                addPay.setOnClickListener(v -> FormsHelper.showAddPaymentDialog(this, o, () -> navigateTo(SCREEN_PAYMENTS)));
                c.addView(addPay, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            root.addView(c);
        }

        // Payment history log
        UiKit.space(root, this, 10);
        root.addView(UiKit.text(this, "ادائیگیوں کی مکمل ہسٹری", 14.5f, UiKit.color(this, R.color.primary_dark), true));
        UiKit.space(root, this, 6);
        List<Payment> payments = db.getPayments(0);
        for (Payment p : payments) {
            LinearLayout pc = UiKit.card(this);
            LinearLayout pr = UiKit.row(this);
            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            info.addView(UiKit.text(this, p.customerName + " (" + p.orderNo + ") — " + FormatUtil.money(p.amount, cur), 13.5f, UiKit.color(this, R.color.paid), true));
            info.addView(UiKit.text(this, p.paymentDate + "  •  " + p.method + (p.notes != null && !p.notes.isEmpty() ? "  •  " + p.notes : ""), 11.5f, UiKit.color(this, R.color.text_secondary), false));
            pr.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (showDel) {
                Button del = UiKit.actionBtn(this, "🗑", UiKit.color(this, R.color.danger_bg), UiKit.color(this, R.color.danger));
                del.setOnClickListener(v -> UiKit.confirmDelete(this, FormatUtil.money(p.amount, cur) + " کی ادائیگی", () -> {
                    db.deletePayment(p.id);
                    Toast.makeText(this, "ادائیگی حذف ہو گئی", Toast.LENGTH_SHORT).show();
                    navigateTo(SCREEN_PAYMENTS);
                }));
                pr.addView(del);
            }
            pc.addView(pr);
            root.addView(pc);
        }
        return root;
    }

    private void saveCustomSizeChart(Uri uri) {
        try {
            File dir = new File(getFilesDir(), "sizechart");
            if (!dir.exists()) dir.mkdirs();
            File outFile = new File(dir, "custom_size_chart.jpg");
            InputStream in = getContentResolver().openInputStream(uri);
            FileOutputStream out = new FileOutputStream(outFile);
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
            in.close();
            out.flush();
            out.close();
            Prefs.setCustomSizeChartPath(this, outFile.getAbsolutePath());
            Toast.makeText(this, "✅ آپ کا سائز چارٹ محفوظ ہو گیا!", Toast.LENGTH_SHORT).show();
            navigateTo(SCREEN_SIZE_CHART);
        } catch (Exception e) {
            Toast.makeText(this, "تصویر محفوظ کرنے میں خرابی: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private String dash(String s) {
        return s == null || s.trim().isEmpty() ? "-" : s.trim();
    }
}
