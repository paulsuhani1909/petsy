package com.petsy.app;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/** Writes sales and inventory as CSV files that open in Excel or Google Sheets. */
public final class CsvExport {

    private CsvExport() {}

    private static File exportFile(Context ctx, String name) throws IOException {
        File dir = new File(ctx.getCacheDir(), "exports");
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("Could not create exports folder");
        return new File(dir, name);
    }

    private static String cell(String v) {
        if (v == null) return "";
        if (v.contains(",") || v.contains("\"") || v.contains("\n")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }

    private static String row(String... cells) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(cell(cells[i]));
        }
        return sb.append('\n').toString();
    }

    private static String num(double v) {
        return String.format(Locale.US, "%.2f", v);
    }

    public static File salesCsv(Context ctx, PetDBHelper db, List<Sale> sales) throws IOException {
        File file = exportFile(ctx, "petsy-sales.csv");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            w.write(row("Invoice", "Date", "Customer", "Items", "Subtotal", "Discount %", "GST %", "Total", "Payment"));
            for (Sale s : sales) {
                StringBuilder items = new StringBuilder();
                for (SaleItem i : db.getSaleItems(s.id)) {
                    if (items.length() > 0) items.append("; ");
                    items.append(i.petName);
                }
                w.write(row(Fmt.invoiceNo(s.id), Fmt.date(s.createdAt),
                        s.customerName == null ? "Walk-in customer" : s.customerName,
                        items.toString(), num(s.subtotal), num(s.discountPct), num(s.gstPct),
                        num(s.total), s.payment));
            }
        }
        return file;
    }

    public static File productsCsv(Context ctx, List<Product> products) throws IOException {
        File file = exportFile(ctx, "petsy-accessories.csv");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            w.write(row("Name", "Category", "In stock", "Price", "Low-stock limit"));
            for (Product p : products) {
                w.write(row(p.name, p.category, String.valueOf(p.quantity), num(p.price), String.valueOf(p.lowLimit)));
            }
        }
        return file;
    }

    public static File inventoryCsv(Context ctx, List<Pet> pets) throws IOException {
        File file = exportFile(ctx, "petsy-inventory.csv");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            w.write(row("Name", "Category", "Age (months)", "Gender", "Price", "Vaccinated", "Status", "Notes"));
            for (Pet p : pets) {
                w.write(row(p.name, p.category, String.valueOf(p.ageMonths), p.gender, num(p.price),
                        p.vaccinated ? "Yes" : "No", p.sold ? "Sold" : "Available", p.notes));
            }
        }
        return file;
    }
}
