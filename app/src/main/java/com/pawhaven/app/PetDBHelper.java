package com.pawhaven.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/** SQLite helper: creates the tables and provides CRUD for pets plus a simple login check. */
public class PetDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "pawhaven.db";
    private static final int DB_VERSION = 1;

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
                + "notes TEXT)");
        db.execSQL("CREATE TABLE users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "username TEXT UNIQUE,"
                + "password TEXT,"
                + "role TEXT)");

        // Demo accounts (plain text is fine for a lab project; hash passwords in a real app).
        insertUser(db, "admin", "admin123", Keys.ROLE_ADMIN);
        insertUser(db, "staff", "staff123", "staff");

        // Sample pets so the list is not empty on first launch.
        seedPet(db, "Golden Retriever", "Dogs", 3, "Male", 18000, true, "Dewormed, very friendly");
        seedPet(db, "Persian Cat", "Cats", 5, "Female", 12500, false, "Second vaccine due");
        seedPet(db, "Budgie Pair", "Birds", 4, "Male", 1200, true, "Healthy and active");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS pets");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    private void insertUser(SQLiteDatabase db, String user, String pass, String role) {
        ContentValues v = new ContentValues();
        v.put("username", user);
        v.put("password", pass);
        v.put("role", role);
        db.insert("users", null, v);
    }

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
        return p;
    }

    /** Returns the role ("admin" or "staff") for valid credentials, otherwise null. */
    public String checkLogin(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT role FROM users WHERE username=? AND password=?",
                new String[]{username, password})) {
            return c.moveToFirst() ? c.getString(0) : null;
        }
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
                args.toArray(new String[0]), null, null, "id DESC")) {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        }
        return list;
    }
}
