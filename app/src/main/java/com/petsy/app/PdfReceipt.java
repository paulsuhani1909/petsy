package com.petsy.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

/** Draws a one-page A4 receipt with PdfDocument and shares it through the system share sheet. */
public final class PdfReceipt {

    private PdfReceipt() {}

    public static File create(Context ctx, Sale sale, List<SaleItem> items) throws IOException {
        PdfDocument doc = new PdfDocument();
        PdfDocument.Page page = doc.startPage(new PdfDocument.PageInfo.Builder(595, 842, 1).create());
        Canvas c = page.getCanvas();
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final float left = 40, right = 555;
        float y = 64;

        p.setColor(0xFF076C88);
        p.setTextSize(30);
        p.setFakeBoldText(true);
        c.drawText("Petsy", left, y, p);

        p.setColor(0xFF1F2430);
        p.setTextSize(12);
        p.setFakeBoldText(false);
        c.drawText("Pet Shop Invoice", left, y + 20, p);

        p.setTextAlign(Paint.Align.RIGHT);
        p.setFakeBoldText(true);
        p.setTextSize(16);
        c.drawText(Fmt.invoiceNo(sale.id), right, y, p);
        p.setFakeBoldText(false);
        p.setTextSize(12);
        c.drawText(Fmt.date(sale.createdAt), right, y + 20, p);
        p.setTextAlign(Paint.Align.LEFT);

        y += 64;
        String customer = sale.customerName == null || sale.customerName.isEmpty()
                ? "Walk-in customer" : sale.customerName;
        c.drawText("Billed to: " + customer, left, y, p);
        y += 20;
        c.drawText("Payment: " + sale.payment, left, y, p);

        y += 32;
        p.setColor(0xFF076C88);
        c.drawRect(left, y - 16, right, y + 8, p);
        p.setColor(0xFFFFFFFF);
        p.setFakeBoldText(true);
        c.drawText("Item", left + 8, y, p);
        p.setTextAlign(Paint.Align.RIGHT);
        c.drawText("Price", right - 8, y, p);
        p.setTextAlign(Paint.Align.LEFT);
        p.setFakeBoldText(false);
        p.setColor(0xFF1F2430);

        y += 30;
        for (SaleItem item : items) {
            c.drawText(item.petName, left + 8, y, p);
            p.setTextAlign(Paint.Align.RIGHT);
            c.drawText(Fmt.rupees(item.price), right - 8, y, p);
            p.setTextAlign(Paint.Align.LEFT);
            y += 24;
        }

        y += 8;
        p.setColor(0xFFC7DCE3);
        c.drawLine(left, y, right, y, p);
        p.setColor(0xFF1F2430);
        y += 26;
        y = totalLine(c, p, "Subtotal", Fmt.rupees(sale.subtotal), y, right, false);
        y = totalLine(c, p, "Discount (" + trim(sale.discountPct) + "%)",
                "-" + Fmt.rupees(sale.discountAmount()), y, right, false);
        y = totalLine(c, p, "GST (" + trim(sale.gstPct) + "%)",
                Fmt.rupees(sale.gstAmount()), y, right, false);
        p.setTextSize(15);
        totalLine(c, p, "Total", Fmt.rupees(sale.total), y + 4, right, true);

        p.setTextSize(12);
        p.setFakeBoldText(false);
        p.setTextAlign(Paint.Align.CENTER);
        c.drawText("Thank you for adopting from Petsy!", 297, 800, p);

        doc.finishPage(page);

        File dir = new File(ctx.getCacheDir(), "receipts");
        if (!dir.exists() && !dir.mkdirs()) {
            doc.close();
            throw new IOException("Could not create receipts folder");
        }
        File file = new File(dir, Fmt.invoiceNo(sale.id) + ".pdf");
        try (FileOutputStream out = new FileOutputStream(file)) {
            doc.writeTo(out);
        } finally {
            doc.close();
        }
        return file;
    }

    private static float totalLine(Canvas c, Paint p, String label, String value,
                                   float y, float right, boolean bold) {
        p.setFakeBoldText(bold);
        p.setTextAlign(Paint.Align.LEFT);
        c.drawText(label, 330, y, p);
        p.setTextAlign(Paint.Align.RIGHT);
        c.drawText(value, right - 8, y, p);
        p.setTextAlign(Paint.Align.LEFT);
        return y + 22;
    }

    private static String trim(double v) {
        return v == Math.floor(v) ? String.valueOf((long) v) : String.valueOf(v);
    }

    public static void share(Activity a, Sale sale, List<SaleItem> items) {
        try {
            File file = create(a, sale, items);
            Uri uri = FileProvider.getUriForFile(a, a.getPackageName() + ".fileprovider", file);
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("application/pdf");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.putExtra(Intent.EXTRA_SUBJECT, "Petsy invoice " + Fmt.invoiceNo(sale.id));
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            a.startActivity(Intent.createChooser(send, "Share receipt"));
        } catch (IOException e) {
            Toast.makeText(a, "Could not create the PDF", Toast.LENGTH_SHORT).show();
        }
    }
}
