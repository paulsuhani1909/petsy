package com.petsy.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class NewSaleActivity extends AppCompatActivity {

    private PetDBHelper db;
    private final List<Customer> customers = new ArrayList<>();
    private final List<Pet> available = new ArrayList<>();
    private final List<CheckBox> boxes = new ArrayList<>();
    private final List<Product> products = new ArrayList<>();
    private final List<Integer> quantities = new ArrayList<>();

    private Spinner spCustomer, spPayment;
    private TextInputEditText etDiscount, etGst;
    private TextView tvSubtotal, tvDiscount, tvGst, tvTotal;

    private final TextWatcher watcher = new TextWatcher() {
        @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
        @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }

        @Override
        public void afterTextChanged(Editable s) {
            recalculate();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_sale);

        db = new PetDBHelper(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("New sale");
        ((TextView) findViewById(R.id.tvHeaderSub)).setText("Pick a customer, pets and items");
        TextView back = findViewById(R.id.tvHeaderBack);
        back.setVisibility(View.VISIBLE);
        back.setOnClickListener(v -> finish());

        spCustomer = findViewById(R.id.spCustomer);
        spPayment = findViewById(R.id.spPayment);
        etDiscount = findViewById(R.id.etDiscount);
        etGst = findViewById(R.id.etGst);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvDiscount = findViewById(R.id.tvDiscountAmt);
        tvGst = findViewById(R.id.tvGstAmt);
        tvTotal = findViewById(R.id.tvGrandTotal);

        // Customer spinner: first entry is the walk-in customer.
        customers.addAll(db.getCustomers());
        List<String> names = new ArrayList<>();
        names.add("Walk-in customer");
        for (Customer c : customers) names.add(c.name);
        ArrayAdapter<String> customerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
        customerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCustomer.setAdapter(customerAdapter);

        ArrayAdapter<CharSequence> payAdapter = ArrayAdapter.createFromResource(
                this, R.array.payment_modes, android.R.layout.simple_spinner_item);
        payAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPayment.setAdapter(payAdapter);

        // One checkbox per unsold pet.
        LinearLayout list = findViewById(R.id.listPets);
        available.addAll(db.getAvailablePets());
        if (available.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No pets available to sell");
            empty.setTextColor(getResources().getColor(R.color.muted, getTheme()));
            list.addView(empty);
        }
        for (Pet p : available) {
            CheckBox cb = new CheckBox(this);
            cb.setText(p.name + "  ·  " + Fmt.rupees(p.price) + (p.reservedFor > 0 ? "  ·  reserved" : ""));
            cb.setTextColor(getResources().getColor(R.color.ink, getTheme()));
            cb.setTextSize(16);
            cb.setOnCheckedChangeListener((b, checked) -> recalculate());
            boxes.add(cb);
            list.addView(cb);
        }

        // Accessories and food, with a quantity stepper for each product that is in stock.
        LinearLayout productList = findViewById(R.id.listProducts);
        products.addAll(db.getSellableProducts());
        if (products.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No accessories in stock");
            empty.setTextColor(getResources().getColor(R.color.muted, getTheme()));
            productList.addView(empty);
        }
        for (int i = 0; i < products.size(); i++) {
            final int index = i;
            Product p = products.get(i);
            quantities.add(0);

            View row = getLayoutInflater().inflate(R.layout.item_cart_line, productList, false);
            ((TextView) row.findViewById(R.id.tvCartName)).setText(
                    p.name + "\n" + Fmt.rupees(p.price) + "  ·  " + p.quantity + " in stock");
            TextView tvQty = row.findViewById(R.id.tvQty);
            row.findViewById(R.id.btnMinus).setOnClickListener(v -> {
                if (quantities.get(index) > 0) {
                    quantities.set(index, quantities.get(index) - 1);
                    tvQty.setText(String.valueOf(quantities.get(index)));
                    recalculate();
                }
            });
            row.findViewById(R.id.btnPlus).setOnClickListener(v -> {
                if (quantities.get(index) < p.quantity) {
                    quantities.set(index, quantities.get(index) + 1);
                    tvQty.setText(String.valueOf(quantities.get(index)));
                    recalculate();
                } else {
                    Toast.makeText(this, "Only " + p.quantity + " in stock", Toast.LENGTH_SHORT).show();
                }
            });
            productList.addView(row);
        }

        etDiscount.addTextChangedListener(watcher);
        etGst.addTextChangedListener(watcher);
        findViewById(R.id.btnComplete).setOnClickListener(v -> completeSale());
        recalculate();
    }

    private double number(TextInputEditText field, double max) {
        try {
            double v = Double.parseDouble(String.valueOf(field.getText()).trim());
            return Math.max(0, Math.min(max, v));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private List<Pet> selectedPets() {
        List<Pet> chosen = new ArrayList<>();
        for (int i = 0; i < boxes.size(); i++) {
            if (boxes.get(i).isChecked()) chosen.add(available.get(i));
        }
        return chosen;
    }

    private List<CartLine> selectedLines() {
        List<CartLine> lines = new ArrayList<>();
        for (int i = 0; i < products.size(); i++) {
            int qty = quantities.get(i);
            if (qty > 0) {
                CartLine line = new CartLine();
                line.productId = products.get(i).id;
                line.name = products.get(i).name;
                line.unitPrice = products.get(i).price;
                line.qty = qty;
                lines.add(line);
            }
        }
        return lines;
    }

    private Sale buildSale() {
        double subtotal = 0;
        for (Pet p : selectedPets()) subtotal += p.price;
        for (CartLine l : selectedLines()) subtotal += l.unitPrice * l.qty;
        Sale sale = new Sale();
        sale.calculate(subtotal, number(etDiscount, 100), number(etGst, 100));
        return sale;
    }

    private void recalculate() {
        Sale s = buildSale();
        tvSubtotal.setText(Fmt.rupees(s.subtotal));
        tvDiscount.setText("-" + Fmt.rupees(s.discountAmount()));
        tvGst.setText(Fmt.rupees(s.gstAmount()));
        tvTotal.setText(Fmt.rupees(s.total));
    }

    private void completeSale() {
        List<Pet> chosen = selectedPets();
        List<CartLine> lines = selectedLines();
        if (chosen.isEmpty() && lines.isEmpty()) {
            Toast.makeText(this, "Select at least one pet or item", Toast.LENGTH_SHORT).show();
            return;
        }

        Sale sale = buildSale();
        int pos = spCustomer.getSelectedItemPosition();
        if (pos > 0) {
            Customer c = customers.get(pos - 1);
            sale.customerId = c.id;
            sale.customerName = c.name;
        } else {
            sale.customerId = 0;
            sale.customerName = "Walk-in customer";
        }
        sale.payment = spPayment.getSelectedItem().toString();
        sale.createdAt = System.currentTimeMillis();

        long saleId = db.createSale(sale, chosen, lines);
        NotificationHelper.checkAndNotify(this, db); // stock just changed

        Intent intent = new Intent(this, InvoiceActivity.class);
        intent.putExtra(Keys.SALE_ID, saleId);
        startActivity(intent);
        finish();
    }
}
