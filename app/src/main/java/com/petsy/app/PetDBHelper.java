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
    public static final int DB_VERSION = 3;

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
                + "sold INTEGER DEFAULT 0)");
        db.execSQL("CREATE TABLE users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "username TEXT UNIQUE,"
                + "password TEXT,"
                + "role TEXT)");
        createPhase2Tables(db);

        insertUser(db, "admin", "admin123", Keys.ROLE_ADMIN);
        insertUser(db, "staff", "staff123", "staff");

        seedPet(db, "Golden Retriever", "Dogs", 3, "Male", 18000, true, "Dewormed, very friendly");
        seedPet(db, "Persian Cat", "Cats", 5, "Female", 12500, false, "Second vaccine due");
        seedPet(db, "Budgie Pair", "Birds", 4, "Male", 1200, true, "Healthy and active");

        ContentValues c = new ContentValues();
        c.put("name", "Rahul Sharma");
        c.put("phone", "9876543210");
        c.put("email", "rahul@example.com");
        c.put("address", "12 MG Road");
        db.insert("customers", null, c);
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
    }

    // ---------------------------------------------------------------- users

    private void insertUser(SQLiteDatabase db, String user, String pass, String role) {
        ContentValues v = new ContentValues();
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
                db.update("pets", sold, "id=?", new String[]{String.valueOf(p.id)});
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
}
