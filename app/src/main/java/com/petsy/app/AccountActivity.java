package com.petsy.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/** Customer profile and order history. */
public class AccountActivity extends AppCompatActivity {

    private PetDBHelper db;
    private SaleAdapter adapter;
    private Customer customer;
    private TextView tvNoOrders;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AuthHelper.requireLogin(this)) return;
        setContentView(R.layout.activity_account);

        db = new PetDBHelper(this);
        tvNoOrders = findViewById(R.id.tvNoOrders);

        RecyclerView recycler = findViewById(R.id.recyclerOrders);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setNestedScrollingEnabled(false);
        adapter = new SaleAdapter(sale -> {
            Intent intent = new Intent(this, InvoiceActivity.class);
            intent.putExtra(Keys.SALE_ID, sale.id);
            startActivity(intent);
        });
        recycler.setAdapter(adapter);

        findViewById(R.id.btnEditProfile).setOnClickListener(v ->
                CustomerDialog.show(this, customer, this::reload));
        findViewById(R.id.btnLogout).setOnClickListener(v -> AuthHelper.logout(this));
        CustomerNavHelper.setup(this, R.id.cnavAccount);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null) reload();
    }

    private void reload() {
        customer = db.getCustomer(Session.customerId);
        if (customer == null) {
            AuthHelper.logout(this);
            return;
        }
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(customer.name);
        ((TextView) findViewById(R.id.tvHeaderSub)).setText("Signed in as " + Session.username);
        ((TextView) findViewById(R.id.tvAcPhone)).setText(orDash(customer.phone));
        ((TextView) findViewById(R.id.tvAcEmail)).setText(orDash(customer.email));
        ((TextView) findViewById(R.id.tvAcAddress)).setText(orDash(customer.address));

        List<Sale> orders = db.getSales(Session.customerId);
        adapter.setItems(orders);
        tvNoOrders.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private String orDash(String s) {
        return s == null || s.trim().isEmpty() ? "-" : s;
    }
}
