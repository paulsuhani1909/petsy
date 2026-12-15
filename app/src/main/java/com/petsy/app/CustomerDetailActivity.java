package com.petsy.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CustomerDetailActivity extends AppCompatActivity {

    private PetDBHelper db;
    private long customerId;
    private Customer customer;
    private SaleAdapter adapter;
    private TextView tvNoPurchases;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_detail);

        db = new PetDBHelper(this);
        customerId = getIntent().getLongExtra(Keys.CUSTOMER_ID, -1);

        TextView back = findViewById(R.id.tvHeaderBack);
        back.setVisibility(View.VISIBLE);
        back.setOnClickListener(v -> finish());
        tvNoPurchases = findViewById(R.id.tvNoPurchases);

        RecyclerView recycler = findViewById(R.id.recyclerPurchases);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setNestedScrollingEnabled(false);
        adapter = new SaleAdapter(sale -> {
            Intent intent = new Intent(this, InvoiceActivity.class);
            intent.putExtra(Keys.SALE_ID, sale.id);
            startActivity(intent);
        });
        recycler.setAdapter(adapter);

        View btnDelete = findViewById(R.id.btnDeleteCustomer);
        if (!Keys.ROLE_ADMIN.equals(Session.role)) {
            btnDelete.setVisibility(View.GONE);
        }
        btnDelete.setOnClickListener(v -> confirmDelete());
        findViewById(R.id.btnEditCustomer).setOnClickListener(v ->
                CustomerDialog.show(this, customer, this::reload));
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        customer = db.getCustomer(customerId);
        if (customer == null) {
            finish();
            return;
        }
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(customer.name);
        ((TextView) findViewById(R.id.tvHeaderSub)).setText(
                "Total spent: " + Fmt.rupees(db.customerTotalSpent(customerId)));
        ((TextView) findViewById(R.id.tvCPhone)).setText(orDash(customer.phone));
        ((TextView) findViewById(R.id.tvCEmail)).setText(orDash(customer.email));
        ((TextView) findViewById(R.id.tvCAddress)).setText(orDash(customer.address));

        List<Sale> purchases = db.getSales(customerId);
        adapter.setItems(purchases);
        tvNoPurchases.setVisibility(purchases.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private String orDash(String s) {
        return s == null || s.trim().isEmpty() ? "-" : s;
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete customer?")
                .setMessage("Past invoices are kept, but " + customer.name + " will be removed from the list.")
                .setPositiveButton("Delete", (d, w) -> {
                    db.deleteCustomer(customerId);
                    Toast.makeText(this, "Customer deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
