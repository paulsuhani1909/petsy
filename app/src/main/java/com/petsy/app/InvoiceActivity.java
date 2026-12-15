package com.petsy.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class InvoiceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoice);

        PetDBHelper db = new PetDBHelper(this);
        long saleId = getIntent().getLongExtra(Keys.SALE_ID, -1);
        Sale sale = db.getSale(saleId);
        if (sale == null) {
            finish();
            return;
        }
        List<SaleItem> items = db.getSaleItems(saleId);

        TextView back = findViewById(R.id.tvHeaderBack);
        back.setVisibility(View.VISIBLE);
        back.setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Invoice");
        ((TextView) findViewById(R.id.tvHeaderSub)).setText(Fmt.invoiceNo(sale.id));

        ((TextView) findViewById(R.id.tvInvDate)).setText(Fmt.date(sale.createdAt));
        ((TextView) findViewById(R.id.tvInvCustomer)).setText(
                sale.customerName == null || sale.customerName.isEmpty() ? "Walk-in customer" : sale.customerName);
        ((TextView) findViewById(R.id.tvInvPayment)).setText(sale.payment);

        LinearLayout list = findViewById(R.id.listInvItems);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (SaleItem item : items) {
            View row = inflater.inflate(R.layout.item_invoice_line, list, false);
            ((TextView) row.findViewById(R.id.tvLineName)).setText(item.petName);
            ((TextView) row.findViewById(R.id.tvLinePrice)).setText(Fmt.rupees(item.price));
            list.addView(row);
        }

        ((TextView) findViewById(R.id.tvInvSubtotal)).setText(Fmt.rupees(sale.subtotal));
        ((TextView) findViewById(R.id.tvInvDiscountLabel)).setText("Discount (" + trim(sale.discountPct) + "%)");
        ((TextView) findViewById(R.id.tvInvDiscount)).setText("-" + Fmt.rupees(sale.discountAmount()));
        ((TextView) findViewById(R.id.tvInvGstLabel)).setText("GST (" + trim(sale.gstPct) + "%)");
        ((TextView) findViewById(R.id.tvInvGst)).setText(Fmt.rupees(sale.gstAmount()));
        ((TextView) findViewById(R.id.tvInvTotal)).setText(Fmt.rupees(sale.total));

        findViewById(R.id.btnSharePdf).setOnClickListener(v -> PdfReceipt.share(this, sale, items));
    }

    private String trim(double v) {
        return v == Math.floor(v) ? String.valueOf((long) v) : String.valueOf(v);
    }
}
