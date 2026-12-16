package com.petsy.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** SQLite helper: pets, users, customers, sales and sale items. */
public class PetDBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "petsy.db";
    public static final int DB_VERSION = 4;

    public PetDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE pets ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT NOT NULL,"
                + "category TEXT NOT NULL,"
                + "age_months INTEGER,"
                + "gender TEXT,"
                + "price REAL,"
                + "vaccinated INTEGER DEFAULT 0,"
                + "notes TEXT,"
                + "sold INTEGER DEFAULT 0,"
                + "reserved_for INTEGER DEFAULT 0)");
        db.execSQL("CREATE TABLE users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "username TEXT UNIQUE,"
                + "password TEXT,"
                + "role TEXT,"
                + "customer_id INTEGER DEFAULT 0)");
        createPhase2Tables(db);
        createPhase4Tables(db);

        insertUser(db, "admin", "admin123", Keys.ROLE_ADMIN, 0);
        insertUser(db, "staff", "staff123", "staff", 0);

        seedPet(db, "Golden Retriever", "Dogs", 3, "Male", 18000, true, "Dewormed, very friendly");
        seedPet(db, "Persian Cat", "Cats", 5, "Female", 12500, false, "Second vaccine due");
        seedPet(db, "Budgie Pair", "Birds", 4, "Male", 1200, true, "Healthy and active");

        ContentValues c = new ContentValues();
        c.put("name", "Rahul Sharma");
        c.put("phone", "9876543210");
        c.put("email", "rahul@example.com");
        c.put("address", "12 MG Road");
        long customerId = db.insert("customers", null, c);
        insertUser(db, "customer", "customer123", Keys.ROLE_CUSTOMER, customerId);
    }

    private void createPhase2Tables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE customers ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT NOT NULL,"
                + "phone TEXT,"
                + "email TEXT,"
                + "address TEXT)");
        db.execSQL("CREATE TABLE sales ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "customer_id INTEGER,"
                + "customer_name TEXT,"
                + "created_at INTEGER,"
                + "subtotal REAL,"
                + "discount_pct REAL,"
                + "gst_pct REAL,"
                + "total REAL,"
                + "payment TEXT)");
        db.execSQL("CREATE TABLE sale_items ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "sale_id INTEGER,"
                + "pet_name TEXT,"
                + "price REAL,"
                + "category TEXT)");
    }

    private void createPhase4Tables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE wishlist ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "customer_id INTEGER,"
                + "pet_id INTEGER,"
                + "UNIQUE(customer_id, pet_id))");
        db.execSQL("CREATE TABLE reservations ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "pet_id INTEGER,"
                + "pet_name TEXT,"
                + "customer_id INTEGER,"
                + "customer_name TEXT,"
                + "status TEXT,"
                + "created_at INTEGER)");
        db.execSQL("CREATE TABLE appointments ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "customer_id INTEGER,"
                + "customer_name TEXT,"
                + "type TEXT,"
                + "scheduled_at INTEGER,"
                + "notes TEXT,"
                + "status TEXT,"
                + "created_at INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Keep existing pets and users; just add what Phase 2 needs
            // (these tables already include the Phase 3 category column).
            db.execSQL("ALTER TABLE pets ADD COLUMN sold INTEGER DEFAULT 0");
            createPhase2Tables(db);
        } else if (oldVersion < 3) {
            db.execSQL("ALTER TABLE sale_items ADD COLUMN category TEXT");
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE users ADD COLUMN customer_id INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE pets ADD COLUMN reserved_for INTEGER DEFAULT 0");
            createPhase4Tables(db);
            // Demo customer login linked to the first customer, if there is one.
            db.execSQL("INSERT OR IGNORE INTO users (username, password, role, customer_id) "
                    + "SELECT 'customer', 'customer123', 'customer', id FROM customers ORDER BY id LIMIT 1");
        }
    }

    // ---------------------------------------------------------------- users

    private void insertUser(SQLiteDatabase db, String user, String pass, String role, long customerId) {
        ContentValues v = new ContentValues();
        v.put("customer_id", customerId);
        v.put("username", user);
        v.put("password", pass);
        v.put("role", role);
        db.insert("users", null, v);
    }

    /** Returns the role ("admin" or "staff") for valid credentials, otherwise null. */
    public String checkLogin(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT role FROM users WHERE username=? AND password=?",
                new String[]{username, password})) {
            return c.moveToFirst() ? c.getString(0) : null;
        }
    }

    // ----------------------------------------------------------------- pets

    private void seedPet(SQLiteDatabase db, String name, String cat, int age,
                         String gender, double price, boolean vacc, String notes) {
        Pet p = new Pet();
        p.name = name;
        p.category = cat;
        p.ageMonths = age;
        p.gender = gender;
        p.price = price;
        p.vaccinated = vacc;
        p.notes = notes;
        db.insert("pets", null, toValues(p));
    }

    private ContentValues toValues(Pet p) {
        ContentValues v = new ContentValues();
        v.put("name", p.name);
        v.put("category", p.category);
        v.put("age_months", p.ageMonths);
        v.put("gender", p.gender);
        v.put("price", p.price);
        v.put("vaccinated", p.vaccinated ? 1 : 0);
        v.put("notes", p.notes);
        v.put("sold", p.sold ? 1 : 0);
        v.put("reserved_for", p.reservedFor);
        return v;
    }

    private Pet fromCursor(Cursor c) {
        Pet p = new Pet();
        p.id = c.getLong(c.getColumnIndexOrThrow("id"));
        p.name = c.getString(c.getColumnIndexOrThrow("name"));
        p.category = c.getString(c.getColumnIndexOrThrow("category"));
        p.ageMonths = c.getInt(c.getColumnIndexOrThrow("age_months"));
        p.gender = c.getString(c.getColumnIndexOrThrow("gender"));
        p.price = c.getDouble(c.getColumnIndexOrThrow("price"));
        p.vaccinated = c.getInt(c.getColumnIndexOrThrow("vaccinated")) == 1;
        p.notes = c.getString(c.getColumnIndexOrThrow("notes"));
        p.sold = c.getInt(c.getColumnIndexOrThrow("sold")) == 1;
        p.reservedFor = c.getLong(c.getColumnIndexOrThrow("reserved_for"));
        return p;
    }

    public long insertPet(Pet p) {
        return getWritableDatabase().insert("pets", null, toValues(p));
    }

    public int updatePet(Pet p) {
        return getWritableDatabase().update("pets", toValues(p), "id=?",
                new String[]{String.valueOf(p.id)});
    }

    public int deletePet(long id) {
        return getWritableDatabase().delete("pets", "id=?", new String[]{String.valueOf(id)});
    }

    public Pet getPet(long id) {
        try (Cursor c = getReadableDatabase().query("pets", null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    /** Lists pets, optionally filtered by a name search and a category ("All" means no filter). */
    public List<Pet> getPets(String query, String category) {
        List<Pet> list = new ArrayList<>();
        StringBuilder where = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();
        if (query != null && !query.trim().isEmpty()) {
            where.append(" AND name LIKE ?");
            args.add("%" + query.trim() + "%");
        }
        if (category != null && !category.equals("All")) {
            where.append(" AND category=?");
            args.add(category);
        }
        try (Cursor c = getReadableDatabase().query("pets", null, where.toString(),
                args.toArray(new String[0]), null, null, "sold ASC, id DESC")) {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        }
        return list;
    }

    /** Pets that have not been sold yet. */
    public List<Pet> getAvailablePets() {
        List<Pet> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("pets", null, "sold=0", null,
                null, null, "name ASC")) {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        }
        return list;
    }

    /** Category name to number of unsold pets, for every category that has at least one pet. */
    public Map<String, Integer> getCategoryStock() {
        Map<String, Integer> map = new LinkedHashMap<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT category, SUM(CASE WHEN sold=0 THEN 1 ELSE 0 END) "
                        + "FROM pets GROUP BY category ORDER BY category", null)) {
            while (c.moveToNext()) {
                map.put(c.getString(0), c.getInt(1));
            }
        }
        return map;
    }

    /** Unsold pets that are not vaccinated yet. */
    public int unvaccinatedAvailable() {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM pets WHERE sold=0 AND vaccinated=0", null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    // ------------------------------------------------------------ customers

    private ContentValues toValues(Customer c) {
        ContentValues v = new ContentValues();
        v.put("name", c.name);
        v.put("phone", c.phone);
        v.put("email", c.email);
        v.put("address", c.address);
        return v;
    }

    private Customer customerFromCursor(Cursor c) {
        Customer x = new Customer();
        x.id = c.getLong(c.getColumnIndexOrThrow("id"));
        x.name = c.getString(c.getColumnIndexOrThrow("name"));
        x.phone = c.getString(c.getColumnIndexOrThrow("phone"));
        x.email = c.getString(c.getColumnIndexOrThrow("email"));
        x.address = c.getString(c.getColumnIndexOrThrow("address"));
        return x;
    }

    public long insertCustomer(Customer c) {
        return getWritableDatabase().insert("customers", null, toValues(c));
    }

    public int updateCustomer(Customer c) {
        return getWritableDatabase().update("customers", toValues(c), "id=?",
                new String[]{String.valueOf(c.id)});
    }

    public int deleteCustomer(long id) {
        return getWritableDatabase().delete("customers", "id=?", new String[]{String.valueOf(id)});
    }

    public Customer getCustomer(long id) {
        try (Cursor c = getReadableDatabase().query("customers", null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? customerFromCursor(c) : null;
        }
    }

    public List<Customer> getCustomers() {
        List<Customer> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("customers", null, null, null,
                null, null, "name COLLATE NOCASE ASC")) {
            while (c.moveToNext()) {
                list.add(customerFromCursor(c));
            }
        }
        return list;
    }

    public double customerTotalSpent(long customerId) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(total),0) FROM sales WHERE customer_id=?",
                new String[]{String.valueOf(customerId)})) {
            return c.moveToFirst() ? c.getDouble(0) : 0;
        }
    }

    // ---------------------------------------------------------------- sales

    /** Saves the sale and its items, and marks the pets as sold, all in one transaction. */
    public long createSale(Sale s, List<Pet> pets) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues v = new ContentValues();
            v.put("customer_id", s.customerId);
            v.put("customer_name", s.customerName);
            v.put("created_at", s.createdAt);
            v.put("subtotal", s.subtotal);
            v.put("discount_pct", s.discountPct);
            v.put("gst_pct", s.gstPct);
            v.put("total", s.total);
            v.put("payment", s.payment);
            long saleId = db.insert("sales", null, v);

            for (Pet p : pets) {
                ContentValues item = new ContentValues();
                item.put("sale_id", saleId);
                item.put("pet_name", p.name);
                item.put("price", p.price);
                item.put("category", p.category);
                db.insert("sale_items", null, item);

                ContentValues sold = new ContentValues();
                sold.put("sold", 1);
                sold.put("reserved_for", 0);
                db.update("pets", sold, "id=?", new String[]{String.valueOf(p.id)});
                db.execSQL("UPDATE reservations SET status='Completed' WHERE pet_id=? AND status IN ('Pending','Approved')",
                        new Object[]{p.id});
            }
            db.setTransactionSuccessful();
            return saleId;
        } finally {
            db.endTransaction();
        }
    }

    private Sale saleFromCursor(Cursor c) {
        Sale s = new Sale();
        s.id = c.getLong(c.getColumnIndexOrThrow("id"));
        s.customerId = c.getLong(c.getColumnIndexOrThrow("customer_id"));
        s.customerName = c.getString(c.getColumnIndexOrThrow("customer_name"));
        s.createdAt = c.getLong(c.getColumnIndexOrThrow("created_at"));
        s.subtotal = c.getDouble(c.getColumnIndexOrThrow("subtotal"));
        s.discountPct = c.getDouble(c.getColumnIndexOrThrow("discount_pct"));
        s.gstPct = c.getDouble(c.getColumnIndexOrThrow("gst_pct"));
        s.total = c.getDouble(c.getColumnIndexOrThrow("total"));
        s.payment = c.getString(c.getColumnIndexOrThrow("payment"));
        return s;
    }

    /** All sales, newest first. Pass a customer id to see only that customer's purchases. */
    public List<Sale> getSales(long customerId) {
        List<Sale> list = new ArrayList<>();
        String where = customerId > 0 ? "customer_id=?" : null;
        String[] args = customerId > 0 ? new String[]{String.valueOf(customerId)} : null;
        try (Cursor c = getReadableDatabase().query("sales", null, where, args,
                null, null, "created_at DESC")) {
            while (c.moveToNext()) {
                list.add(saleFromCursor(c));
            }
        }
        return list;
    }

    public Sale getSale(long id) {
        try (Cursor c = getReadableDatabase().query("sales", null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? saleFromCursor(c) : null;
        }
    }

    public List<SaleItem> getSaleItems(long saleId) {
        List<SaleItem> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("sale_items", null, "sale_id=?",
                new String[]{String.valueOf(saleId)}, null, null, "id ASC")) {
            while (c.moveToNext()) {
                SaleItem i = new SaleItem();
                i.petName = c.getString(c.getColumnIndexOrThrow("pet_name"));
                i.price = c.getDouble(c.getColumnIndexOrThrow("price"));
                i.category = c.getString(c.getColumnIndexOrThrow("category"));
                list.add(i);
            }
        }
        return list;
    }

    public double todayTotal() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(total),0) FROM sales WHERE created_at>=?",
                new String[]{String.valueOf(cal.getTimeInMillis())})) {
            return c.moveToFirst() ? c.getDouble(0) : 0;
        }
    }

    /** Revenue and number of pets sold per category, best sellers first. */
    public List<CategorySales> getCategorySales() {
        List<CategorySales> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COALESCE(category,'Other'), COUNT(*), SUM(price) FROM sale_items "
                        + "GROUP BY COALESCE(category,'Other') ORDER BY SUM(price) DESC", null)) {
            while (c.moveToNext()) {
                CategorySales cs = new CategorySales();
                cs.name = c.getString(0);
                cs.count = c.getInt(1);
                cs.revenue = c.getDouble(2);
                list.add(cs);
            }
        }
        return list;
    }

    // ------------------------------------------------------------- accounts

    /** Returns the user for valid credentials, otherwise null. */
    public User login(String username, String password) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT role, customer_id FROM users WHERE username=? AND password=?",
                new String[]{username, password})) {
            if (!c.moveToFirst()) return null;
            User u = new User();
            u.username = username;
            u.role = c.getString(0);
            u.customerId = c.getLong(1);
            return u;
        }
    }

    public boolean usernameExists(String username) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM users WHERE username=?", new String[]{username})) {
            return c.moveToFirst();
        }
    }

    /** Creates the customer record and its login together. Returns false if the username is taken. */
    public boolean registerCustomer(Customer customer, String username, String password) {
        if (usernameExists(username)) return false;
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            long customerId = db.insert("customers", null, toValues(customer));
            insertUser(db, username, password, Keys.ROLE_CUSTOMER, customerId);
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    // ----------------------------------------------------- customer browsing

    /** Pets a customer can see: unsold, and not reserved for somebody else. */
    public List<Pet> getBrowsePets(String query, String category, long customerId) {
        List<Pet> list = new ArrayList<>();
        StringBuilder where = new StringBuilder("sold=0 AND (reserved_for=0 OR reserved_for=?)");
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(customerId));
        if (query != null && !query.trim().isEmpty()) {
            where.append(" AND name LIKE ?");
            args.add("%" + query.trim() + "%");
        }
        if (category != null && !category.equals("All")) {
            where.append(" AND category=?");
            args.add(category);
        }
        try (Cursor c = getReadableDatabase().query("pets", null, where.toString(),
                args.toArray(new String[0]), null, null, "id DESC")) {
            while (c.moveToNext()) list.add(fromCursor(c));
        }
        return list;
    }

    public boolean isWished(long customerId, long petId) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM wishlist WHERE customer_id=? AND pet_id=?",
                new String[]{String.valueOf(customerId), String.valueOf(petId)})) {
            return c.moveToFirst();
        }
    }

    public void setWished(long customerId, long petId, boolean wished) {
        SQLiteDatabase db = getWritableDatabase();
        if (wished) {
            ContentValues v = new ContentValues();
            v.put("customer_id", customerId);
            v.put("pet_id", petId);
            db.insertWithOnConflict("wishlist", null, v, SQLiteDatabase.CONFLICT_IGNORE);
        } else {
            db.delete("wishlist", "customer_id=? AND pet_id=?",
                    new String[]{String.valueOf(customerId), String.valueOf(petId)});
        }
    }

    public List<Pet> getWishlist(long customerId) {
        List<Pet> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT p.* FROM pets p JOIN wishlist w ON w.pet_id = p.id "
                        + "WHERE w.customer_id=? ORDER BY w.id DESC",
                new String[]{String.valueOf(customerId)})) {
            while (c.moveToNext()) list.add(fromCursor(c));
        }
        return list;
    }

    // --------------------------------------------------------- reservations

    /** Returns the new id, or -1 if the pet already has a pending or approved reservation. */
    public long addReservation(Pet pet, Customer customer) {
        SQLiteDatabase db = getWritableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM reservations WHERE pet_id=? AND status IN ('Pending','Approved')",
                new String[]{String.valueOf(pet.id)})) {
            if (c.moveToFirst() && c.getInt(0) > 0) return -1;
        }
        ContentValues v = new ContentValues();
        v.put("pet_id", pet.id);
        v.put("pet_name", pet.name);
        v.put("customer_id", customer.id);
        v.put("customer_name", customer.name);
        v.put("status", "Pending");
        v.put("created_at", System.currentTimeMillis());
        return db.insert("reservations", null, v);
    }

    private Reservation reservationFromCursor(Cursor c) {
        Reservation r = new Reservation();
        r.id = c.getLong(c.getColumnIndexOrThrow("id"));
        r.petId = c.getLong(c.getColumnIndexOrThrow("pet_id"));
        r.petName = c.getString(c.getColumnIndexOrThrow("pet_name"));
        r.customerId = c.getLong(c.getColumnIndexOrThrow("customer_id"));
        r.customerName = c.getString(c.getColumnIndexOrThrow("customer_name"));
        r.status = c.getString(c.getColumnIndexOrThrow("status"));
        r.createdAt = c.getLong(c.getColumnIndexOrThrow("created_at"));
        return r;
    }

    /** Pass 0 to get every customer's reservations. */
    public List<Reservation> getReservations(long customerId) {
        List<Reservation> list = new ArrayList<>();
        String where = customerId > 0 ? "customer_id=?" : null;
        String[] args = customerId > 0 ? new String[]{String.valueOf(customerId)} : null;
        try (Cursor c = getReadableDatabase().query("reservations", null, where, args,
                null, null, "created_at DESC")) {
            while (c.moveToNext()) list.add(reservationFromCursor(c));
        }
        return list;
    }

    public Reservation getReservation(long id) {
        try (Cursor c = getReadableDatabase().query("reservations", null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? reservationFromCursor(c) : null;
        }
    }

    /** Approving holds the pet for that customer; rejecting or cancelling releases it. */
    public void setReservationStatus(long id, String status) {
        Reservation r = getReservation(id);
        if (r == null) return;
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("status", status);
        db.update("reservations", v, "id=?", new String[]{String.valueOf(id)});

        ContentValues pet = new ContentValues();
        if ("Approved".equals(status)) {
            pet.put("reserved_for", r.customerId);
            db.update("pets", pet, "id=? AND sold=0", new String[]{String.valueOf(r.petId)});
        } else if ("Rejected".equals(status) || "Cancelled".equals(status)) {
            pet.put("reserved_for", 0);
            db.update("pets", pet, "id=? AND reserved_for=?",
                    new String[]{String.valueOf(r.petId), String.valueOf(r.customerId)});
        }
    }

    // --------------------------------------------------------- appointments

    public long addAppointment(Appointment a) {
        ContentValues v = new ContentValues();
        v.put("customer_id", a.customerId);
        v.put("customer_name", a.customerName);
        v.put("type", a.type);
        v.put("scheduled_at", a.scheduledAt);
        v.put("notes", a.notes);
        v.put("status", "Requested");
        v.put("created_at", System.currentTimeMillis());
        return getWritableDatabase().insert("appointments", null, v);
    }

    private Appointment appointmentFromCursor(Cursor c) {
        Appointment a = new Appointment();
        a.id = c.getLong(c.getColumnIndexOrThrow("id"));
        a.customerId = c.getLong(c.getColumnIndexOrThrow("customer_id"));
        a.customerName = c.getString(c.getColumnIndexOrThrow("customer_name"));
        a.type = c.getString(c.getColumnIndexOrThrow("type"));
        a.scheduledAt = c.getLong(c.getColumnIndexOrThrow("scheduled_at"));
        a.notes = c.getString(c.getColumnIndexOrThrow("notes"));
        a.status = c.getString(c.getColumnIndexOrThrow("status"));
        return a;
    }

    /** Pass 0 to get every customer's appointments. */
    public List<Appointment> getAppointments(long customerId) {
        List<Appointment> list = new ArrayList<>();
        String where = customerId > 0 ? "customer_id=?" : null;
        String[] args = customerId > 0 ? new String[]{String.valueOf(customerId)} : null;
        try (Cursor c = getReadableDatabase().query("appointments", null, where, args,
                null, null, "scheduled_at DESC")) {
            while (c.moveToNext()) list.add(appointmentFromCursor(c));
        }
        return list;
    }

    public void setAppointmentStatus(long id, String status) {
        ContentValues v = new ContentValues();
        v.put("status", status);
        getWritableDatabase().update("appointments", v, "id=?", new String[]{String.valueOf(id)});
    }
}
