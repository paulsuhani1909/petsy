package com.petsy.app;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Copies the SQLite database file out to a place the user picks, and back in again. */
public final class BackupHelper {

    private BackupHelper() {}

    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) {
            out.write(buf, 0, n);
        }
    }

    public static void backupTo(Context ctx, Uri destination) throws IOException {
        PetDBHelper helper = new PetDBHelper(ctx);
        try {
            SQLiteDatabase db = helper.getWritableDatabase();
            // Make sure recent changes are in the main database file before copying it.
            try (Cursor c = db.rawQuery("PRAGMA wal_checkpoint(FULL)", null)) {
                c.moveToFirst();
            }
            File file = ctx.getDatabasePath(PetDBHelper.DB_NAME);
            try (InputStream in = new FileInputStream(file);
                 OutputStream out = ctx.getContentResolver().openOutputStream(destination)) {
                if (out == null) throw new IOException("Could not open the chosen location");
                copy(in, out);
            }
        } finally {
            helper.close();
        }
    }

    /** Copies the picked file into the cache and checks it really is a Petsy backup. */
    public static File stage(Context ctx, Uri source) throws IOException {
        File staged = new File(ctx.getCacheDir(), "restore.db");
        try (InputStream in = ctx.getContentResolver().openInputStream(source);
             OutputStream out = new FileOutputStream(staged)) {
            if (in == null) throw new IOException("Could not open the chosen file");
            copy(in, out);
        }
        if (!isValid(staged)) {
            //noinspection ResultOfMethodCallIgnored
            staged.delete();
            throw new IOException("This file is not a Petsy backup");
        }
        return staged;
    }

    private static boolean isValid(File file) {
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getPath(), null, SQLiteDatabase.OPEN_READWRITE)) {
            int version = db.getVersion();
            if (version < 1 || version > PetDBHelper.DB_VERSION) return false;
            for (String table : new String[]{"pets", "users"}) {
                try (Cursor c = db.rawQuery(
                        "SELECT name FROM sqlite_master WHERE type='table' AND name=?", new String[]{table})) {
                    if (!c.moveToFirst()) return false;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Replaces the live database with the staged backup. The app must be restarted afterwards. */
    public static void applyRestore(Context ctx, File staged) throws IOException {
        File target = ctx.getDatabasePath(PetDBHelper.DB_NAME);
        ctx.deleteDatabase(PetDBHelper.DB_NAME); // also removes the -wal and -shm files
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Could not prepare the database folder");
        }
        try (InputStream in = new FileInputStream(staged);
             OutputStream out = new FileOutputStream(target)) {
            copy(in, out);
        }
        //noinspection ResultOfMethodCallIgnored
        staged.delete();
    }
}
