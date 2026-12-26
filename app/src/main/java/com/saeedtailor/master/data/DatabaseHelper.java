package com.saeedtailor.master.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.saeedtailor.master.model.Customer;
import com.saeedtailor.master.model.Measurement;
import com.saeedtailor.master.model.Order;
import com.saeedtailor.master.model.Payment;
import com.saeedtailor.master.util.FormatUtil;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "saeed_tailor_master.db";
    private static final int DB_VERSION = 1;

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context ctx) {
        if (instance == null) {
            instance = new DatabaseHelper(ctx.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(false);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE customers (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "phone TEXT, " +
                "address TEXT, " +
                "notes TEXT, " +
                "created_at TEXT)");

        db.execSQL("CREATE TABLE measurements (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "customer_id INTEGER DEFAULT 0, " +
                "name TEXT NOT NULL, " +
                "phone TEXT, " +
                "address TEXT, " +
                "garment_type TEXT, " +
                "length TEXT, " +
                "shoulder TEXT, " +
                "chest TEXT, " +
                "sleeve TEXT, " +
                "collar TEXT, " +
                "shalwar_length TEXT, " +
                "pancha TEXT, " +
                "other_notes TEXT, " +
                "created_at TEXT, " +
                "updated_at TEXT)");

        db.execSQL("CREATE TABLE orders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "customer_id INTEGER DEFAULT 0, " +
                "measurement_id INTEGER DEFAULT 0, " +
                "order_no TEXT, " +
                "garment_type TEXT, " +
                "quantity INTEGER DEFAULT 1, " +
                "rate REAL DEFAULT 0, " +
                "total_bill REAL DEFAULT 0, " +
                "advance_payment REAL DEFAULT 0, " +
                "remaining_amount REAL DEFAULT 0, " +
                "payment_status TEXT DEFAULT 'Unpaid', " +
                "order_status TEXT DEFAULT 'Pending', " +
                "order_date TEXT, " +
                "delivery_date TEXT, " +
                "notes TEXT, " +
                "created_at TEXT)");

        db.execSQL("CREATE TABLE payments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "order_id INTEGER DEFAULT 0, " +
                "customer_id INTEGER DEFAULT 0, " +
                "amount REAL DEFAULT 0, " +
                "payment_date TEXT, " +
                "method TEXT, " +
                "notes TEXT)");

        seedSampleData(db);
    }

    private void seedSampleData(SQLiteDatabase db) {
        String today = FormatUtil.today();
        String now = FormatUtil.nowStamp();

        long c1 = insertCustomerRaw(db, "محمد علی", "0300-1234567", "نیو آبادی رسول پور", "نارمل فٹنگ پسند ہے", now);
        long c2 = insertCustomerRaw(db, "احمد رضا", "0321-7654321", "مین بازار رسول پور", "بین کالر پسند ہے", now);
        long c3 = insertCustomerRaw(db, "بلال حسن", "0345-9876543", "محلہ اسلام آباد", "کلف والے کپڑے", now);

        long m1 = insertMeasurementRaw(db, c1, "محمد علی", "0300-1234567", "نیو آبادی رسول پور", "شلوار قمیض",
                "41", "19", "23", "24.5", "16", "40", "8", "سائیڈ پاکٹ دو، کف گول", now);
        long m2 = insertMeasurementRaw(db, c2, "احمد رضا", "0321-7654321", "مین بازار رسول پور", "کرتا پاجامہ",
                "42", "19.5", "23.5", "25", "16.5", "41", "8.5", "بین کالر، سادہ پٹی", now);
        long m3 = insertMeasurementRaw(db, c3, "بلال حسن", "0345-9876543", "محلہ اسلام آباد", "واسکٹ",
                "28", "18", "22.5", "", "16", "", "", "کالی پائپنگ، 6 بٹن", now);

        long o1 = insertOrderRaw(db, c1, m1, "STM-1001", "شلوار قمیض", 2, 1800, 3600, 2000, Order.STATUS_STITCHING, today, FormatUtil.addDays(3), "عید کا جوڑا", now);
        long o2 = insertOrderRaw(db, c2, m2, "STM-1002", "کرتا پاجامہ", 1, 2000, 2000, 2000, Order.STATUS_DELIVERED, today, today, "جلد ڈیلیوری", now);
        long o3 = insertOrderRaw(db, c3, m3, "STM-1003", "واسکٹ", 1, 2500, 2500, 1000, Order.STATUS_READY, today, FormatUtil.addDays(1), "شادی کی تقریب", now);

        insertPaymentRaw(db, o1, c1, 2000, today, "نقد", "ایڈوانس ادائیگی");
        insertPaymentRaw(db, o2, c2, 2000, today, "نقد", "مکمل ادائیگی");
        insertPaymentRaw(db, o3, c3, 1000, today, "ایزی پیسہ", "ایڈوانس ادائیگی");
    }

    private long insertCustomerRaw(SQLiteDatabase db, String name, String phone, String address, String notes, String createdAt) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("phone", phone);
        cv.put("address", address);
        cv.put("notes", notes);
        cv.put("created_at", createdAt);
        return db.insert("customers", null, cv);
    }

    private long insertMeasurementRaw(SQLiteDatabase db, long cid, String name, String phone, String addr, String type,
                                      String len, String sh, String ch, String sl, String col, String shLen, String pan, String other, String now) {
        ContentValues cv = new ContentValues();
        cv.put("customer_id", cid);
        cv.put("name", name);
        cv.put("phone", phone);
        cv.put("address", addr);
        cv.put("garment_type", type);
        cv.put("length", len);
        cv.put("shoulder", sh);
        cv.put("chest", ch);
        cv.put("sleeve", sl);
        cv.put("collar", col);
        cv.put("shalwar_length", shLen);
        cv.put("pancha", pan);
        cv.put("other_notes", other);
        cv.put("created_at", now);
        cv.put("updated_at", now);
        return db.insert("measurements", null, cv);
    }

    private long insertOrderRaw(SQLiteDatabase db, long cid, long mid, String no, String type, int qty, double rate,
                                double total, double adv, String status, String oDate, String dDate, String notes, String now) {
        double rem = Math.max(0, total - adv);
        String pStatus = rem <= 0.01 && total > 0 ? Order.PAY_PAID : Order.PAY_UNPAID;
        ContentValues cv = new ContentValues();
        cv.put("customer_id", cid);
        cv.put("measurement_id", mid);
        cv.put("order_no", no);
        cv.put("garment_type", type);
        cv.put("quantity", qty);
        cv.put("rate", rate);
        cv.put("total_bill", total);
        cv.put("advance_payment", adv);
        cv.put("remaining_amount", rem);
        cv.put("payment_status", pStatus);
        cv.put("order_status", status);
        cv.put("order_date", oDate);
        cv.put("delivery_date", dDate);
        cv.put("notes", notes);
        cv.put("created_at", now);
        return db.insert("orders", null, cv);
    }

    private long insertPaymentRaw(SQLiteDatabase db, long oid, long cid, double amt, String date, String method, String notes) {
        ContentValues cv = new ContentValues();
        cv.put("order_id", oid);
        cv.put("customer_id", cid);
        cv.put("amount", amt);
        cv.put("payment_date", date);
        cv.put("method", method);
        cv.put("notes", notes);
        return db.insert("payments", null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS payments");
        db.execSQL("DROP TABLE IF EXISTS orders");
        db.execSQL("DROP TABLE IF EXISTS measurements");
        db.execSQL("DROP TABLE IF EXISTS customers");
        onCreate(db);
    }

    // ==================== DASHBOARD STATS ====================
    public static class DashboardStats {
        public int totalCustomers;
        public int pendingOrders;
        public int stitchingOrders;
        public int readyOrders;
        public int completedOrders; // Delivered
        public double totalIncome;  // Total collected (advance payments / payments table)
        public double totalBilled;
        public double totalRemaining;
        public int dueToday;
    }

    public DashboardStats getDashboardStats() {
        DashboardStats s = new DashboardStats();
        SQLiteDatabase db = getReadableDatabase();
        s.totalCustomers = scalarInt(db, "SELECT COUNT(*) FROM customers", null);
        s.pendingOrders = scalarInt(db, "SELECT COUNT(*) FROM orders WHERE order_status = 'Pending'", null);
        s.stitchingOrders = scalarInt(db, "SELECT COUNT(*) FROM orders WHERE order_status = 'Stitching'", null);
        s.readyOrders = scalarInt(db, "SELECT COUNT(*) FROM orders WHERE order_status = 'Ready'", null);
        s.completedOrders = scalarInt(db, "SELECT COUNT(*) FROM orders WHERE order_status = 'Delivered'", null);
        s.totalBilled = scalarDouble(db, "SELECT COALESCE(SUM(total_bill),0) FROM orders", null);
        s.totalIncome = scalarDouble(db, "SELECT COALESCE(SUM(advance_payment),0) FROM orders", null);
        s.totalRemaining = scalarDouble(db, "SELECT COALESCE(SUM(remaining_amount),0) FROM orders", null);
        s.dueToday = scalarInt(db, "SELECT COUNT(*) FROM orders WHERE delivery_date = ? AND order_status != 'Delivered'",
                new String[]{FormatUtil.today()});
        return s;
    }

    private int scalarInt(SQLiteDatabase db, String sql, String[] args) {
        Cursor c = db.rawQuery(sql, args);
        int v = 0;
        if (c.moveToFirst()) v = c.getInt(0);
        c.close();
        return v;
    }

    private double scalarDouble(SQLiteDatabase db, String sql, String[] args) {
        Cursor c = db.rawQuery(sql, args);
        double v = 0;
        if (c.moveToFirst()) v = c.getDouble(0);
        c.close();
        return v;
    }

    // ==================== CUSTOMERS ====================
    public long saveCustomer(Customer c) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", FormatUtil.safe(c.name));
        cv.put("phone", FormatUtil.safe(c.phone));
        cv.put("address", FormatUtil.safe(c.address));
        cv.put("notes", FormatUtil.safe(c.notes));
        if (c.id <= 0) {
            cv.put("created_at", FormatUtil.nowStamp());
            return db.insert("customers", null, cv);
        } else {
            db.update("customers", cv, "id = ?", new String[]{String.valueOf(c.id)});
            // Keep measurement name/phone synced if desired
            return c.id;
        }
    }

    public void deleteCustomer(long customerId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("payments", "customer_id = ?", new String[]{String.valueOf(customerId)});
        db.delete("orders", "customer_id = ?", new String[]{String.valueOf(customerId)});
        db.delete("measurements", "customer_id = ?", new String[]{String.valueOf(customerId)});
        db.delete("customers", "id = ?", new String[]{String.valueOf(customerId)});
    }

    public Customer getCustomerById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT c.*, " +
                "(SELECT COUNT(*) FROM orders o WHERE o.customer_id = c.id) AS o_cnt, " +
                "(SELECT COALESCE(SUM(o.remaining_amount),0) FROM orders o WHERE o.customer_id = c.id) AS o_bal, " +
                "(SELECT COUNT(*) FROM measurements m WHERE m.customer_id = c.id) AS m_cnt " +
                "FROM customers c WHERE c.id = ?", new String[]{String.valueOf(id)});
        Customer out = null;
        if (c.moveToFirst()) out = readCustomer(c);
        c.close();
        return out;
    }

    public List<Customer> getCustomers(String query) {
        List<Customer> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT c.*, " +
                "(SELECT COUNT(*) FROM orders o WHERE o.customer_id = c.id) AS o_cnt, " +
                "(SELECT COALESCE(SUM(o.remaining_amount),0) FROM orders o WHERE o.customer_id = c.id) AS o_bal, " +
                "(SELECT COUNT(*) FROM measurements m WHERE m.customer_id = c.id) AS m_cnt " +
                "FROM customers c ";
        String[] args = null;
        if (query != null && !query.trim().isEmpty()) {
            String q = "%" + query.trim() + "%";
            sql += "WHERE c.name LIKE ? OR c.phone LIKE ? OR c.address LIKE ? ";
            args = new String[]{q, q, q};
        }
        sql += "ORDER BY c.id DESC";
        Cursor c = db.rawQuery(sql, args);
        while (c.moveToNext()) list.add(readCustomer(c));
        c.close();
        return list;
    }

    private Customer readCustomer(Cursor c) {
        Customer x = new Customer();
        x.id = c.getLong(c.getColumnIndexOrThrow("id"));
        x.name = c.getString(c.getColumnIndexOrThrow("name"));
        x.phone = c.getString(c.getColumnIndexOrThrow("phone"));
        x.address = c.getString(c.getColumnIndexOrThrow("address"));
        x.notes = c.getString(c.getColumnIndexOrThrow("notes"));
        x.createdAt = c.getString(c.getColumnIndexOrThrow("created_at"));
        x.orderCount = c.getInt(c.getColumnIndexOrThrow("o_cnt"));
        x.totalBalance = c.getDouble(c.getColumnIndexOrThrow("o_bal"));
        x.measurementCount = c.getInt(c.getColumnIndexOrThrow("m_cnt"));
        return x;
    }

    // ==================== MEASUREMENTS ====================
    public long saveMeasurement(Measurement m) {
        SQLiteDatabase db = getWritableDatabase();
        String now = FormatUtil.nowStamp();
        // Auto-create customer if none linked
        if (m.customerId <= 0 && FormatUtil.safe(m.name).length() > 0) {
            Customer existing = findCustomerByNameOrPhone(db, m.name, m.phone);
            if (existing != null) {
                m.customerId = existing.id;
            } else {
                m.customerId = insertCustomerRaw(db, FormatUtil.safe(m.name), FormatUtil.safe(m.phone), FormatUtil.safe(m.address), "", now);
            }
        }
        ContentValues cv = new ContentValues();
        cv.put("customer_id", m.customerId);
        cv.put("name", FormatUtil.safe(m.name));
        cv.put("phone", FormatUtil.safe(m.phone));
        cv.put("address", FormatUtil.safe(m.address));
        cv.put("garment_type", FormatUtil.safe(m.garmentType));
        cv.put("length", FormatUtil.safe(m.length));
        cv.put("shoulder", FormatUtil.safe(m.shoulder));
        cv.put("chest", FormatUtil.safe(m.chest));
        cv.put("sleeve", FormatUtil.safe(m.sleeve));
        cv.put("collar", FormatUtil.safe(m.collar));
        cv.put("shalwar_length", FormatUtil.safe(m.shalwarLength));
        cv.put("pancha", FormatUtil.safe(m.pancha));
        cv.put("other_notes", FormatUtil.safe(m.otherNotes));
        cv.put("updated_at", now);
        if (m.id <= 0) {
            cv.put("created_at", now);
            return db.insert("measurements", null, cv);
        } else {
            db.update("measurements", cv, "id = ?", new String[]{String.valueOf(m.id)});
            return m.id;
        }
    }

    private Customer findCustomerByNameOrPhone(SQLiteDatabase db, String name, String phone) {
        String p = FormatUtil.safe(phone);
        if (!p.isEmpty()) {
            Cursor c = db.rawQuery("SELECT id, name, phone, address, notes, created_at FROM customers WHERE phone = ? LIMIT 1", new String[]{p});
            if (c.moveToFirst()) {
                Customer x = new Customer();
                x.id = c.getLong(0);
                c.close();
                return x;
            }
            c.close();
        }
        String n = FormatUtil.safe(name);
        if (!n.isEmpty()) {
            Cursor c = db.rawQuery("SELECT id FROM customers WHERE name = ? LIMIT 1", new String[]{n});
            if (c.moveToFirst()) {
                Customer x = new Customer();
                x.id = c.getLong(0);
                c.close();
                return x;
            }
            c.close();
        }
        return null;
    }

    public void deleteMeasurement(long id) {
        getWritableDatabase().delete("measurements", "id = ?", new String[]{String.valueOf(id)});
    }

    public Measurement getMeasurementById(long id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM measurements WHERE id = ?", new String[]{String.valueOf(id)});
        Measurement m = null;
        if (c.moveToFirst()) m = readMeasurement(c);
        c.close();
        return m;
    }

    public List<Measurement> getMeasurements(String query, long customerIdFilter) {
        List<Measurement> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM measurements WHERE 1=1 ");
        List<String> args = new ArrayList<>();
        if (customerIdFilter > 0) {
            sql.append("AND customer_id = ? ");
            args.add(String.valueOf(customerIdFilter));
        }
        if (query != null && !query.trim().isEmpty()) {
            String q = "%" + query.trim() + "%";
            sql.append("AND (name LIKE ? OR phone LIKE ? OR garment_type LIKE ? OR address LIKE ?) ");
            args.add(q);
            args.add(q);
            args.add(q);
            args.add(q);
        }
        sql.append("ORDER BY id DESC");
        Cursor c = getReadableDatabase().rawQuery(sql.toString(), args.toArray(new String[0]));
        while (c.moveToNext()) list.add(readMeasurement(c));
        c.close();
        return list;
    }

    private Measurement readMeasurement(Cursor c) {
        Measurement m = new Measurement();
        m.id = c.getLong(c.getColumnIndexOrThrow("id"));
        m.customerId = c.getLong(c.getColumnIndexOrThrow("customer_id"));
        m.name = c.getString(c.getColumnIndexOrThrow("name"));
        m.phone = c.getString(c.getColumnIndexOrThrow("phone"));
        m.address = c.getString(c.getColumnIndexOrThrow("address"));
        m.garmentType = c.getString(c.getColumnIndexOrThrow("garment_type"));
        m.length = c.getString(c.getColumnIndexOrThrow("length"));
        m.shoulder = c.getString(c.getColumnIndexOrThrow("shoulder"));
        m.chest = c.getString(c.getColumnIndexOrThrow("chest"));
        m.sleeve = c.getString(c.getColumnIndexOrThrow("sleeve"));
        m.collar = c.getString(c.getColumnIndexOrThrow("collar"));
        m.shalwarLength = c.getString(c.getColumnIndexOrThrow("shalwar_length"));
        m.pancha = c.getString(c.getColumnIndexOrThrow("pancha"));
        m.otherNotes = c.getString(c.getColumnIndexOrThrow("other_notes"));
        m.createdAt = c.getString(c.getColumnIndexOrThrow("created_at"));
        m.updatedAt = c.getString(c.getColumnIndexOrThrow("updated_at"));
        return m;
    }

    // ==================== ORDERS ====================
    public String generateNextOrderNo() {
        int next = scalarInt(getReadableDatabase(), "SELECT COALESCE(MAX(id),0) + 1001 FROM orders", null);
        return "STM-" + next;
    }

    public long saveOrder(Order o) {
        SQLiteDatabase db = getWritableDatabase();
        o.recalculate();
        ContentValues cv = new ContentValues();
        cv.put("customer_id", o.customerId);
        cv.put("measurement_id", o.measurementId);
        cv.put("order_no", o.orderNo != null && !o.orderNo.isEmpty() ? o.orderNo : generateNextOrderNo());
        cv.put("garment_type", FormatUtil.safe(o.garmentType));
        cv.put("quantity", o.quantity);
        cv.put("rate", o.rate);
        cv.put("total_bill", o.totalBill);
        cv.put("advance_payment", o.advancePayment);
        cv.put("remaining_amount", o.remainingAmount);
        cv.put("payment_status", o.paymentStatus);
        cv.put("order_status", o.orderStatus != null ? o.orderStatus : Order.STATUS_PENDING);
        cv.put("order_date", o.orderDate != null && !o.orderDate.isEmpty() ? o.orderDate : FormatUtil.today());
        cv.put("delivery_date", o.deliveryDate != null && !o.deliveryDate.isEmpty() ? o.deliveryDate : FormatUtil.addDays(4));
        cv.put("notes", FormatUtil.safe(o.notes));
        if (o.id <= 0) {
            cv.put("created_at", FormatUtil.nowStamp());
            long id = db.insert("orders", null, cv);
            if (o.advancePayment > 0) {
                insertPaymentRaw(db, id, o.customerId, o.advancePayment, o.orderDate != null ? o.orderDate : FormatUtil.today(), "نقد", "ابتدائی / ایڈوانس ادائیگی");
            }
            return id;
        } else {
            db.update("orders", cv, "id = ?", new String[]{String.valueOf(o.id)});
            return o.id;
        }
    }

    public void updateOrderStatus(long orderId, String newStatus) {
        ContentValues cv = new ContentValues();
        cv.put("order_status", newStatus);
        getWritableDatabase().update("orders", cv, "id = ?", new String[]{String.valueOf(orderId)});
    }

    public void deleteOrder(long orderId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("payments", "order_id = ?", new String[]{String.valueOf(orderId)});
        db.delete("orders", "id = ?", new String[]{String.valueOf(orderId)});
    }

    public Order getOrderById(long id) {
        List<Order> list = queryOrders("AND o.id = ? ", new String[]{String.valueOf(id)});
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Order> getOrders(String query, String statusFilter, String payFilter, long customerIdFilter) {
        StringBuilder where = new StringBuilder();
        List<String> args = new ArrayList<>();
        if (customerIdFilter > 0) {
            where.append("AND o.customer_id = ? ");
            args.add(String.valueOf(customerIdFilter));
        }
        if (statusFilter != null && !statusFilter.isEmpty() && !statusFilter.equals("All")) {
            where.append("AND o.order_status = ? ");
            args.add(statusFilter);
        }
        if (payFilter != null && !payFilter.isEmpty() && !payFilter.equals("All")) {
            where.append("AND o.payment_status = ? ");
            args.add(payFilter);
        }
        if (query != null && !query.trim().isEmpty()) {
            String q = "%" + query.trim() + "%";
            where.append("AND (c.name LIKE ? OR c.phone LIKE ? OR o.order_no LIKE ? OR o.garment_type LIKE ?) ");
            args.add(q);
            args.add(q);
            args.add(q);
            args.add(q);
        }
        return queryOrders(where.toString(), args.toArray(new String[0]));
    }

    public List<Order> getOrdersByDatePrefix(String dateOrMonthPrefix) {
        return queryOrders("AND o.order_date LIKE ? ", new String[]{dateOrMonthPrefix + "%"});
    }

    private List<Order> queryOrders(String whereClause, String[] args) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, COALESCE(c.name, 'نامعلوم کسٹمر') AS c_name, " +
                "COALESCE(c.phone, '') AS c_phone, COALESCE(c.address, '') AS c_addr " +
                "FROM orders o LEFT JOIN customers c ON o.customer_id = c.id " +
                "WHERE 1=1 " + whereClause + " ORDER BY o.id DESC";
        Cursor c = getReadableDatabase().rawQuery(sql, args);
        while (c.moveToNext()) {
            Order o = new Order();
            o.id = c.getLong(c.getColumnIndexOrThrow("id"));
            o.customerId = c.getLong(c.getColumnIndexOrThrow("customer_id"));
            o.measurementId = c.getLong(c.getColumnIndexOrThrow("measurement_id"));
            o.orderNo = c.getString(c.getColumnIndexOrThrow("order_no"));
            o.garmentType = c.getString(c.getColumnIndexOrThrow("garment_type"));
            o.quantity = c.getInt(c.getColumnIndexOrThrow("quantity"));
            o.rate = c.getDouble(c.getColumnIndexOrThrow("rate"));
            o.totalBill = c.getDouble(c.getColumnIndexOrThrow("total_bill"));
            o.advancePayment = c.getDouble(c.getColumnIndexOrThrow("advance_payment"));
            o.remainingAmount = c.getDouble(c.getColumnIndexOrThrow("remaining_amount"));
            o.paymentStatus = c.getString(c.getColumnIndexOrThrow("payment_status"));
            o.orderStatus = c.getString(c.getColumnIndexOrThrow("order_status"));
            o.orderDate = c.getString(c.getColumnIndexOrThrow("order_date"));
            o.deliveryDate = c.getString(c.getColumnIndexOrThrow("delivery_date"));
            o.notes = c.getString(c.getColumnIndexOrThrow("notes"));
            o.createdAt = c.getString(c.getColumnIndexOrThrow("created_at"));
            o.customerName = c.getString(c.getColumnIndexOrThrow("c_name"));
            o.customerPhone = c.getString(c.getColumnIndexOrThrow("c_phone"));
            o.customerAddress = c.getString(c.getColumnIndexOrThrow("c_addr"));
            list.add(o);
        }
        c.close();
        return list;
    }

    // ==================== PAYMENTS ====================
    public void addPayment(long orderId, double amount, String method, String notes, String date) {
        if (amount <= 0) return;
        SQLiteDatabase db = getWritableDatabase();
        Order o = getOrderById(orderId);
        if (o == null) return;
        insertPaymentRaw(db, orderId, o.customerId, amount, date != null ? date : FormatUtil.today(), method, notes);
        double newAdvance = o.advancePayment + amount;
        double newRemaining = Math.max(0, o.totalBill - newAdvance);
        String pStatus = newRemaining <= 0.01 && o.totalBill > 0 ? Order.PAY_PAID : Order.PAY_UNPAID;
        ContentValues cv = new ContentValues();
        cv.put("advance_payment", newAdvance);
        cv.put("remaining_amount", newRemaining);
        cv.put("payment_status", pStatus);
        db.update("orders", cv, "id = ?", new String[]{String.valueOf(orderId)});
    }

    public void deletePayment(long paymentId) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.rawQuery("SELECT order_id, amount FROM payments WHERE id = ?", new String[]{String.valueOf(paymentId)});
        if (c.moveToFirst()) {
            long orderId = c.getLong(0);
            double amt = c.getDouble(1);
            c.close();
            db.delete("payments", "id = ?", new String[]{String.valueOf(paymentId)});
            Order o = getOrderById(orderId);
            if (o != null) {
                double newAdv = Math.max(0, o.advancePayment - amt);
                double newRem = Math.max(0, o.totalBill - newAdv);
                String pStatus = newRem <= 0.01 && o.totalBill > 0 ? Order.PAY_PAID : Order.PAY_UNPAID;
                ContentValues cv = new ContentValues();
                cv.put("advance_payment", newAdv);
                cv.put("remaining_amount", newRem);
                cv.put("payment_status", pStatus);
                db.update("orders", cv, "id = ?", new String[]{String.valueOf(orderId)});
            }
        } else {
            c.close();
        }
    }

    public List<Payment> getPayments(long orderIdFilter) {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT p.*, COALESCE(c.name, 'کسٹمر') AS c_name, COALESCE(o.order_no, '') AS o_no " +
                "FROM payments p " +
                "LEFT JOIN customers c ON p.customer_id = c.id " +
                "LEFT JOIN orders o ON p.order_id = o.id ";
        String[] args = null;
        if (orderIdFilter > 0) {
            sql += "WHERE p.order_id = ? ";
            args = new String[]{String.valueOf(orderIdFilter)};
        }
        sql += "ORDER BY p.id DESC";
        Cursor c = getReadableDatabase().rawQuery(sql, args);
        while (c.moveToNext()) {
            Payment p = new Payment();
            p.id = c.getLong(c.getColumnIndexOrThrow("id"));
            p.orderId = c.getLong(c.getColumnIndexOrThrow("order_id"));
            p.customerId = c.getLong(c.getColumnIndexOrThrow("customer_id"));
            p.amount = c.getDouble(c.getColumnIndexOrThrow("amount"));
            p.paymentDate = c.getString(c.getColumnIndexOrThrow("payment_date"));
            p.method = c.getString(c.getColumnIndexOrThrow("method"));
            p.notes = c.getString(c.getColumnIndexOrThrow("notes"));
            p.customerName = c.getString(c.getColumnIndexOrThrow("c_name"));
            p.orderNo = c.getString(c.getColumnIndexOrThrow("o_no"));
            list.add(p);
        }
        c.close();
        return list;
    }

    public double getPaymentsSumByDatePrefix(String dateOrMonthPrefix) {
        return scalarDouble(getReadableDatabase(),
                "SELECT COALESCE(SUM(amount),0) FROM payments WHERE payment_date LIKE ?",
                new String[]{dateOrMonthPrefix + "%"});
    }

    // ==================== BACKUP / RESTORE / CLEAR ====================
    public void clearAllData() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("payments", null, null);
        db.delete("orders", null, null);
        db.delete("measurements", null, null);
        db.delete("customers", null, null);
    }

    public String exportBackupJson() throws Exception {
        JSONObject root = new JSONObject();
        root.put("app", "Saeed Tailor Master");
        root.put("exportedAt", FormatUtil.nowStamp());
        root.put("customers", tableToJson("customers"));
        root.put("measurements", tableToJson("measurements"));
        root.put("orders", tableToJson("orders"));
        root.put("payments", tableToJson("payments"));
        return root.toString(2);
    }

    private JSONArray tableToJson(String table) throws Exception {
        JSONArray arr = new JSONArray();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM " + table, null);
        String[] cols = c.getColumnNames();
        while (c.moveToNext()) {
            JSONObject obj = new JSONObject();
            for (int i = 0; i < cols.length; i++) {
                int type = c.getType(i);
                if (type == Cursor.FIELD_TYPE_INTEGER) obj.put(cols[i], c.getLong(i));
                else if (type == Cursor.FIELD_TYPE_FLOAT) obj.put(cols[i], c.getDouble(i));
                else if (type == Cursor.FIELD_TYPE_NULL) obj.put(cols[i], JSONObject.NULL);
                else obj.put(cols[i], c.getString(i));
            }
            arr.put(obj);
        }
        c.close();
        return arr;
    }
}
