package com.petsy.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Multi-page A4 sales report: one row per invoice plus totals on the last page. */
public final class SalesReportPdf {

    private SalesReportPdf() {}

    private static final class Builder {
        final PdfDocument doc = new PdfDocument();
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final String period;
        PdfDocument.Page page;
        Canvas c;
        int pageNo = 0;
        float y;

        Builder(String period) {
            this.period = period;
        }

        void newPage(boolean withTableHeader) {
            if (page != null) closePage();
            pageNo++;
            page = doc.startPage(new PdfDocument.PageInfo.Builder(595, 842, pageNo).create());
            c = page.getCanvas();
            y = 60;
            p.setTextAlign(Paint.Align.LEFT);
            p.setColor(0xFF076C88);
            p.setTextSize(22);
            p.setFakeBoldText(true);
            c.drawText("Petsy sales report", 40, y, p);
            p.setColor(0xFF1F2430);
            p.setTextSize(11);
            p.setFakeBoldText(false);
            c.drawText(period + "  ·  generated " + Fmt.date(System.currentTimeMillis()), 40, y + 18, p);
            y += 46;
            if (withTableHeader) tableHeader();
        }

        void tableHeader() {
            p.setColor(0xFF076C88);
            c.drawRect(40, y - 15, 555, y + 8, p);
            p.setColor(0xFFFFFFFF);
            p.setFakeBoldText(true);
            p.setTextSize(11);
            c.drawText("Invoice", 48, y, p);
            c.drawText("Date", 120, y, p);
            c.drawText("Customer", 220, y, p);
            c.drawText("Payment", 390, y, p);
            p.setTextAlign(Paint.Align.RIGHT);
            c.drawText("Total", 547, y, p);
            p.setTextAlign(Paint.Align.LEFT);
            p.setFakeBoldText(false);
            p.setColor(0xFF1F2430);
            y += 26;
        }

        void ensure(float need, boolean withTableHeader) {
            if (page == null || y + need > 790) newPage(withTableHeader);
        }

        void closePage() {
            p.setColor(0xFF4A5260);
            p.setTextSize(10);
            p.setTextAlign(Paint.Align.CENTER);
            c.drawText("Page " + pageNo, 297, 822, p);
            p.setTextAlign(Paint.Align.LEFT);
            doc.finishPage(page);
            page = null;
        }
    }

    public static File create(Context ctx, List<Sale> sales, String periodLabel) throws IOException {
        Builder b = new Builder(periodLabel);
        b.newPage(true);
        SimpleDateFormat day = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        double revenue = 0;

        for (Sale s : sales) {
            b.ensure(24, true);
            String name = s.customerName == null ? "Walk-in customer" : s.customerName;
            if (name.length() > 24) name = name.substring(0, 23) + "…";
            b.p.setTextSize(11);
            b.c.drawText(Fmt.invoiceNo(s.id), 48, b.y, b.p);
            b.c.drawText(day.format(new Date(s.createdAt)), 120, b.y, b.p);
            b.c.drawText(name, 220, b.y, b.p);
            b.c.drawText(s.payment == null ? "" : s.payment, 390, b.y, b.p);
            b.p.setTextAlign(Paint.Align.RIGHT);
            b.c.drawText(Fmt.rupees(s.total), 547, b.y, b.p);
            b.p.setTextAlign(Paint.Align.LEFT);
            b.y += 22;
            revenue += s.total;
        }

        b.ensure(70, false);
        b.y += 10;
        b.p.setColor(0xFFC7DCE3);
        b.c.drawLine(40, b.y, 555, b.y, b.p);
        b.p.setColor(0xFF1F2430);
        b.y += 24;
        b.p.setFakeBoldText(true);
        b.p.setTextSize(13);
        b.c.drawText("Invoices: " + sales.size(), 48, b.y, b.p);
        b.p.setTextAlign(Paint.Align.RIGHT);
        b.c.drawText("Revenue: " + Fmt.rupees(revenue), 547, b.y, b.p);
        b.p.setTextAlign(Paint.Align.LEFT);
        b.closePage();

        File dir = new File(ctx.getCacheDir(), "exports");
        if (!dir.exists() && !dir.mkdirs()) {
            b.doc.close();
            throw new IOException("Could not create exports folder");
        }
        File file = new File(dir, "petsy-sales-report.pdf");
        try (FileOutputStream out = new FileOutputStream(file)) {
            b.doc.writeTo(out);
        } finally {
            b.doc.close();
        }
        return file;
    }
}
